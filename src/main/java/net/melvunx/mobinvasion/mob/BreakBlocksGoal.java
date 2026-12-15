package net.melvunx.mobinvasion.mob;

import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.GameRules;

import java.util.EnumSet;
import java.util.function.IntConsumer;

/**
 * Le mob creuse un bloc de la liste {@code portal_mob_breakable_blocks} (config) quand il ne peut pas atteindre sa cible : en face de lui
 * si elle est à peu près à sa hauteur, au-dessus de sa tête si elle est bien plus haut, sous ses pieds si elle est plus bas.
 * Un bloc n'a qu'un mineur à la fois : les autres en cherchent un voisin, ou attendent. Le bloc ne lâche rien. Désactivé par {@code portal_mob_break_blocks} (config) et par la règle {@code mobGriefing}.
 */
public class BreakBlocksGoal extends Goal {
	public static final int FRONT = 0;
	public static final int UP = 1;
	public static final int DOWN = 2;
	public static final int NONE = -1;

	/** Au-delà, la cible est hors de portée utile : on laisse la navigation normale faire. */
	private static final double MAX_TARGET_DISTANCE_SQ = 20 * 20;
	/** Hauteurs des rayons : torse, pieds, puis sommet du crâne (un trou de 2 blocs ne suffit pas à un mob de 2,1). */
	private static final double[] RAY_HEIGHTS = {1.0, 0.2, 2.05};
	private static final int CLEARANCE = 3;
	private static final double REACH_SQ = 2.5 * 2.5;
	private static final double REACH_VERTICAL = 3.2;
	private static final int MAX_APPROACH_TICKS = 200;
	private static final int MIN_TICKS = 20;
	private static final int MAX_TICKS = 100;
	private static final int TICKS_PER_HARDNESS = 20;
	private static final int CRACK_STAGES = 10;
	private static final int SOUND_INTERVAL = 5;
	/** Colonnes essayées devant un mur : celle d'en face, puis ses voisines si un autre mob l'occupe. */
	private static final int[] COLUMN_OFFSETS = {0, 1, -1};
	/** Un mineur est à portée de foreuse de son bloc, ou en marche vers lui (cible à 20 blocs au plus). */
	private static final double CLAIM_SEARCH_RANGE = 24;

	private final ModZombieEntity mob;
	private final IntConsumer directionSink;
	private BlockPos pos;
	private BlockState state;
	private int direction = NONE;
	private int progress;
	private int total;
	private int approachTicks;
	/** Un bloc a été écarté pendant la recherche parce qu'un autre mob le creuse. */
	private boolean skippedClaimed;

	public BreakBlocksGoal(ModZombieEntity mob, IntConsumer directionSink) {
		this.mob = mob;
		this.directionSink = directionSink;
		setControls(EnumSet.of(Control.MOVE, Control.LOOK));
	}

	@Override
	public boolean canStart() {
		if (!allowed()) {
			return false;
		}
		LivingEntity target = mob.getTarget();
		// Au corps à corps et en vue, il frappe ; collé derrière une cloison, il doit encore creuser
		if (target == null || !target.isAlive() || mob.squaredDistanceTo(target) > MAX_TARGET_DISTANCE_SQ
				|| mob.isInAttackRange(target) && mob.getVisibilityCache().canSee(target)) {
			return false;
		}
		Path path = mob.getNavigation().getCurrentPath();
		boolean blocked = path == null || !path.reachesTarget();
		if (!blocked) {
			return false;
		}
		return pick(target);
	}

	@Override
	public boolean shouldContinue() {
		LivingEntity target = mob.getTarget();
		return allowed() && target != null && target.isAlive() && pos != null && approachTicks < MAX_APPROACH_TICKS
				&& mob.getWorld().getBlockState(pos) == state;
	}

	@Override
	public void start() {
		mob.miningClaim = pos;
		progress = 0;
		approachTicks = 0;
		directionSink.accept(NONE);
	}

