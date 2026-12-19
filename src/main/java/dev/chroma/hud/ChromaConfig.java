package dev.chroma.hud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class ChromaConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chroma-hud.properties");
    private static ChromaTheme theme = ChromaTheme.AMETHYST;
    private static boolean softColors, showHud = true;
    private static boolean apples = true, totems = true, crystals = true, pearls = true;
    private static boolean shields = true, bows = true, statusBars = true;
    private static String critSound = "CLASSIC";
    private ChromaConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            try { theme = ChromaTheme.valueOf(p.getProperty("theme", "AMETHYST")); }
            catch (IllegalArgumentException ignored) { theme = ChromaTheme.AMETHYST; }
            softColors = Boolean.parseBoolean(p.getProperty("softColors", "false"));
            showHud = Boolean.parseBoolean(p.getProperty("showHud", "true"));
            apples = Boolean.parseBoolean(p.getProperty("apples", "true"));
            totems = Boolean.parseBoolean(p.getProperty("totems", "true"));
            crystals = Boolean.parseBoolean(p.getProperty("crystals", "true"));
            pearls = Boolean.parseBoolean(p.getProperty("pearls", "true"));
            shields = Boolean.parseBoolean(p.getProperty("shields", "true"));
            bows = Boolean.parseBoolean(p.getProperty("bows", "true"));
            statusBars = Boolean.parseBoolean(p.getProperty("statusBars", "true"));
            critSound = p.getProperty("critSound", "CLASSIC");
        } catch (IOException e) { ChromaHudClient.LOGGER.error("Could not read CHROMA HUD config", e); }
    }
    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", theme.name()); p.setProperty("softColors", Boolean.toString(softColors));
        p.setProperty("showHud", Boolean.toString(showHud)); p.setProperty("apples", Boolean.toString(apples));
        p.setProperty("totems", Boolean.toString(totems)); p.setProperty("crystals", Boolean.toString(crystals));
        p.setProperty("pearls", Boolean.toString(pearls)); p.setProperty("shields", Boolean.toString(shields));
        p.setProperty("bows", Boolean.toString(bows)); p.setProperty("statusBars", Boolean.toString(statusBars));
        p.setProperty("critSound", critSound);
        try { Files.createDirectories(FILE.getParent()); try (var out = Files.newOutputStream(FILE)) { p.store(out, "CHROMA HUD 2.0 settings"); } }
        catch (IOException e) { ChromaHudClient.LOGGER.error("Could not save CHROMA HUD config", e); }
    }
    public static ChromaTheme theme(){return theme;} public static void setTheme(ChromaTheme v){theme=v;save();refreshItemTextures();}
    public static boolean softColors(){return softColors;} public static void setSoftColors(boolean v){softColors=v;save();}
    public static boolean showHud(){return showHud;} public static void setShowHud(boolean v){showHud=v;save();}
    public static int displayColor(){
        int c=theme.accent(); if(!softColors)return c;
        int a=c>>>24,r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;
        return (a<<24)|(((r+255)/2)<<16)|(((g+255)/2)<<8)|((b+255)/2);
    }
    public static boolean apples(){return apples;} public static void setApples(boolean v){apples=v;save();refreshItemTextures();}
    public static boolean totems(){return totems;} public static void setTotems(boolean v){totems=v;save();refreshItemTextures();}
    public static boolean crystals(){return crystals;} public static void setCrystals(boolean v){crystals=v;save();refreshItemTextures();}
    public static boolean pearls(){return pearls;} public static void setPearls(boolean v){pearls=v;save();refreshItemTextures();}
    public static boolean shields(){return shields;} public static void setShields(boolean v){shields=v;save();refreshItemTextures();}
    public static boolean bows(){return bows;} public static void setBows(boolean v){bows=v;save();refreshItemTextures();}
    public static boolean statusBars(){return statusBars;} public static void setStatusBars(boolean v){statusBars=v;save();}

    public static boolean isRecolorEnabled(String sprite) {
        return switch (sprite) {
            case "golden_apple", "enchanted_golden_apple" -> apples;
            case "totem_of_undying" -> totems;
            case "end_crystal" -> crystals;
            case "ender_pearl" -> pearls;
            case "shield", "shield_base", "shield_base_nopattern", "entity/shield_base", "entity/shield_base_nopattern" -> shields;
            case "bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2",
                 "crossbow", "crossbow_standby", "crossbow_pulling_0",
                 "crossbow_pulling_1", "crossbow_pulling_2", "arrow", "spectral_arrow" -> bows;
            default -> false;
        };
    }

    private static void refreshItemTextures() {
        Minecraft client = Minecraft.getInstance();
        if (client != null) client.reloadResourcePacks();
    }

    public static String critSound(){return critSound;}
    public static void cycleCritSound(){String[] a={"CLASSIC","ORBITAL","SOFT","OFF"};int i=0;for(int n=0;n<a.length;n++)if(a[n].equals(critSound))i=n;critSound=a[(i+1)%a.length];save();}
}