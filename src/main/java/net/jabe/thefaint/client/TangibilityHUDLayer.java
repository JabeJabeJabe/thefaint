package net.jabe.thefaint.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class TangibilityHUDLayer {
    private static final Identifier sprite = Identifier.withDefaultNamespace("hud/air");

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker tracker) {
        Hud hud = Minecraft.getInstance().gui.hud;
        int xRight = graphics.guiWidth() / 2 + 91;
        int y = graphics.guiHeight() - hud.rightHeight;
        for (int i = 0; i < 10; i++) {
            int x = xRight - i * 8 - 9;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 9, 9);
        }
        hud.rightHeight += 10;
    }
}
