package com.totemchooser;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Grid of totem icons. Click one to select it; the first button resets to the vanilla totem. */
public class TotemChooserScreen extends Screen {
	private static final int COLS = 6;
	private static final int ROWS = 3;
	private static final int CELL = 44;   // button size
	private static final int GAP = 4;
	private static final int ICON_SCALE = 2; // 16px texture drawn at 32px
	private static final int PER_PAGE = COLS * ROWS;

	private int page = 0;

	public TotemChooserScreen() {
		super(Text.translatable("screen.totemchooser.title"));
	}

	private int pageCount() {
		int n = TotemSelection.all().size();
		return Math.max(1, (n + PER_PAGE - 1) / PER_PAGE);
	}

	private int gridLeft() {
		return (this.width - (COLS * CELL + (COLS - 1) * GAP)) / 2;
	}

	private int gridTop() {
		return 36;
	}

	@Override
	protected void init() {
		List<String> all = TotemSelection.all();
		int start = page * PER_PAGE;

		for (int i = 0; i < PER_PAGE; i++) {
			int index = start + i;
			if (index >= all.size()) break;
			String id = all.get(index);
			int x = gridLeft() + (i % COLS) * (CELL + GAP);
			int y = gridTop() + (i / COLS) * (CELL + GAP);

			ButtonWidget b = ButtonWidget.builder(Text.empty(), btn -> {
					TotemSelection.select(id);
				})
				.dimensions(x, y, CELL, CELL)
				.tooltip(Tooltip.of(Text.literal(TotemSelection.displayName(id))))
				.build();
			this.addDrawableChild(b);
		}

		int bottom = gridTop() + ROWS * (CELL + GAP) + 6;
		int cx = this.width / 2;

		this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), btn -> {
			page = (page - 1 + pageCount()) % pageCount();
			this.clearAndInit();
		}).dimensions(cx - 110, bottom, 30, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), btn -> {
			page = (page + 1) % pageCount();
			this.clearAndInit();
		}).dimensions(cx + 80, bottom, 30, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.totemchooser.reset"), btn -> {
			TotemSelection.select(null);
		}).dimensions(cx - 70, bottom, 70, 20).build());

		this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), btn -> {
			this.close();
		}).dimensions(cx + 2, bottom, 70, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);

		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFFFF);

		List<String> all = TotemSelection.all();
		int start = page * PER_PAGE;
		String selected = TotemSelection.selected();

		for (int i = 0; i < PER_PAGE; i++) {
			int index = start + i;
			if (index >= all.size()) break;
			String id = all.get(index);
			int x = gridLeft() + (i % COLS) * (CELL + GAP);
			int y = gridTop() + (i / COLS) * (CELL + GAP);

			if (id.equals(selected)) {
				// green frame around the chosen totem
				int c = 0xFF55FF55;
				context.fill(x - 2, y - 2, x + CELL + 2, y, c);
				context.fill(x - 2, y + CELL, x + CELL + 2, y + CELL + 2, c);
				context.fill(x - 2, y, x, y + CELL, c);
				context.fill(x + CELL, y, x + CELL + 2, y + CELL, c);
			}

			int tex = TotemSelection.size(id);
			int size = 16 * ICON_SCALE;
			int ix = x + (CELL - size) / 2;
			int iy = y + (CELL - size) / 2;
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(ix, iy);
			float k = (float) size / tex;
			context.getMatrices().scale(k, k);
			context.drawTexture(RenderPipelines.GUI_TEXTURED, TotemSelection.texture(id), 0, 0, 0f, 0f, tex, tex, tex, tex);
			context.getMatrices().popMatrix();
		}

		context.drawCenteredTextWithShadow(this.textRenderer,
			Text.literal((page + 1) + " / " + pageCount()),
			this.width / 2, gridTop() + ROWS * (CELL + GAP) + 12 + 22, 0xFFAAAAAA);
	}
}