	@Override
	public void tick() {
		ServerWorld world = (ServerWorld) mob.getWorld();
		if (!inReach()) {
			// Le mur est plus loin : on s'en approche, sans creuser ni lever la foreuse
			directionSink.accept(NONE);
			approachTicks++;
			mob.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0);
			return;
		}
		directionSink.accept(direction);
		mob.getNavigation().stop();
		mob.getLookControl().lookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
		progress++;
		world.setBlockBreakingInfo(mob.getId(), pos, Math.min(CRACK_STAGES - 1, progress * CRACK_STAGES / total));
		if (progress % SOUND_INTERVAL == 0) {
			world.playSound(null, pos, state.getSoundGroup().getHitSound(), mob.getSoundCategory(), 0.6F, 0.8F);
		}
		if (progress >= total) {
			// Sans drop : liste blanche et butin supprimé, pour que le Pelleteur ne serve pas à miner
			world.breakBlock(pos, false, mob);
		}
	}

	@Override
	public void stop() {
		if (pos != null && mob.getWorld() instanceof ServerWorld world) {
			world.setBlockBreakingInfo(mob.getId(), pos, -1);
		}
		mob.miningClaim = null;
		pos = null;
		state = null;
		directionSink.accept(NONE);
		// La voie est peut-être ouverte : on force un nouveau calcul de trajet
		mob.getNavigation().stop();
	}

	@Override
	public boolean canStop() {
		return true;
	}

	private boolean allowed() {
		return !mob.getWorld().isClient() && ModConfig.get().portalMobBreakBlocks()
				&& mob.getWorld().getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
	}

	/**
	 * Choisit le bloc à creuser : le premier que touche un rayon parallèle tiré du mob vers la cible, au torse, aux pieds
	 * puis à la tête. La face touchée donne la direction (dessus : vers le bas ; dessous : vers le haut ; sinon devant).
	 */
	private boolean pick(LivingEntity target) {
		for (double height : RAY_HEIGHTS) {
			if (pickAlong(mob.getPos().add(0, height, 0), target.getPos().add(0, height, 0))) {
				return true;
			}
		}
		return false;
	}

	private boolean pickAlong(Vec3d from, Vec3d to) {
		BlockHitResult hit = mob.getWorld().raycast(
				new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mob));
		if (hit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		BlockPos base = hit.getBlockPos();
		Direction face = hit.getSide();
		if (face.getAxis() == Direction.Axis.Y) {
			return choose(base, face == Direction.UP ? DOWN : UP);
		}
		// Le Pelleteur fait 2,1 blocs : il faut dégager trois blocs de haut, en commençant par ses pieds
		int feetY = mob.getBlockPos().getY();
		Direction side = face.rotateYClockwise();
		skippedClaimed = false;
		for (int offset : COLUMN_OFFSETS) {
			BlockPos column = base.offset(side, offset);
			for (int k = 0; k < CLEARANCE; k++) {
				if (choose(new BlockPos(column.getX(), feetY + k, column.getZ()), FRONT)) {
					return true;
				}
			}
			if (!skippedClaimed) {
				return false;
			}
		}
		return false;
	}

	/** Assez près pour que la foreuse touche le bloc ; sinon le mob s'en approche d'abord. */
	private boolean inReach() {
		double dx = pos.getX() + 0.5 - mob.getX();
		double dz = pos.getZ() + 0.5 - mob.getZ();
		double dy = pos.getY() + 0.5 - mob.getY();
		return dx * dx + dz * dz <= REACH_SQ && dy >= -REACH_VERTICAL && dy <= REACH_VERTICAL;
	}

	private boolean choose(BlockPos candidate, int dir) {
		BlockState candidateState = mob.getWorld().getBlockState(candidate);
		float hardness = candidateState.getHardness(mob.getWorld(), candidate);
		if (candidateState.isAir() || hardness < 0 || !BreakableBlocks.contains(candidateState)
				|| mob.getWorld().getBlockEntity(candidate) != null) {
			return false;
		}
		if (isClaimed(candidate)) {
			skippedClaimed = true;
			return false;
		}
		pos = candidate;
		state = candidateState;
		direction = dir;
		total = Math.max(MIN_TICKS, Math.min(MAX_TICKS, Math.round(hardness * TICKS_PER_HARDNESS)));
		return true;
	}

	/**
	 * Pas de liste globale : on demande aux mobs voisins ce qu'ils creusent. Un mineur mort ou déchargé libère donc son bloc
	 * sans rien à nettoyer.
	 */
	private boolean isClaimed(BlockPos candidate) {
		return !mob.getWorld().getEntitiesByClass(ModZombieEntity.class, new Box(candidate).expand(CLAIM_SEARCH_RANGE),
				other -> other != mob && other.isAlive() && candidate.equals(other.miningClaim)).isEmpty();
	}
}
