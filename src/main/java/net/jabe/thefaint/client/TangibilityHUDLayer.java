package net.jabe.thefaint.client;

import net.jabe.thefaint.attachments.Tangibility;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import static net.jabe.thefaint.attachments.TangibilityAttachment.TANGIBILITY;

public class TangibilityHUDLayer {
    private static final Identifier FULL_SPRITE = Identifier.withDefaultNamespace("hud/air");
    private static final Identifier EMPTY_SPRITE = Identifier.withDefaultNamespace("hud/air_empty");

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker tracker) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        Tangibility tangibility = player.getData(TANGIBILITY);

        int fullBubbles = Mth.ceil(tangibility.current() * 10.0F / tangibility.max());

        Hud hud = Minecraft.getInstance().gui.hud;
        int xRight = graphics.guiWidth() / 2 + 91;
        int y = graphics.guiHeight() - hud.rightHeight;
        for (int i = 0; i < 10; i++) {
            int x = xRight - i * 8 - 9;
            Identifier sprite = i < fullBubbles ? FULL_SPRITE : EMPTY_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 9, 9);
        }
        hud.rightHeight += 10;
    }
}
