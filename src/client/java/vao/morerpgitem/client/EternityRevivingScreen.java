package vao.morerpgitem.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Pure black overlay screen displayed while Eternity Belt is reviving the player.
 */
public class EternityRevivingScreen extends Screen {
	private static final Text REVIVING_TEXT = Text.literal("Reviving...");

	public EternityRevivingScreen() {
		super(REVIVING_TEXT);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, this.width, this.height, 0xFF000000);
		context.drawCenteredTextWithShadow(
				this.textRenderer,
				REVIVING_TEXT,
				this.width / 2,
				this.height / 2 - this.textRenderer.fontHeight / 2,
				0xFFF5E6C4
		);
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, this.width, this.height, 0xFF000000);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
