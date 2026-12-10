package net.melvunx.mobinvasion.stabilizer;

import net.melvunx.mobinvasion.enchantment.ModEnchantments;
import net.melvunx.mobinvasion.registry.ModBlocks;
import net.melvunx.mobinvasion.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;

/** Interface du stabilisateur : un emplacement de fragments, un de livre, et l'inventaire du joueur. */
public class StabilizerScreenHandler extends ScreenHandler {
	public static final int SECONDS_LEFT = 0;
	public static final int SAVE_PERCENT = 1;
	public static final int DISABLED = 2;
	public static final int PROPERTY_COUNT = 3;

	/** Positions des emplacements, partagées avec l'écran qui dessine leur fond. */
	public static final int SLOT_X = 26;
	public static final int FUEL_Y = 20;
	public static final int BOOK_Y = 48;
	public static final int INVENTORY_Y = 84;
	public static final int HOTBAR_Y = 142;

	private final PropertyDelegate properties;
	private final ScreenHandlerContext context;

	/** Côté client : un inventaire vide que le serveur remplit. */
	public StabilizerScreenHandler(int syncId, PlayerInventory playerInventory) {
		this(syncId, playerInventory, new SimpleInventory(StabilizerBlockEntity.SIZE),
				new ArrayPropertyDelegate(PROPERTY_COUNT), ScreenHandlerContext.EMPTY);
	}

	StabilizerScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,
							PropertyDelegate properties, ScreenHandlerContext context) {
		super(ModBlocks.STABILIZER_SCREEN_HANDLER, syncId);
		this.properties = properties;
		this.context = context;
		addSlot(new Slot(inventory, StabilizerBlockEntity.FUEL_SLOT, SLOT_X, FUEL_Y) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return stack.isOf(ModItems.PORTAL_SHARD);
			}
		});
		addSlot(new Slot(inventory, StabilizerBlockEntity.BOOK_SLOT, SLOT_X, BOOK_Y) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return isEfficiencyBook(stack);
			}

			@Override
			public int getMaxItemCount() {
				return 1;
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, INVENTORY_Y + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(playerInventory, column, 8 + column * 18, HOTBAR_Y));
		}
		addProperties(properties);
	}

	private static boolean isEfficiencyBook(ItemStack stack) {
		return stack.isOf(Items.ENCHANTED_BOOK)
				&& ModEnchantments.level(ModEnchantments.DIMENSIONAL_EFFICIENCY, stack) > 0;
	}

	public int getSecondsLeft() {
		return properties.get(SECONDS_LEFT);
	}

	public int getSavePercent() {
		return properties.get(SAVE_PERCENT);
	}

	public boolean isDisabled() {
		return properties.get(DISABLED) != 0;
	}

	/** Majuscule + clic : du bloc vers l'inventaire, ou de l'inventaire vers le bon emplacement. */
	@Override
	public ItemStack quickMove(PlayerEntity player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasStack()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		boolean moved = index < StabilizerBlockEntity.SIZE
				? insertItem(stack, StabilizerBlockEntity.SIZE, slots.size(), true)
				// insertItem tient compte de canInsert : chaque objet ne va que dans son emplacement
				: insertItem(stack, 0, StabilizerBlockEntity.SIZE, false);
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setStack(ItemStack.EMPTY);
		} else {
			slot.markDirty();
		}
		return original;
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return canUse(context, player, ModBlocks.STABILIZER);
	}
}
