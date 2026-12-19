package dev.chroma.hud.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.chroma.hud.ChromaConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudTintMixin {
    @Redirect(method={"extractHeart","extractArmor","extractFood"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),require=0)
    private static void chromaHud$tintStatusSprites(GuiGraphicsExtractor g,RenderPipeline p,Identifier sprite,int x,int y,int w,int h){
        if(!ChromaConfig.showHud()||!ChromaConfig.statusBars()){g.blitSprite(p,sprite,x,y,w,h);return;}
        String path=sprite.getPath();boolean empty=path.contains("empty")||path.contains("container");
        if(path.contains("heart")||path.contains("food")||path.contains("armor"))g.blitSprite(p,sprite,x,y,w,h,empty?ChromaConfig.theme().dark():ChromaConfig.displayColor());
        else g.blitSprite(p,sprite,x,y,w,h);
    }
    @Inject(method="extractSlot",at=@At("TAIL"),require=0)
    private void chromaHud$markPvpItems(GuiGraphicsExtractor g,int x,int y,DeltaTracker d,Player player,ItemStack stack,int seed,CallbackInfo ci){
        if(!ChromaConfig.showHud()||stack.isEmpty())return;
        boolean selected=(ChromaConfig.crystals()&&stack.is(Items.END_CRYSTAL))
          ||(ChromaConfig.totems()&&stack.is(Items.TOTEM_OF_UNDYING))
          ||(ChromaConfig.apples()&&(stack.is(Items.GOLDEN_APPLE)||stack.is(Items.ENCHANTED_GOLDEN_APPLE)))
          ||(ChromaConfig.pearls()&&stack.is(Items.ENDER_PEARL))
          ||(ChromaConfig.shields()&&stack.is(Items.SHIELD))
          ||(ChromaConfig.bows()&&(stack.is(Items.BOW)||stack.is(Items.CROSSBOW)||stack.is(Items.ARROW)||stack.is(Items.SPECTRAL_ARROW)));
        if(!selected)return;
        int c=ChromaConfig.displayColor(),edge=(0xD0<<24)|(c&0xFFFFFF);
        g.fill(x+1,y+1,x+17,y+2,edge);g.fill(x+1,y+16,x+17,y+17,edge);
        g.fill(x+1,y+2,x+2,y+16,edge);g.fill(x+16,y+2,x+17,y+16,edge);
    }
}