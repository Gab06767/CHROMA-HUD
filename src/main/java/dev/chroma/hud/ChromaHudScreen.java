package dev.chroma.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ChromaHudScreen extends Screen {
    private static final int PANEL=0xF0181722, CARD=0xFF242331, MUTED=0xFFAAA8B8, WHITE=0xFFF7F5FF;
    public ChromaHudScreen(){ super(Component.literal("CHROMA HUD")); }

    @Override protected void init() {
        int panelW=Math.min(760,this.width-32), left=(this.width-panelW)/2;
        int top=Math.max(24,(this.height-440)/2);
        int side=190, right=left+side+24, contentW=panelW-side-44;
        addRenderableWidget(Button.builder(Component.literal("Tema: "+ChromaConfig.theme().displayName()+"  ›"),b->{
            ChromaConfig.setTheme(ChromaConfig.theme().next()); b.setMessage(Component.literal("Tema: "+ChromaConfig.theme().displayName()+"  ›"));
        }).bounds(right,top+74,contentW,26).build());
        addRenderableWidget(Button.builder(Component.literal("Intensidad: "+(ChromaConfig.softColors()?"Suave":"Intensa")),b->{
            ChromaConfig.setSoftColors(!ChromaConfig.softColors()); b.setMessage(Component.literal("Intensidad: "+(ChromaConfig.softColors()?"Suave":"Intensa")));
        }).bounds(right,top+110,contentW,26).build());
        addRenderableWidget(Button.builder(toggle("Manzanas",ChromaConfig.apples()),b->{ChromaConfig.setApples(!ChromaConfig.apples());b.setMessage(toggle("Manzanas",ChromaConfig.apples()));}).bounds(right,top+190,contentW,26).build());
        addRenderableWidget(Button.builder(toggle("Tótems",ChromaConfig.totems()),b->{ChromaConfig.setTotems(!ChromaConfig.totems());b.setMessage(toggle("Tótems",ChromaConfig.totems()));}).bounds(right,top+226,contentW,26).build());
        addRenderableWidget(Button.builder(toggle("Cristales",ChromaConfig.crystals()),b->{ChromaConfig.setCrystals(!ChromaConfig.crystals());b.setMessage(toggle("Cristales",ChromaConfig.crystals()));}).bounds(right,top+262,contentW,26).build());
        addRenderableWidget(Button.builder(toggle("Perlas",ChromaConfig.pearls()),b->{ChromaConfig.setPearls(!ChromaConfig.pearls());b.setMessage(toggle("Perlas",ChromaConfig.pearls()));}).bounds(right,top+298,contentW,26).build());
        addRenderableWidget(Button.builder(Component.literal("Sonido crítico: "+soundName()),b->{ChromaConfig.cycleCritSound();b.setMessage(Component.literal("Sonido crítico: "+soundName()));}).bounds(right,top+350,contentW,26).build());
        addRenderableWidget(Button.builder(Component.literal("HUD: "+(ChromaConfig.showHud()?"ACTIVADO":"DESACTIVADO")),b->{ChromaConfig.setShowHud(!ChromaConfig.showHud());b.setMessage(Component.literal("HUD: "+(ChromaConfig.showHud()?"ACTIVADO":"DESACTIVADO")));}).bounds(left+24,top+380,side-42,26).build());
        addRenderableWidget(Button.builder(Component.literal("CERRAR"),b->onClose()).bounds(this.width/2-55,top+416,110,24).build());
    }
    private static int contentCenter(int width,int side){ return (width-side-44)/2; }\n    private static Component toggle(String name,boolean on){return Component.literal(name+"     "+(on?"● ACTIVADO":"○ DESACTIVADO"));}
    private static String soundName(){return switch(ChromaConfig.critSound()){case "ORBITAL"->"Orbital";case "SOFT"->"Suave";case "OFF"->"Desactivado";default->"Clásico";};}

    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float partialTick){
        super.extractRenderState(g,mouseX,mouseY,partialTick);
        int w=Math.min(760,this.width-32),x=(this.width-w)/2,y=Math.max(24,(this.height-440)/2),side=190;
        g.fill(x,y,x+w,y+450,PANEL);
        g.fill(x,y,x+w,y+3,ChromaConfig.displayColor());
        g.fill(x+14,y+14,x+side+8,y+366,CARD);
        g.fill(x+side+18,y+14,x+w-14,y+366,CARD);
        g.centeredText(font,Component.literal("CHROMA"),x+side/2+11,y+36,WHITE);
        g.centeredText(font,Component.literal("HUD  1.1"),x+side/2+11,y+54,ChromaConfig.displayColor());
        g.centeredText(font,Component.literal("PERSONALIZACIÓN"),x+side/2+11,y+92,MUTED);
        g.centeredText(font,Component.literal("ELEMENTOS PvP"),x+side/2+11,y+122,WHITE);
        g.centeredText(font,Component.literal("SONIDO"),x+side/2+11,y+334,MUTED);
        int rx=x+side+32;
        g.centeredText(font,Component.literal("APARIENCIA"),rx+contentCenter(w,side),y+27,ChromaConfig.displayColor());
        g.centeredText(font,Component.literal("Elige un tema y ajusta su intensidad."),rx+contentCenter(w,side),y+53,MUTED);
        g.centeredText(font,Component.literal("OBJETOS — VISTA PREVIA"),rx+contentCenter(w,side),y+158,ChromaConfig.displayColor());
        String[] names={"MANZANA","TÓTEM","CRISTAL","PERLA"};
        int[] colors={0xFFFFB33D,0xFFFFD75E,0xFFB88CFF,0xFFB8E9FF};
        int gap=8, cardW=(w-side-66-gap*3)/4, cy=y+184;
        for(int i=0;i<4;i++){
            int cx=rx+i*(cardW+gap);
            g.fill(cx,cy,cx+cardW,cy+112,0xFF302E40);
            g.fill(cx,cy,cx+cardW,cy+3,colors[i]);
            g.fill(cx+cardW/2-15,cy+18,cx+cardW/2+15,cy+48,colors[i]);
            g.fill(cx+cardW/2-10,cy+23,cx+cardW/2+10,cy+43,0xFF262431);
            g.centeredText(font,Component.literal(names[i]),cx+cardW/2,cy+62,WHITE);
            g.centeredText(font,Component.literal("PREVIEW"),cx+cardW/2,cy+82,MUTED);
        }
        g.centeredText(font,Component.literal("Activa o desactiva cada objeto por separado."),rx+contentCenter(w,side),y+310,MUTED);
        g.centeredText(font,Component.literal("SONIDO DE CRÍTICO"),rx+contentCenter(w,side),y+338,ChromaConfig.displayColor());
        g.centeredText(font,Component.literal("CHROMA HUD  •  Fabric 1.21+  •  Right Shift"),this.width/2,y+436,MUTED);
    }
}