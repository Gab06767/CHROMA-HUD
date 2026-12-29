package dev.playerradar.meteor.hud;

import dev.playerradar.meteor.PlayerHistory;
import dev.playerradar.meteor.PlayerRadarAddon;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import java.util.List;

public class PlayerRadarHud extends HudElement {
    public static final HudElementInfo<PlayerRadarHud> INFO =
        new HudElementInfo<>(PlayerRadarAddon.HUD_GROUP, "player-radar", "Compact list of recently observed player positions.", PlayerRadarHud::new);

    public PlayerRadarHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        List<PlayerHistory.Entry> entries = PlayerHistory.latest(6);
        String title = "PLAYER RADAR";
        double width = renderer.textWidth(title, true);
        for (PlayerHistory.Entry e : entries) {
            String line = e.name() + "  " + e.x() + " " + e.y() + " " + e.z();
            width = Math.max(width, renderer.textWidth(line, true));
        }
        double height = renderer.textHeight(true) * (entries.size() + 1) + 8;
        setSize(width + 12, height);
        renderer.quad(x, y, getWidth(), getHeight(), new Color(18, 18, 26, 190));
        renderer.text(title, x + 6, y + 4, new Color(180, 145, 255), true);
        double yOffset = y + renderer.textHeight(true) + 7;
        for (PlayerHistory.Entry e : entries) {
            String line = e.name() + "  " + e.x() + " " + e.y() + " " + e.z();
            renderer.text(line, x + 6, yOffset, Color.WHITE, true);
            yOffset += renderer.textHeight(true);
        }
        if (entries.isEmpty()) renderer.text("No observed players yet", x + 6, yOffset, Color.GRAY, true);
    }
}
