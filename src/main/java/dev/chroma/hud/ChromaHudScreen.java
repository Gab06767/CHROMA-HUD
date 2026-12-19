package dev.chroma.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ChromaHudScreen extends Screen {
    private static final int PANEL=0xF0141520, CARD=0xFF202331, CARD2=0xFF292D3D, MUTED=0xFF9BA4B8, WHITE=0xFFF4F6FF;
    public ChromaHudScreen(){super(Component.literal("CHROMA HUD 2.0"));}
    @Override protected void init(){
        int w=Math.min(820,this.width-28), x=(this.width-w)/2, y=Math.max(18,(this.height-490)/2);
        int right=x+260, rw=w-284;
        addRenderableWidget(Button.builder(Component.literal("TEMA  ‹  "+ChromaConfig.theme().displayName()+"  ›"),b->{ChromaConfig.setTheme(ChromaConfig.theme().next());b.setMessage(Component.literal("TEMA  ‹  "+ChromaConfig.theme().displayName()+"  ›"));}).bounds(right,y+82,rw,28).build());
        addRenderableWidget(Button.builder(Component.literal("INTENSIDAD: "+(ChromaConfig.softColors()?"SUAVE":"INTENSA")),b->{ChromaConfig.setSoftColors(!ChromaConfig.softColors());b.setMessage(Component.literal("INTENSIDAD: "+(ChromaConfig.softColors()?"SUAVE":"INTENSA")));}).bounds(right,y+118,rw,28).build());
        addRenderableWidget(toggle("HUD / INTERFAZ",ChromaConfig.showHud(),v->ChromaConfig.setShowHud(v),right,y+164,rw));
        addRenderableWidget(toggle("BARRAS: VIDA · ARMADURA · HAMBRE",ChromaConfig.statusBars(),v->ChromaConfig.setStatusBars(v),right,y+200,rw));
        addRenderableWidget(toggle("MANZANAS DORADAS",ChromaConfig.apples(),v->ChromaConfig.setApples(v),right,y+236,rw));
        addRenderableWidget(toggle("TÓTEMS",ChromaConfig.totems(),v->ChromaConfig.setTotems(v),right,y+272,rw));
        addRenderableWidget(toggle("CRISTALES",ChromaConfig.crystals(),v->ChromaConfig.setCrystals(v),right,y+308,rw));
        addRenderableWidget(toggle("PERLAS",ChromaConfig.pearls(),v->ChromaConfig.setPearls(v),right,y+344,rw));
        addRenderableWidget(toggle("ESCUDOS",ChromaConfig.shields(),v->ChromaConfig.setShields(v),right,y+380,rw));
        addRenderableWidget(toggle("ARCOS Y BALLESTAS",ChromaConfig.bows(),v->ChromaConfig.setBows(v),right,y+416,rw));
        addRenderableWidget(Button.builder(Component.literal("SONIDO DE CRÍTICO: "+soundName()),b->{ChromaConfig.cycleCritSound();b.setMessage(Component.literal("SONIDO DE CRÍTICO: "+soundName()));}).bounds(x+18,y+430,224,28).build());
        addRenderableWidget(Button.builder(Component.literal("CERRAR"),b->onClose()).bounds(this.width/2-55,y+466,110,24).build());
    }
    private interface Change{void set(boolean value);}
    private Button toggle(String name,boolean value,Change change,int x,int y,int w){
        return Button.builder(label(name,value),b->{boolean next=!valueOf(b.getMessage().getString());change.set(next);b.setMessage(label(name,next));}).bounds(x,y,w,27).build();
    }
    private boolean valueOf(String s){return s.contains("ACTIVADO");}
    private Component label(String n,boolean on){return Component.literal(n+"     "+(on?"● ACTIVADO":"○ DESACTIVADO"));}
    private String soundName(){return switch(ChromaConfig.critSound()){case "ORBITAL"->"ORBITAL";case "SOFT"->"SUAVE";case "OFF"->"DESACTIVADO";default->"CLÁSICO";};}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float pt){
        super.extractRenderState(g,mx,my,pt);
        int w=Math.min(820,this.width-28),x=(this.width-w)/2,y=Math.max(18,(this.height-490)/2),left=250;
        g.fill(0,0,this.width,this.height,0x99080A12);
        g.fill(x,y,x+w,y+494,PANEL);g.fill(x,y,x+w,y+3,ChromaConfig.displayColor());
        g.fill(x+12,y+14,x+left,y+414,CARD);g.fill(x+left+10,y+14,x+w-12,y+414,CARD);
        g.fill(x+20,y+24,x+26,y+72,ChromaConfig.displayColor());
        g.centeredText(font,"CHROMA",x+132,y+35,WHITE);
        g.centeredText(font,"HUD 2.0",x+132,y+55,ChromaConfig.displayColor());
        g.centeredText(font,"PVP CUSTOMIZATION",x+132,y+104,MUTED);
        g.centeredText(font,"12 COLOUR THEMES",x+132,y+136,WHITE);
        g.centeredText(font,"LIVE ITEM PREVIEW",x+132,y+178,ChromaConfig.displayColor());
        preview(g,new ItemStack(Items.GOLDEN_APPLE),"GOLDEN APPLE",x+30,y+204,0xFFFFB84A);
        preview(g,new ItemStack(Items.TOTEM_OF_UNDYING),"TOTEM",x+138,y+204,0xFFFFD65C);
        preview(g,new ItemStack(Items.END_CRYSTAL),"END CRYSTAL",x+30,y+300,0xFFB88CFF);
        preview(g,new ItemStack(Items.ENDER_PEARL),"ENDER PEARL",x+138,y+300,0xFF75D9E8);
        g.centeredText(font,"Los iconos son los objetos reales del juego.",x+132,y+398,MUTED);
        int cx=x+left+10+(w-left-22)/2;
        g.centeredText(font,"APARIENCIA Y ELEMENTOS",cx,y+35,ChromaConfig.displayColor());
        g.centeredText(font,"Cada interruptor se guarda automáticamente.",cx,y+59,MUTED);
        g.fill(x+18,y+424,x+242,y+460,CARD2);
        g.centeredText(font,"AUDIO",x+130,y+438,WHITE);
        g.centeredText(font,"Cambia el sonido de crítico",x+130,y+452,MUTED);
        g.centeredText(font,"CHROMA HUD 2.0  •  RIGHT SHIFT",this.width/2,y+482,MUTED);
    }
    private void preview(GuiGraphicsExtractor g,ItemStack stack,String name,int x,int y,int accent){
        g.fill(x,y,x+88,y+84,CARD2);g.fill(x,y,x+88,y+3,accent);
        g.item(stack,x+34,y+13);
        g.centeredText(font,name,x+44,y+58,WHITE);
        g.centeredText(font,"MINECRAFT",x+44,y+71,MUTED);
    }
}