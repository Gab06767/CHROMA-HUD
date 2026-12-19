package dev.chroma.hud;

public enum ChromaTheme {
    AMETHYST("Amethyst", 0xFFB66CFF, 0xFF6D35B5),
    BLOOD_MOON("Blood Moon", 0xFFFF4B5C, 0xFF9E1729),
    CYBERPUNK("Cyberpunk", 0xFFFF4FD8, 0xFF6C35C9),
    OCEAN("Ocean", 0xFF42C9FF, 0xFF176DAB),
    SAKURA("Sakura", 0xFFFFA6C9, 0xFFD85D91),
    EMERALD("Emerald", 0xFF45E6A0, 0xFF16845A),
    RUBY("Ruby", 0xFFFF526F, 0xFF9D2342),
    ICE("Ice", 0xFFB7F4FF, 0xFF4A9CB8),
    SUNSET("Sunset", 0xFFFFA45B, 0xFFB94D55),
    GOLD("Gold", 0xFFFFD45E, 0xFFB27A20),
    VOID("Void", 0xFF9B8CFF, 0xFF453A88),
    MONO("Mono", 0xFFE6E6E6, 0xFF777777);

    private final String displayName;
    private final int accent;
    private final int dark;

    ChromaTheme(String displayName, int accent, int dark) {
        this.displayName = displayName;
        this.accent = accent;
        this.dark = dark;
    }

    public String displayName() { return displayName; }
    public int accent() { return accent; }
    public int dark() { return dark; }

    public ChromaTheme next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
