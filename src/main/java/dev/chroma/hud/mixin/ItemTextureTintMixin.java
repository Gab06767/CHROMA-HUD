package dev.chroma.hud.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.chroma.hud.ChromaConfig;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.class)
public abstract class ItemTextureTintMixin {
    @Shadow @Final private Identifier name;
    @Shadow @Final private NativeImage originalImage;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void chromaHud$tintItemSprite(CallbackInfo ci) {
        if (!"minecraft".equals(name.getNamespace())) return;
        String path = name.getPath();
        String sprite;
        if (path.startsWith("item/")) sprite = path.substring(5);
        else if (path.equals("entity/shield_base") || path.equals("entity/shield_base_nopattern")) sprite = path;
        else return;
        if (!ChromaConfig.isRecolorEnabled(sprite)) return;

        int tint = ChromaConfig.displayColor();
        int tr = (tint >> 16) & 255, tg = (tint >> 8) & 255, tb = tint & 255;
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                int pixel = originalImage.getPixel(x, y);
                int alpha = pixel >>> 24;
                if (alpha == 0) continue;
                int r = (pixel >> 16) & 255, g = (pixel >> 8) & 255, b = pixel & 255;
                int lum = (r * 54 + g * 183 + b * 19) >> 8;
                int nr = clamp((r * 42 + (tr * lum / 255) * 58) / 100);
                int ng = clamp((g * 42 + (tg * lum / 255) * 58) / 100);
                int nb = clamp((b * 42 + (tb * lum / 255) * 58) / 100);
                originalImage.setPixel(x, y, (alpha << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}