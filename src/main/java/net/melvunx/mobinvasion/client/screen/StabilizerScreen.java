package net.melvunx.mobinvasion.client.screen;

import net.melvunx.mobinvasion.stabilizer.StabilizerScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

/** Interface du stabilisateur. Fond dessiné en aplats aux couleurs vanilla, en attendant une texture. */
public class StabilizerScreen extends HandledScreen<StabilizerScreenHandler> {
	public static final String NEXT_KEY = "gui.mob-invasion.stabilizer.next";
	public static final String SAVE_KEY = "gui.mob-invasion.stabilizer.save";
	public static final String OFF_KEY = "gui.mob-invasion.stabilizer.off";
	public static final String DISABLED_KEY = "gui.mob-invasion.stabilizer.disabled";

	private static final int PANEL = 0xFFC6C6C6;
	private static final int BORDER = 0xFF373737;
	private static final int SLOT = 0xFF8B8B8B;
	private static final int TEXT = 0x404040;
	private static final int TEXT_X = 52;

	public StabilizerScreen(StabilizerScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		context.fill(x - 1, y - 1, x + backgroundWidth + 1, y + backgroundHeight + 1, BORDER);
		context.fill(x, y, x + backgroundWidth, y + backgroundHeight, PANEL);
		for (Slot slot : handler.slots) {
			context.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, BORDER);
			context.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, SLOT);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		super.drawForeground(context, mouseX, mouseY);
		int seconds = handler.getSecondsLeft();
		Text state;
		if (handler.isDisabled()) {
			state = Text.translatable(DISABLED_KEY);
		} else if (seconds > 0) {
			state = Text.translatable(NEXT_KEY, String.format("%d:%02d", seconds / 60, seconds % 60));
		} else {
			state = Text.translatable(OFF_KEY);
		}
		context.drawText(textRenderer, state, TEXT_X, StabilizerScreenHandler.FUEL_Y + 4, TEXT, false);
		context.drawText(textRenderer, Text.translatable(SAVE_KEY, handler.getSavePercent()),
				TEXT_X, StabilizerScreenHandler.BOOK_Y + 4, TEXT, false);
	}
}
