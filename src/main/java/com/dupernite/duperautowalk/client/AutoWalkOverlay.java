package com.dupernite.duperautowalk.client;

import com.dupernite.duperautowalk.DuperAutoWalk;
import com.dupernite.duperautowalk.config.AutoWalkConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.resources.Identifier;

public final class AutoWalkOverlay {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            DuperAutoWalk.MOD_ID,
            "textures/gui/autowalk.png"
    );

    private AutoWalkOverlay() {
    }

    public static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client != null && AutoWalkController.isEnabled() && AutoWalkConfig.isHudFeedbackEnabled()) {
            int width = client.getWindow().getGuiScaledWidth();
            int height = client.getWindow().getGuiScaledHeight();
            int size = AutoWalkConfig.getIconSize();
            int x = AutoWalkConfig.resolveX(width, size);
            int y = AutoWalkConfig.resolveY(height, size);

            //? if >=26.4 {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, size, size, 16, 16, 16, 16);
            //?} else {
            /*graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, size, size, 16, 16, 16, 16);
            *///?}
        }
    }
}
