package dev.chroma.hud.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.chroma.hud.ChromaConfig;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public abstract class HudTintMixin {
    @Redirect(
        method = {"extractHeart", "extractArmor", "extractFood"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        ),
        require = 0
    )
    private void chromaHud$tintStatusSprites(GuiGraphicsExtractor graphics, RenderPipeline pipeline,
                                              Identifier sprite, int x, int y, int width, int height) {
        if (!ChromaConfig.showHud()) {
            graphics.blitSprite(pipeline, sprite, x, y, width, height);
            return;
        }

        String path = sprite.getPath();
        int tint = -1;
        if (path.contains("heart") || path.contains("food") || path.contains("armor")) {
            boolean empty = path.contains("empty") || path.contains("container");
            tint = empty ? ChromaConfig.theme().dark() : ChromaConfig.displayColor();
        }

        if (tint == -1) graphics.blitSprite(pipeline, sprite, x, y, width, height);
        else graphics.blitSprite(pipeline, sprite, x, y, width, height, tint);
    }
}