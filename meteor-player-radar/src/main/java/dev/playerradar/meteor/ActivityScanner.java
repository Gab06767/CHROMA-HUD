package dev.playerradar.meteor;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ActivityScanner extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Integer> maxChunksPerTick = sgGeneral.add(new IntSetting.Builder()
        .name("chunks-per-tick")
        .description("Maximum queued chunk packets analysed per client tick.")
        .defaultValue(1).min(1).max(4).sliderRange(1, 4).build()
    );

    private final Setting<Boolean> ignoreCommonTerrain = sgGeneral.add(new BoolSetting.Builder()
        .name("filter-common-blocks")
        .description("Ignore common terrain palette entries to reduce obvious false positives.")
        .defaultValue(true).build()
    );

    private final Setting<Integer> renderDistance = sgRender.add(new IntSetting.Builder()
        .name("render-distance-chunks")
        .description("Maximum distance from you at which detected chunk signals are drawn.")
        .defaultValue(32).min(2).max(128).sliderRange(2, 64).build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color").description("Fill color for signal chunk boxes.")
        .defaultValue(new SettingColor(255, 170, 35, 25)).build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color").description("Outline color for signal chunk boxes.")
        .defaultValue(new SettingColor(255, 170, 35, 230)).build()
    );

    private final Queue<ClientboundLevelChunkWithLightPacket> pending = new ArrayDeque<>();
    private final Map<Long, Signal> signals = new ConcurrentHashMap<>();

    private record Signal(BlockPos center, long detectedAt) {}

    public ActivityScanner() {
        super(PlayerRadarAddon.CATEGORY, "activity-scanner",
            "Highlights chunks with unusual palette data. This is not a player locator and can produce false positives.");
    }

    @Override
    public void onActivate() {
        pending.clear();
        signals.clear();
    }

    @Override
    public void onDeactivate() {
        pending.clear();
        signals.clear();
    }

    @EventHandler
    private void onPacket(PacketEvent.Receive event) {
        if (event.packet instanceof ClientboundLevelChunkWithLightPacket packet) {
            synchronized (pending) {
                if (pending.size() < 256) pending.add(packet);
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.level == null || mc.player == null) {
            synchronized (pending) { pending.clear(); }
            signals.clear();
            return;
        }

        for (int i = 0; i < maxChunksPerTick.get(); i++) {
            ClientboundLevelChunkWithLightPacket packet;
            synchronized (pending) { packet = pending.poll(); }
            if (packet == null) break;
            analyse(packet);
        }
    }

    private void analyse(ClientboundLevelChunkWithLightPacket packet) {
        if (mc.level == null) return;
        int chunkX = packet.x();
        int chunkZ = packet.z();
        if (mc.level.getChunkSource().getChunkForLighting(chunkX, chunkZ) != null) return;

        try {
            LevelChunk chunk = new LevelChunk(mc.level, new ChunkPos(chunkX, chunkZ));
            chunk.replaceWithPacketData(chunkX, chunkZ, packet.chunkData());
            LevelChunkSection[] sections = chunk.getSections();
            int sectionY = mc.level.getMinY();

            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                LevelChunkSection section = sections[sectionIndex];
                var states = section.getStates();
                Palette<BlockState> palette = getPalette(states);

                if (palette instanceof LinearPalette<BlockState>) {
                    Set<BlockState> present = new HashSet<>();
                    for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                            for (int z = 0; z < 16; z++) present.add(states.get(x, y, z));
                        }
                    }

                    if (palette.getSize() > present.size()) {
                        boolean unusualMissingEntry = false;
                        for (int paletteIndex = 0; paletteIndex < palette.getSize(); paletteIndex++) {
                            BlockState state = palette.valueFor(paletteIndex);
                            if (present.contains(state)) continue;
                            if (ignoreCommonTerrain.get() && isCommonTerrain(state)) continue;
                            unusualMissingEntry = true;
                            break;
                        }

                        if (unusualMissingEntry) {
                            ChunkPos pos = new ChunkPos(chunkX, chunkZ);
                            BlockPos center = new BlockPos(pos.getMiddleBlockX(), sectionY + 8, pos.getMiddleBlockZ());
                            signals.put(((((long) chunkX) & 0xffffffffL) | (((long) chunkZ) << 32)) ^ ((long) sectionIndex << 48), new Signal(center, System.currentTimeMillis()));
                        }
                    }
                }
                sectionY += 16;
            }
        } catch (Throwable ignored) {
            // Chunk packet parsing is version-sensitive; skip unavailable packet data.
        }
    }

    @SuppressWarnings("unchecked")
    private Palette<BlockState> getPalette(PalettedContainer<BlockState> container) throws ReflectiveOperationException {
        Field dataField = PalettedContainer.class.getDeclaredField("data");
        dataField.setAccessible(true);
        Object data = dataField.get(container);

        Method paletteMethod = data.getClass().getDeclaredMethod("palette");
        paletteMethod.setAccessible(true);
        return (Palette<BlockState>) paletteMethod.invoke(data);
    }

    private boolean isCommonTerrain(BlockState state) {
        var block = state.getBlock();
        return block == Blocks.AIR || block == Blocks.CAVE_AIR || block == Blocks.VOID_AIR
            || block == Blocks.STONE || block == Blocks.DEEPSLATE || block == Blocks.DIRT
            || block == Blocks.GRASS_BLOCK || block == Blocks.BEDROCK || block == Blocks.WATER
            || block == Blocks.LAVA || block == Blocks.NETHERRACK || block == Blocks.END_STONE;
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.player == null) return;
        double maxDistance = renderDistance.get() * 16.0;

        for (Signal signal : signals.values()) {
            BlockPos pos = signal.center();
            double dx = mc.player.getX() - pos.getX();
            double dz = mc.player.getZ() - pos.getZ();
            if (Math.sqrt(dx * dx + dz * dz) > maxDistance) continue;

            AABB box = new AABB(pos.getX() - 8, pos.getY() - 8, pos.getZ() - 8,
                pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8);
            event.renderer.box(box, sideColor.get(), lineColor.get(), ShapeMode.Both, 0);
        }
    }
}
