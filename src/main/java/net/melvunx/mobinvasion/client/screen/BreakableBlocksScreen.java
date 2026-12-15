package net.melvunx.mobinvasion.client.screen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.List;
import java.util.stream.StreamSupport;

/** Édition de la liste des blocs creusables : une entrée par ligne, bloc ou #étiquette. */
public class BreakableBlocksScreen extends Screen {
	private static final String KEY = "portal_mob_breakable_blocks";
	private static final String TITLE_KEY = ModConfigScreen.PREFIX + KEY + ".title";
	private static final String RESET_KEY = ModConfigScreen.PREFIX + KEY + ".reset";
	private static final int BOX_WIDTH = 310;
	private static final int BOX_TOP = 32;
	private static final int BOTTOM_MARGIN = 36;
	private static final int BUTTON_WIDTH = 150;
	private static final int GAP = 10;

	private final Screen parent;
	private final JsonObject draft;
	private final Runnable onChange;
	/** Gardé à part de la zone de texte : redimensionner la fenêtre recrée les widgets. */
	private String text;

	public BreakableBlocksScreen(Screen parent, JsonObject draft, Runnable onChange) {
		super(Text.translatable(TITLE_KEY));
		this.parent = parent;
		this.draft = draft;
		this.onChange = onChange;
		this.text = String.join("\n", StreamSupport.stream(draft.getAsJsonArray(KEY).spliterator(), false)
				.map(element -> element.getAsString()).toList());
	}

	@Override
	protected void init() {
		int left = (width - BOX_WIDTH) / 2;
		EditBoxWidget box = new EditBoxWidget(textRenderer, left, BOX_TOP, BOX_WIDTH, height - BOX_TOP - BOTTOM_MARGIN,
				Text.literal("minecraft:stone"), title);
		box.setText(text);
		box.setChangeListener(value -> text = value);
		addDrawableChild(box);
		int buttonY = height - BOTTOM_MARGIN + 8;
		addDrawableChild(ButtonWidget.builder(Text.translatable(RESET_KEY),
						button -> box.setText(String.join("\n", ModConfig.DEFAULT_BREAKABLE_BLOCKS)))
				.dimensions(left, buttonY, BUTTON_WIDTH, 20).build());
		addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> close())
				.dimensions(left + BUTTON_WIDTH + GAP, buttonY, BUTTON_WIDTH, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
	}

	@Override
	public void close() {
		List<String> entries = text.lines().map(String::trim).filter(line -> !line.isEmpty()).toList();
		JsonArray array = new JsonArray();
		entries.forEach(array::add);
		if (!array.equals(draft.getAsJsonArray(KEY))) {
			draft.add(KEY, array);
			onChange.run();
		}
		client.setScreen(parent);
	}
}
