package net.melvunx.mobinvasion.travel;

import net.melvunx.mobinvasion.registry.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Portail temporaire du rappel lié : une moitié d'une paire reliée, à la taille du joueur.
 * <p>
 * Les deux moitiés vivent jusqu'à la même heure du monde, se traversent dans les deux sens et ne sont
 * jamais sauvegardées (elles ne survivent pas à un redémarrage : leur durée est de quelques secondes).
 * Tout se passe côté serveur ; le client affiche le modèle jaune et joue ses animations.
 */
public class LinkedPortalEntity extends TemporaryPortalEntity {
	/** Largeur et hauteur de l'ouverture : le joueur passe, sans plus. */
	public static final float WIDTH = 1.4F;
	public static final float HEIGHT = 2.0F;
	/** Distance entre le portail et l'endroit où l'on en ressort, du côté de sa face avant. */
	public static final double EXIT_DISTANCE = 1.2;
	/** Épaisseur de traversée : le joueur ressort à {@link #EXIT_DISTANCE}, hors de portée de ce seuil. */
	private static final double HALF_DEPTH = 0.4;
	private static final double HALF_WIDTH = WIDTH / 2;
	private static final int SPARKLE_INTERVAL = 8;
	/** Durée de l'animation close : 0,4 s. */
	private static final int CLOSE_TICKS = 8;
	/** Le modèle fait environ 2,2 × 2,5 avec la couronne et le vortex surélevé de 0,25 : marge autour. */
	private static final double VISIBILITY_WIDTH = 3.0;
	private static final double VISIBILITY_HEIGHT = 3.0;
	private static final int TICKET_REFRESH_TICKS = 100;
	private static final int TICKET_LEVEL = 3;
	private static final int UNSTABLE_MESSAGE_INTERVAL_TICKS = 20;
	@Nullable
	private UUID partner;

	public LinkedPortalEntity(EntityType<? extends LinkedPortalEntity> type, World world) {
		super(type, world);
	}

	/** Crée un portail sur place. {@code yaw} est la direction de sa face avant, celle où l'on ressort. */
	public static LinkedPortalEntity spawn(ServerWorld world, Vec3d pos, float yaw, long expireTime) {
		LinkedPortalEntity portal = new LinkedPortalEntity(ModEntities.LINKED_PORTAL, world);
		portal.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
		portal.setExpireTime(expireTime);
		world.spawnEntity(portal);
		// Chaque moitié garde son propre chunk chargé dès l'ouverture : sinon, quand le joueur s'éloigne, le chunk de
		// départ se décharge, l'arrivée ne retrouve plus son jumeau et se ferme (le tick ne rafraîchit qu'après 5 s)
		keepLoaded(world, portal);
		return portal;
	}

	/** Ticket de chunk : le ticket PORTAL expire seul au bout de 15 s, il est donc rafraîchi pendant l'ouverture. */
	private static void keepLoaded(ServerWorld world, LinkedPortalEntity portal) {
		world.getChunkManager().addTicket(ChunkTicketType.PORTAL, portal.getChunkPos(), TICKET_LEVEL, portal.getBlockPos());
	}

	/** Relie deux portails l'un à l'autre. */
	public static void link(LinkedPortalEntity first, LinkedPortalEntity second) {
		first.partner = second.getUuid();
		second.partner = first.getUuid();
	}

	/** Place libre pour un joueur debout : portail comme point de sortie doivent la respecter. */
	public static boolean hasRoom(ServerWorld world, Vec3d feet) {
		return world.isSpaceEmpty(new Box(feet.x - 0.4, feet.y, feet.z - 0.4, feet.x + 0.4, feet.y + 1.8, feet.z + 0.4));
	}

	/** Direction de la face avant, à l'horizontale. */
	private Vec3d front() {
		return Vec3d.fromPolar(0, getYaw());
	}

	/** Endroit où l'on ressort de ce portail. */
	public Vec3d exitPos() {
		return getPos().add(front().multiply(EXIT_DISTANCE));
	}

	@Override
	protected int closeTicks() {
		return CLOSE_TICKS;
	}

	@Override
	protected double visibilityWidth() {
		return VISIBILITY_WIDTH;
	}

	@Override
	protected double visibilityHeight() {
		return VISIBILITY_HEIGHT;
	}

	@Override
	protected void tickOpen(ServerWorld world) {
		// Si l'autre moitié a disparu, celle-ci n'a plus de destination : elle se ferme aussi
		if (findPartner(world) == null) {
			beginClosing();
			return;
		}
		// Le portail d'arrivée peut être dans un chunk que personne ne charge : on le garde actif
		if (age % TICKET_REFRESH_TICKS == 0) {
			keepLoaded(world, this);
		}
		// Le modèle fait le gros du travail ; quelques étincelles s'y ajoutent
		if (age % SPARKLE_INTERVAL == 0) {
			world.spawnParticles(ParticleTypes.END_ROD, getX(), getY() + HEIGHT / 2, getZ(), 1,
					HALF_WIDTH * 0.4, HEIGHT * 0.3, 0.05, 0.01);
		}
		for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class,
				getBoundingBox().expand(HALF_WIDTH), this::isCrossing)) {
			cross(world, player);
		}
	}

	@Nullable
	private LinkedPortalEntity findPartner(ServerWorld world) {
		return partner != null && world.getEntity(partner) instanceof LinkedPortalEntity other
				&& other.isAlive() && !other.isClosing() ? other : null;
	}

	/** Le joueur est dans l'ouverture : repère local au portail (profondeur, côté, hauteur). */
	private boolean isCrossing(ServerPlayerEntity player) {
		if (player.isSpectator()) {
			return false;
		}
		Vec3d offset = player.getPos().subtract(getPos());
		Vec3d front = front();
		double depth = offset.dotProduct(front);
		double side = offset.x * front.z - offset.z * front.x;
		return Math.abs(depth) < HALF_DEPTH && Math.abs(side) < HALF_WIDTH
				&& offset.y > -player.getHeight() && offset.y < HEIGHT;
	}

	private void cross(ServerWorld world, ServerPlayerEntity player) {
		LinkedPortalEntity other = findPartner(world);
		if (other == null) {
			return;
		}
		// L'instabilité bloque toute téléportation, y compris le passage d'un portail déjà ouvert
		if (TeleportCheck.isUnstable(player)) {
			if (player.age % UNSTABLE_MESSAGE_INTERVAL_TICKS == 0) {
				player.sendMessage(Text.translatable(TeleportCheck.Result.UNSTABLE.translationKey())
						.formatted(Formatting.RED), true);
			}
			return;
		}
		Vec3d exit = other.exitPos();
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8F, 1.2F);
		player.stopRiding();
		player.teleport(world, exit.x, exit.y, exit.z, other.getYaw(), player.getPitch());
		// Sinon une chute en cours blesserait à l'arrivée
		player.onLanding();
		world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8F, 1.2F);
	}
}
