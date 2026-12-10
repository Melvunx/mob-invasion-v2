package net.melvunx.mobinvasion.portal;

import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.util.math.BlockPos;
import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.portal.wave.WaveController;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Portail d'invasion. Entité immobile, invulnérable et traversable.
 * La logique tourne côté serveur ; le client ne reçoit que les valeurs du DataTracker.
 */
public class PortalEntity extends Entity implements GeoEntity {
	public static final Identifier DEFAULT_TYPE = MobInvasion.id("zombie_portal");
	public static final String RITUAL_ASSET_NAME = "ritual_altar";

	// Fondus entre animations : le serveur les ajoute à ses durées pour ne pas couper la fin côté client
	public static final int CLOSE_TRANSITION_TICKS = 5;
	public static final int IDLE_TRANSITION_TICKS = 5;
	public static final int ACTION_TRANSITION_TICKS = 3;
	/** Durée utilisée si le type du portail a disparu des données (datapack retiré). */
	private static final int FALLBACK_DURATION_TICKS = 40;

	/** Les fichiers ritual_altar sont livrés (2026-12-10). Mettre false pour qu'un rituel reprenne le modèle de son type. */
	private static final boolean RITUAL_ALTAR_DELIVERED = true;

	/** Lumière des portails (demandes de Melvin) : de quoi les repérer de loin la nuit, un peu plus pour un rituel. */
	private static final int RITUAL_LIGHT_LEVEL = 7;
	private static final int NATURAL_LIGHT_LEVEL = 5;
	/** Nombre de blocs au-dessus de la base où chercher de l'air pour poser la lumière. */
	private static final int LIGHT_SEARCH_HEIGHT = 3;
	private static final String NBT_LIGHT_POS = "LightPos";

	private static final String ACTION_CONTROLLER = "action";
	private static final String NAME_SEPARATOR = ",";
	// boss_emerge agrandit et écarte le modèle bien au-delà de la hitbox
	private static final double VISIBILITY_MARGIN = 3.0;

