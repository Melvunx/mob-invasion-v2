package net.melvunx.mobinvasion.stabilizer;

import net.melvunx.mobinvasion.config.ModConfig;
import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Contenu du stabilisateur (fragments et livre) et combustion. Un fragment est consommé au début de chaque
 * cycle, comme le charbon d'un four : retirer le reste ne rend pas le cycle en cours gratuit.
 * Un signal de redstone fort le met en pause : plus de protection, plus rien de consommé.
 */
public class StabilizerBlockEntity extends BlockEntity implements GeoBlockEntity, NamedScreenHandlerFactory {
	public static final int FUEL_SLOT = 0;
	public static final int BOOK_SLOT = 1;
	public static final int SIZE = 2;

	private static final int TICKS_PER_SECOND = 20;
	private static final int SECONDS_PER_MINUTE = 60;
	/** Chance de ne pas consommer de fragment, par niveau d'Efficacité dimensionnelle (CLAUDE.md). */
	private static final int SAVE_PERCENT_PER_LEVEL = 10;
	private static final int ANIMATION_TRANSITION_TICKS = 20;
	/** Signal de redstone reçu à partir duquel le stabilisateur s'arrête. */
	private static final int DISABLING_REDSTONE_POWER = 8;
	private static final String NBT_BURN_TICKS = "BurnTicks";

	private final SimpleInventory inventory = new SimpleInventory(SIZE) {
		@Override
		public void markDirty() {
			super.markDirty();
			StabilizerBlockEntity.this.markDirty();
		}

		@Override
		public boolean canPlayerUse(PlayerEntity player) {
			return true;
		}
	};
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int burnTicks;

	/** Valeurs affichées par l'interface. Le paquet vanilla ne transporte que des entiers 16 bits : des secondes. */
	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case StabilizerScreenHandler.SECONDS_LEFT ->
						Math.min(Short.MAX_VALUE, MathHelper.ceilDiv(burnTicks, TICKS_PER_SECOND));
				case StabilizerScreenHandler.SAVE_PERCENT -> savePercent();
				case StabilizerScreenHandler.DISABLED -> world != null && isDisabled(world, pos) ? 1 : 0;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
		}

		@Override
		public int size() {
			return StabilizerScreenHandler.PROPERTY_COUNT;
		}
	};

	public StabilizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public SimpleInventory getInventory() {
		return inventory;
	}

	static void serverTick(World world, BlockPos pos, BlockState state, StabilizerBlockEntity stabilizer) {
		boolean disabled = isDisabled(world, pos);
		// Désactivé : le temps restant est conservé tel quel
		if (!disabled) {
			if (stabilizer.burnTicks > 0) {
				stabilizer.burnTicks--;
				stabilizer.markDirty();
			}
			if (stabilizer.burnTicks == 0 && !stabilizer.inventory.getStack(FUEL_SLOT).isEmpty()) {
				stabilizer.ignite(world);
			}
		}
		boolean lit = !disabled && stabilizer.burnTicks > 0;
		if (state.get(StabilizerBlock.LIT) != lit) {
			world.setBlockState(pos, state.with(StabilizerBlock.LIT, lit));
		}
	}

	private static boolean isDisabled(World world, BlockPos pos) {
		return world.getReceivedRedstonePower(pos) >= DISABLING_REDSTONE_POWER;
	}

	/** Signal du comparateur : le stock de fragments seul (le livre ne compte pas), de 1 à 15. */
	int comparatorOutput() {
		ItemStack fuel = inventory.getStack(FUEL_SLOT);
		return fuel.isEmpty() ? 0 : 1 + fuel.getCount() * 14 / fuel.getMaxCount();
	}

	private void ignite(World world) {
		burnTicks = ModConfig.get().stabilizerFuelIntervalMinutes() * SECONDS_PER_MINUTE * TICKS_PER_SECOND;
		if (world.random.nextInt(100) >= savePercent()) {
			inventory.removeStack(FUEL_SLOT, 1);
		}
		markDirty();
	}

	private int savePercent() {
		return SAVE_PERCENT_PER_LEVEL
				* ModEnchantments.level(ModEnchantments.DIMENSIONAL_EFFICIENCY, inventory.getStack(BOOK_SLOT));
	}

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		super.writeNbt(nbt, registries);
		Inventories.writeNbt(nbt, inventory.getHeldStacks(), registries);
		nbt.putInt(NBT_BURN_TICKS, burnTicks);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
		super.readNbt(nbt, registries);
		inventory.getHeldStacks().clear();
		Inventories.readNbt(nbt, inventory.getHeldStacks(), registries);
		burnTicks = nbt.getInt(NBT_BURN_TICKS);
	}

	@Override
	public Text getDisplayName() {
		return getCachedState().getBlock().getName();
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new StabilizerScreenHandler(syncId, playerInventory, inventory, properties,
				ScreenHandlerContext.create(world, pos));
	}

	/** Le cristal est animé par GeckoLib : il lévite allumé, reste posé éteint. */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "main", ANIMATION_TRANSITION_TICKS, state ->
				state.setAndContinue(RawAnimation.begin().thenLoop(getCachedState().get(StabilizerBlock.LIT)
						? "animation.stabilizer.idle" : "animation.stabilizer.off"))));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
