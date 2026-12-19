package dev.chroma.hud.mixin;

import dev.chroma.hud.ChromaHudScreen;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Unique private boolean chromaHud$rightShiftWasDown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void chromaHud$checkMenuKey(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !chromaHud$rightShiftWasDown && client.currentScreen == null) {
            client.setScreen(new ChromaHudScreen());
        }
        chromaHud$rightShiftWasDown = down;
    }
}