	private static final TrackedData<Integer> PHASE = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> ORIGIN = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> WAVE = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<String> PORTAL_TYPE = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.STRING);
	/** Variante tirée pour l'ouverture ou la fermeture en cours : la même pour tous les joueurs. */
	private static final TrackedData<String> PHASE_VARIANT = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.STRING);
	/** Vrai si ce portail s'affiche avec l'autel rituel : décidé par le serveur, le client ne connaît pas les types. */
	private static final TrackedData<Boolean> RITUAL_VIEW = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	/** Noms des animations déclenchables : le client n'a pas accès aux données du serveur. */
	private static final TrackedData<String> TRIGGER_NAMES = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.STRING);
	/** Nom du modèle à afficher : décidé par le serveur, qui seul connaît le « visual_fallback » du type. */
	private static final TrackedData<String> ASSET = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.STRING);
	/** Difficulté du monde à l'ouverture : elle fixe les vagues jusqu'à la fermeture. */
	private static final TrackedData<Integer> DIFFICULTY = DataTracker.registerData(PortalEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private static final String NBT_PHASE = "Phase";
	private static final String NBT_PHASE_TICKS = "PhaseTicks";
	private static final String NBT_ORIGIN = "Origin";
	private static final String NBT_WAVE = "Wave";
	private static final String NBT_PORTAL_TYPE = "PortalType";
	private static final String NBT_SPAWNED_MOBS = "SpawnedMobs";
	private static final String NBT_OPENED_DAY = "OpenedDay";
	private static final String NBT_ACTIVATOR = "Activator";
	private static final String NBT_PHASE_VARIANT = "PhaseVariant";
	private static final String NBT_CLOSE_PENDING = "ClosePending";
	private static final String NBT_WAVES = "Waves";
	private static final String NBT_BOSS_OUT = "BossOut";
	private static final String NBT_DIFFICULTY = "Difficulty";

	private static final long DAY_UNKNOWN = Long.MIN_VALUE;

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	private final WaveController waves = new WaveController(this);
	private final PortalBossBar bossBar = new PortalBossBar();

	private int phaseTicks;
	private int spawnedMobs;
	/** Ticks restants de l'animation déclenchée en cours. */
	private int actionTicks;
	private boolean closePending;
	/** Le boss est sorti : c'est désormais lui qui libérera le joueur. */
	private boolean bossOut;
	private long openedDay = DAY_UNKNOWN;
	@Nullable
	private UUID activator;
	/** Inscrit dans l'annuaire des portails pour cette instance (le chargement d'un chunk la recrée). */
	private boolean registered;
	/** Bloc de lumière posé par ce portail, à retirer avec lui ; sauvegardé pour survivre à un redémarrage. */
	@Nullable
	private BlockPos lightPos;

	public PortalEntity(EntityType<? extends PortalEntity> type, World world) {
		super(type, world);
		if (!world.isClient) {
			dataTracker.set(DIFFICULTY, world.getDifficulty().getId());
			refreshFromType();
		}
	}

	/** Crée un portail et l'ajoute au monde, face avant tournée selon {@code yaw}. */
	public static PortalEntity spawn(ServerWorld world, EntityType<PortalEntity> entityType, Identifier portalType,
									 PortalOrigin origin, double x, double y, double z, float yaw) {
		return spawn(world, entityType, portalType, origin, x, y, z, yaw, world.getDifficulty());
	}

	/** @param difficulty difficulté des vagues, qui peut différer de celle du monde (commande de test) */
	public static PortalEntity spawn(ServerWorld world, EntityType<PortalEntity> entityType, Identifier portalType,
									 PortalOrigin origin, double x, double y, double z, float yaw,
									 Difficulty difficulty) {
		PortalEntity portal = new PortalEntity(entityType, world);
		portal.dataTracker.set(DIFFICULTY, difficulty.getId());
		portal.setOrigin(origin);
		portal.setPortalType(portalType);
		portal.refreshPositionAndAngles(x, y, z, yaw, 0);
		world.spawnEntity(portal);
		return portal;
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(PHASE, PortalPhase.OPENING.ordinal());
		builder.add(ORIGIN, PortalOrigin.NATURAL.ordinal());
		builder.add(WAVE, 0);
		builder.add(PORTAL_TYPE, DEFAULT_TYPE.toString());
		builder.add(PHASE_VARIANT, "");
		builder.add(TRIGGER_NAMES, "");
		builder.add(RITUAL_VIEW, false);
		builder.add(ASSET, "");
		builder.add(DIFFICULTY, Difficulty.NORMAL.getId());
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient) {
			return;
		}

		if (openedDay == DAY_UNKNOWN) {
			openedDay = NightCycle.dayNumber(getWorld());
		}
		if (!isClosing() && isDawnPassed()) {
			beginClosing(CloseReason.DAYBREAK);
		}
		if (!registered && !isClosing()) {
			registered = true;
			PortalRegistryState.get(getWorld().getServer()).register(getUuid(), new PortalRegistryState.Entry(
					getWorld().getRegistryKey().getValue(), getBlockPos(), getOrigin() == PortalOrigin.RITUAL,
					getPortalType(), Optional.ofNullable(activator), openedDay));
		}
		if (lightPos == null && !isClosing()) {
			placeLight();
		}
		// En Paisible les mobs disparaissent aussitôt : le rituel se gagnerait sans combattre
		if (!isClosing() && getWorld().getDifficulty() == Difficulty.PEACEFUL) {
			beginClosing(CloseReason.PEACEFUL);
		}

		if (actionTicks > 0) {
			actionTicks--;
		}
		if (closePending && actionTicks == 0) {
			closePending = false;
			setPhase(PortalPhase.CLOSING);
		}

		phaseTicks++;
		if (getPhase() == PortalPhase.OPENING && phaseTicks >= phaseDuration(PortalAction.OPEN)) {
			setPhase(PortalPhase.WAVE);
		} else if (getPhase() == PortalPhase.CLOSING
				&& phaseTicks >= phaseDuration(PortalAction.CLOSE) + CLOSE_TRANSITION_TICKS) {
			discard();
			return;
		}
		tickWaves((ServerWorld) getWorld());
	}

	private void tickWaves(ServerWorld world) {
		PortalTypes.get(getPortalType()).ifPresent(type -> {
			waves.tick(world, type);
			if (isClosing()) {
				bossBar.clear();
			} else {
				bossBar.tick(this, world, type, waves.progress(type));
			}
		});
	}

	@Override
	public void remove(RemovalReason reason) {
		bossBar.clear();
		// Destruction hors fermeture normale (/kill…) : le joueur ne doit pas rester bloqué
		if (reason.shouldDestroy()) {
			releaseActivator();
			unregister();
			removeLight();
		}
		super.remove(reason);
	}

	/** Une entité n'émet pas de lumière : on pose un bloc {@code minecraft:light}, invisible, dans de l'air. */
	private void placeLight() {
		int level = getOrigin() == PortalOrigin.RITUAL ? RITUAL_LIGHT_LEVEL : NATURAL_LIGHT_LEVEL;
		for (int up = 1; up <= LIGHT_SEARCH_HEIGHT; up++) {
			BlockPos pos = getBlockPos().up(up);
			if (getWorld().isAir(pos)) {
				getWorld().setBlockState(pos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, level));
				lightPos = pos;
				return;
			}
		}
	}

	private void removeLight() {
		// Ne retire que notre type de bloc : le joueur a pu en poser un autre à la place
		if (lightPos != null && !getWorld().isClient && getWorld().getBlockState(lightPos).isOf(Blocks.LIGHT)) {
			getWorld().removeBlock(lightPos, false);
		}
		lightPos = null;
	}

	/** Un simple déchargement de chunk ne retire rien : c'est justement ce que l'annuaire sert à retrouver. */
	private void unregister() {
		if (getWorld() instanceof ServerWorld world) {
			PortalRegistryState.get(world.getServer()).unregister(getUuid());
		}
	}

	private void releaseActivator() {
		if (!bossOut && activator != null && getWorld() instanceof ServerWorld world) {
			PortalActivationState.get(world.getServer()).release(activator, getUuid());
		}
	}

	public WaveController getWaveController() {
		return waves;
	}

	/** Vrai s'il fait jour, ou si le jour a changé (portail resté dans un chunk déchargé). */
	private boolean isDawnPassed() {
		if (getWorld().getDimension().hasFixedTime()) {
			return false;
		}
		return !NightCycle.isNight(getWorld()) || NightCycle.dayNumber(getWorld()) != openedDay;
	}

	/**
	 * Seul point de fermeture d'un portail : l'entité disparaît à la fin de l'animation « close ».
	 * Si une animation ponctuelle est en cours, la fermeture attend sa fin pour ne pas être masquée.
	 */
	public void beginClosing(CloseReason reason) {
		if (getWorld().isClient || isClosing()) {
			return;
		}
		MobInvasion.LOGGER.debug("Fermeture du portail {} : {}", getUuid(), reason);
		unregister();
		if (reason == CloseReason.BOSS_RELEASED) {
			bossOut = true;
		} else if (getOrigin() == PortalOrigin.RITUAL) {
			releaseActivator();
			// Rattrapé par l'aube avant la fin : on rend un fragment
			if (reason == CloseReason.DAYBREAK) {
				dropStack(new ItemStack(ModItems.PORTAL_SHARD));
			}
		}
		if (actionTicks > 0) {
			closePending = true;
		} else {
			setPhase(PortalPhase.CLOSING);
		}
	}

	/** Fermeture en cours ou demandée. */
	public boolean isClosing() {
		return closePending || getPhase() == PortalPhase.CLOSING;
	}

	/**
	 * Joue une animation ponctuelle, variante tirée au hasard.
	 *
	 * @return la variante jouée (pour synchroniser l'apparition d'un mob sur ses moments clés, en ajoutant
	 * {@link #ACTION_TRANSITION_TICKS}), ou vide si le portail s'ouvre, se ferme ou a un type inconnu
	 */
	public Optional<AnimationVariant> playAction(PortalAction action) {
		if (getWorld().isClient || !action.isTriggered() || isClosing() || getPhase() == PortalPhase.OPENING) {
			return Optional.empty();
		}
		Optional<AnimationVariant> variant = pickVariant(action);
		variant.ifPresent(chosen -> {
			actionTicks = chosen.duration() + ACTION_TRANSITION_TICKS;
			triggerAnim(ACTION_CONTROLLER, chosen.name());
		});
		return variant;
	}

	private Optional<AnimationVariant> pickVariant(PortalAction action) {
		return PortalTypes.get(getPortalType()).map(type -> {
			List<AnimationVariant> variants = visual(type).variants(action, isRitualView());
			return variants.isEmpty() ? null : variants.get(getWorld().random.nextInt(variants.size()));
		});
	}

	/** Le type qui fournit le modèle et les animations (celui du portail, sauf « visual_fallback »). */
	private static PortalType visual(PortalType type) {
		return type.visualFallback().flatMap(PortalTypes::get).orElse(type);
	}

	private int phaseDuration(PortalAction action) {
		String name = getPhaseVariant();
		return PortalTypes.get(getPortalType()).stream()
				.flatMap(type -> visual(type).variants(action, isRitualView()).stream())
				.filter(variant -> variant.name().equals(name))
				.mapToInt(AnimationVariant::duration)
				.findFirst()
				.orElse(FALLBACK_DURATION_TICKS);
	}

	/** Recalcule côté serveur ce qui dépend du type : noms des animations ponctuelles et variante en cours. */
	private void refreshFromType() {
		// L'autel n'est utilisé que si le type déclare ses variantes : sans elles, on garderait des noms d'animation faux
		dataTracker.set(RITUAL_VIEW, RITUAL_ALTAR_DELIVERED && getOrigin() == PortalOrigin.RITUAL
				&& PortalTypes.get(getPortalType()).map(type -> visual(type).ritualAnimations().isPresent()).orElse(false));
		dataTracker.set(ASSET, isRitualView() ? RITUAL_ASSET_NAME : PortalTypes.get(getPortalType())
				// TEMP : les portails sans modèle empruntent celui d'un autre
				.flatMap(PortalType::visualFallback)
				.orElse(getPortalType())
				.getPath());
		dataTracker.set(TRIGGER_NAMES, PortalTypes.get(getPortalType()).stream()
				.flatMap(type -> visual(type).animations(isRitualView()).entrySet().stream())
				.filter(entry -> entry.getKey().isTriggered())
				.flatMap(entry -> entry.getValue().stream())
				.map(AnimationVariant::name)
				.collect(Collectors.joining(NAME_SEPARATOR)));
		pickPhaseVariant(getPhase());
	}

	private void pickPhaseVariant(PortalPhase phase) {
		PortalAction action = switch (phase) {
			case OPENING -> PortalAction.OPEN;
			case CLOSING -> PortalAction.CLOSE;
			default -> null;
		};
		if (action != null) {
			pickVariant(action).ifPresent(variant -> dataTracker.set(PHASE_VARIANT, variant.name()));
		}
	}

	// --- État synchronisé ---

	public PortalPhase getPhase() {
		return byOrdinal(PortalPhase.values(), dataTracker.get(PHASE));
	}

	public void setPhase(PortalPhase phase) {
		pickPhaseVariant(phase);
		dataTracker.set(PHASE, phase.ordinal());
		phaseTicks = 0;
	}

	public String getPhaseVariant() {
		return dataTracker.get(PHASE_VARIANT);
	}

	public PortalOrigin getOrigin() {
		return byOrdinal(PortalOrigin.values(), dataTracker.get(ORIGIN));
	}

	public void setOrigin(PortalOrigin origin) {
		dataTracker.set(ORIGIN, origin.ordinal());
		if (!getWorld().isClient) {
			refreshFromType();
		}
	}

	public Difficulty getDifficulty() {
		return Difficulty.byId(dataTracker.get(DIFFICULTY));
	}

	public boolean isRitualView() {
		return dataTracker.get(RITUAL_VIEW);
	}

	public int getWave() {
		return dataTracker.get(WAVE);
	}

	public void setWave(int wave) {
		dataTracker.set(WAVE, wave);
	}

	public Identifier getPortalType() {
		Identifier id = Identifier.tryParse(dataTracker.get(PORTAL_TYPE));
		return id != null ? id : DEFAULT_TYPE;
	}

	public void setPortalType(Identifier portalType) {
		dataTracker.set(PORTAL_TYPE, portalType.toString());
		if (!getWorld().isClient) {
			refreshFromType();
		}
	}

	/** Nom commun au modèle, à la texture et aux animations. Tous les rituels partagent le même autel. */
	public String getAssetName() {
		String asset = dataTracker.get(ASSET);
		return asset.isEmpty() ? getPortalType().getPath() : asset;
	}

	// --- État serveur ---

	public int getSpawnedMobs() {
		return spawnedMobs;
	}

	public void setSpawnedMobs(int spawnedMobs) {
		this.spawnedMobs = spawnedMobs;
	}

	@Nullable
	public UUID getActivator() {
		return activator;
	}

	public void setActivator(@Nullable UUID activator) {
		this.activator = activator;
	}

	// --- Sauvegarde ---

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putString(NBT_PHASE, getPhase().name());
		nbt.putInt(NBT_PHASE_TICKS, phaseTicks);
		nbt.putString(NBT_ORIGIN, getOrigin().name());
		nbt.putInt(NBT_WAVE, getWave());
		nbt.putString(NBT_PORTAL_TYPE, getPortalType().toString());
		nbt.putInt(NBT_SPAWNED_MOBS, spawnedMobs);
		if (openedDay != DAY_UNKNOWN) {
			nbt.putLong(NBT_OPENED_DAY, openedDay);
		}
		nbt.putString(NBT_PHASE_VARIANT, getPhaseVariant());
		nbt.putBoolean(NBT_CLOSE_PENDING, closePending);
		nbt.putBoolean(NBT_BOSS_OUT, bossOut);
		nbt.putInt(NBT_DIFFICULTY, getDifficulty().getId());
		if (lightPos != null) {
			nbt.putLong(NBT_LIGHT_POS, lightPos.asLong());
		}
		nbt.put(NBT_WAVES, waves.writeNbt());
		if (activator != null) {
			nbt.putUuid(NBT_ACTIVATOR, activator);
		}
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		setOrigin(byName(PortalOrigin.class, nbt.getString(NBT_ORIGIN), PortalOrigin.NATURAL));
		setWave(nbt.getInt(NBT_WAVE));
		// Absent des portails sauvegardés avant les vagues par difficulté : on garde celle du monde
		if (nbt.contains(NBT_DIFFICULTY)) {
			dataTracker.set(DIFFICULTY, nbt.getInt(NBT_DIFFICULTY));
		}
		Identifier type = Identifier.tryParse(nbt.getString(NBT_PORTAL_TYPE));
		// Un type disparu des données n'aurait ni modèle ni animations : on retombe sur le type par défaut
		setPortalType(type != null && PortalTypes.get(type).isPresent() ? type : DEFAULT_TYPE);
		// setPhase remet le compteur à zéro et tire une variante : on restaure les deux juste après
		setPhase(byName(PortalPhase.class, nbt.getString(NBT_PHASE), PortalPhase.OPENING));
		phaseTicks = nbt.getInt(NBT_PHASE_TICKS);
		if (!nbt.getString(NBT_PHASE_VARIANT).isEmpty()) {
			dataTracker.set(PHASE_VARIANT, nbt.getString(NBT_PHASE_VARIANT));
		}
		closePending = nbt.getBoolean(NBT_CLOSE_PENDING);
		bossOut = nbt.getBoolean(NBT_BOSS_OUT);
		lightPos = nbt.contains(NBT_LIGHT_POS) ? BlockPos.fromLong(nbt.getLong(NBT_LIGHT_POS)) : null;
		waves.readNbt(nbt.getCompound(NBT_WAVES));
		spawnedMobs = nbt.getInt(NBT_SPAWNED_MOBS);
		openedDay = nbt.contains(NBT_OPENED_DAY) ? nbt.getLong(NBT_OPENED_DAY) : DAY_UNKNOWN;
		activator = nbt.containsUuid(NBT_ACTIVATOR) ? nbt.getUuid(NBT_ACTIVATOR) : null;
	}

	private static <E extends Enum<E>> E byOrdinal(E[] values, int ordinal) {
		return ordinal >= 0 && ordinal < values.length ? values[ordinal] : values[0];
	}

	private static <E extends Enum<E>> E byName(Class<E> type, String name, E fallback) {
		for (E value : type.getEnumConstants()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return fallback;
	}

	// --- Invulnérable et traversable (canHit et isCollidable valent déjà false pour une Entity) ---

	@Override
	public boolean damage(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean isImmuneToExplosion(Explosion explosion) {
		return true;
	}

	@Override
	public PistonBehavior getPistonBehavior() {
		return PistonBehavior.IGNORE;
	}

	@Override
	public boolean isPushedByFluids() {
		return false;
	}

	@Override
	public boolean canUsePortals(boolean allowVehicles) {
		return false;
	}

	// --- Rendu ---

	@Override
	public Box getVisibilityBoundingBox() {
		return getBoundingBox().expand(VISIBILITY_MARGIN);
	}

	// --- Animations GeckoLib ---

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// Ouverture, repos et fermeture suivent la phase synchronisée : un joueur qui arrive en cours voit la bonne
		controllers.add(new AnimationController<>(this, "main", 0, state -> {
			// Pas de fondu à l'ouverture : on verrait le portail complet se replier avant de s'ouvrir
			return switch (getPhase()) {
				case OPENING -> {
					state.getController().transitionLength(0);
					yield state.setAndContinue(RawAnimation.begin().thenPlayAndHold(animationName(getPhaseVariant())));
				}
				case CLOSING -> {
					state.getController().transitionLength(CLOSE_TRANSITION_TICKS);
					yield state.setAndContinue(RawAnimation.begin().thenPlayAndHold(animationName(getPhaseVariant())));
				}
				default -> {
					state.getController().transitionLength(IDLE_TRANSITION_TICKS);
					yield state.setAndContinue(RawAnimation.begin().thenLoop(animationName("idle")));
				}
			};
		}));

		// Animations ponctuelles, déclenchées par le serveur avec triggerAnim
		AnimationController<PortalEntity> action = new AnimationController<>(this, ACTION_CONTROLLER,
				ACTION_TRANSITION_TICKS, state -> PlayState.STOP);
		for (String name : dataTracker.get(TRIGGER_NAMES).split(NAME_SEPARATOR)) {
			if (!name.isEmpty()) {
				action.triggerableAnim(name, RawAnimation.begin().thenPlay(animationName(name)));
			}
		}
		controllers.add(action);
	}

	private String animationName(String action) {
		return "animation." + getAssetName() + "." + action;
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
