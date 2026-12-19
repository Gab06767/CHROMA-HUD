package dev.chroma.hud.mixin;

import dev.chroma.hud.ChromaConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public interface CriticalSoundMixin {
    @Invoker("playServerSideSound")
    void chromaHud$playServerSideSound(SoundEvent sound);

    @Redirect(
        method = "attackVisualEffects",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;playServerSideSound(Lnet/minecraft/sounds/SoundEvent;)V"),
        require = 0
    )
    private void chromaHud$replaceCriticalSound(Player player, SoundEvent original) {
        CriticalSoundMixin invoker = (CriticalSoundMixin)(Object)player;
        if (original != SoundEvents.PLAYER_ATTACK_CRIT) {
            invoker.chromaHud$playServerSideSound(original);
            return;
        }
        String choice = ChromaConfig.critSound();
        if ("OFF".equals(choice)) return;
        SoundEvent replacement = switch (choice) {
            case "ORBITAL" -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case "SOFT" -> SoundEvents.PLAYER_LEVELUP;
            default -> SoundEvents.PLAYER_ATTACK_CRIT;
        };
        invoker.chromaHud$playServerSideSound(replacement);
    }
}