package com.futuregadgets.client;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RadarDataPacket;
import com.futuregadgets.network.RequestRadarPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RadarMapScreen extends Screen {
    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 236;
    private static final int MAP_SIZE = 160;
    private static final int CELLS = 32;
    private static final int CELL_PX = MAP_SIZE / CELLS;
    private static final int[] SCALES = {128, 256, 512};

    private final List<RadarDataPacket.RadarTarget> targets = new ArrayList<>();
    private final int[] colors = new int[CELLS * CELLS];

    private int left;
    private int top;
    private int mapX;
    private int mapY;
    private int scaleIndex = 1;
    private int refreshTimer;
    private int colorsCenterX;
    private int colorsCenterZ;
    private int colorsScale = -1;
    private boolean terrainDirty = true;
    private RadarDataPacket.RadarTarget hovered;

    public RadarMapScreen() {
        super(Component.translatable("gui.futuregadgets.radar"));
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        this.mapX = this.left + 14;
        this.mapY = this.top + 24;
        this.targets.clear();
        this.targets.addAll(RadarClientData.targets());
        this.terrainDirty = true;

        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.radar.zoom"),
                        button -> {
                            this.scaleIndex = (this.scaleIndex + 1) % SCALES.length;
                            this.terrainDirty = true;
                        })
                .bounds(this.left + 14, this.top + 192, 82, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.radar.refresh"),
                        button -> ModNetwork.sendToServer(new RequestRadarPacket()))
                .bounds(this.left + 99, this.top + 192, 82, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.radar.close"),
                        button -> this.onClose())
                .bounds(this.left + 184, this.top + 192, 82, 20)
                .build());
        ModNetwork.sendToServer(new RequestRadarPacket());
    }

    public void setTargets(List<RadarDataPacket.RadarTarget> newTargets) {
        this.targets.clear();
        this.targets.addAll(newTargets);
    }

    @Override
    public void tick() {
        super.tick();
        this.refreshTimer++;
        if (this.refreshTimer % 10 == 0) {
            ModNetwork.sendToServer(new RequestRadarPacket());
        }
        if (this.refreshTimer % 40 == 0) {
            this.terrainDirty = true;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + PANEL_HEIGHT, 0xE0202030);
        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + 2, 0xFF6C8CFF);
        graphics.drawString(this.font, this.title, this.left + 12, this.top + 9, 0xFFFFFF, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.radar.subtitle"),
                this.left + 90, this.top + 9, 0xFF808090, false);

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && Minecraft.getInstance().level != null) {
            this.renderTerrain(graphics, player);
            this.renderGrid(graphics);
            this.renderTargets(graphics, player, mouseX, mouseY);
            this.renderPlayer(graphics, player);
            this.renderOtherDimensions(graphics);
        }

        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.radar.footer",
                        SCALES[this.scaleIndex], this.targets.size()),
                this.left + 14, this.top + 218, 0xFFB0B0C0, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.radar.hint"),
                this.left + 14, this.top + 228, 0xFF707080, false);

        super.render(graphics, mouseX, mouseY, partialTick);

        if (this.hovered != null) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal(this.hovered.name()).withStyle(ChatFormatting.WHITE));
            lines.add(Component.literal(formatDimension(this.hovered.dimension())
                    + "  " + this.hovered.x() + ", " + this.hovered.y() + ", " + this.hovered.z())
                    .withStyle(ChatFormatting.GRAY));
            if (this.hovered.sameDimension()) {
                lines.add(Component.translatable("gui.futuregadgets.radar.distance",
                        String.format("%.1f", this.hovered.distance())).withStyle(ChatFormatting.AQUA));
            }
            lines.add(Component.translatable("gui.futuregadgets.radar.remaining",
                    Math.max(0L, this.hovered.remainingTicks()) / 20L).withStyle(ChatFormatting.DARK_GRAY));
            graphics.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
        }
    }

    private void renderTerrain(GuiGraphics graphics, LocalPlayer player) {
        int scale = SCALES[this.scaleIndex];
        int blocksPerCell = Math.max(1, scale / CELLS);
        int centerX = player.getBlockX();
        int centerZ = player.getBlockZ();
        boolean moved = Math.abs(centerX - this.colorsCenterX) >= blocksPerCell * 2
                || Math.abs(centerZ - this.colorsCenterZ) >= blocksPerCell * 2;
        if (!this.terrainDirty && !moved && this.colorsScale == scale) {
            this.drawTerrain(graphics);
            return;
        }

        Level level = player.level();
        int baseX = centerX - scale / 2;
        int baseZ = centerZ - scale / 2;
        for (int cz = 0; cz < CELLS; cz++) {
            for (int cx = 0; cx < CELLS; cx++) {
                int worldX = baseX + cx * blocksPerCell + blocksPerCell / 2;
                int worldZ = baseZ + cz * blocksPerCell + blocksPerCell / 2;
                this.colors[cz * CELLS + cx] = sampleColor(level, worldX, worldZ, player.getBlockY());
            }
        }
        this.colorsCenterX = centerX;
        this.colorsCenterZ = centerZ;
        this.colorsScale = scale;
        this.terrainDirty = false;
        this.drawTerrain(graphics);
    }

    private void drawTerrain(GuiGraphics graphics) {
        for (int cz = 0; cz < CELLS; cz++) {
            for (int cx = 0; cx < CELLS; cx++) {
                int x = this.mapX + cx * CELL_PX;
                int y = this.mapY + cz * CELL_PX;
                graphics.fill(x, y, x + CELL_PX, y + CELL_PX, this.colors[cz * CELLS + cx]);
            }
        }
    }

    private static int sampleColor(Level level, int x, int z, int playerY) {
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return 0xFF181820;
        }
        int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        if (height <= level.getMinBuildHeight()) {
            return 0xFF101018;
        }
        BlockPos pos = new BlockPos(x, height - 1, z);
        BlockState state = level.getBlockState(pos);
        MapColor mapColor = state.getMapColor(level, pos);
        int rgb = mapColor.calculateRGBColor(MapColor.Brightness.NORMAL);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float shade = 0.85F + (height - playerY) * 0.02F;
        shade = Math.max(0.62F, Math.min(1.28F, shade));
        r = Math.min(255, (int) (r * shade));
        g = Math.min(255, (int) (g * shade));
        b = Math.min(255, (int) (b * shade));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void renderGrid(GuiGraphics graphics) {
        graphics.fill(this.mapX - 1, this.mapY - 1, this.mapX + MAP_SIZE + 1, this.mapY, 0xFF101018);
        graphics.fill(this.mapX - 1, this.mapY + MAP_SIZE, this.mapX + MAP_SIZE + 1, this.mapY + MAP_SIZE + 1, 0xFF101018);
        graphics.fill(this.mapX - 1, this.mapY, this.mapX, this.mapY + MAP_SIZE, 0xFF101018);
        graphics.fill(this.mapX + MAP_SIZE, this.mapY, this.mapX + MAP_SIZE + 1, this.mapY + MAP_SIZE, 0xFF101018);
        for (int i = 4; i < CELLS; i += 4) {
            int x = this.mapX + i * CELL_PX;
            int y = this.mapY + i * CELL_PX;
            graphics.fill(x, this.mapY, x + 1, this.mapY + MAP_SIZE, 0x30FFFFFF);
            graphics.fill(this.mapX, y, this.mapX + MAP_SIZE, y + 1, 0x30FFFFFF);
        }
        int centerX = this.mapX + MAP_SIZE / 2;
        int centerY = this.mapY + MAP_SIZE / 2;
        graphics.fill(centerX, this.mapY, centerX + 1, this.mapY + MAP_SIZE, 0x40FFFFFF);
        graphics.fill(this.mapX, centerY, this.mapX + MAP_SIZE, centerY + 1, 0x40FFFFFF);
        graphics.drawString(this.font, "N", centerX - 3, this.mapY - 10, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "S", centerX - 3, this.mapY + MAP_SIZE + 3, 0xFFB0B0C0, false);
        graphics.drawString(this.font, "W", this.mapX - 12, centerY - 4, 0xFFB0B0C0, false);
        graphics.drawString(this.font, "E", this.mapX + MAP_SIZE + 4, centerY - 4, 0xFFB0B0C0, false);
    }

    private void renderTargets(GuiGraphics graphics, LocalPlayer player, int mouseX, int mouseY) {
        this.hovered = null;
        int scale = SCALES[this.scaleIndex];
        double pixelsPerBlock = MAP_SIZE / (double) scale;
        int centerX = this.mapX + MAP_SIZE / 2;
        int centerY = this.mapY + MAP_SIZE / 2;

        for (RadarDataPacket.RadarTarget target : this.targets) {
            if (!target.sameDimension()) {
                continue;
            }
            double dx = target.x() + 0.5D - player.getX();
            double dz = target.z() + 0.5D - player.getZ();
            int x = (int) Math.round(centerX + dx * pixelsPerBlock);
            int y = (int) Math.round(centerY + dz * pixelsPerBlock);
            boolean outside = x < this.mapX + 6 || x > this.mapX + MAP_SIZE - 6
                    || y < this.mapY + 6 || y > this.mapY + MAP_SIZE - 6;
            x = Math.max(this.mapX + 6, Math.min(this.mapX + MAP_SIZE - 6, x));
            y = Math.max(this.mapY + 6, Math.min(this.mapY + MAP_SIZE - 6, y));
            int color = styleColor(target.style());
            drawMarker(graphics, x, y, target.style(), outside ? 3 : 4, color);
            if (Math.abs(mouseX - x) <= 7 && Math.abs(mouseY - y) <= 7) {
                this.hovered = target;
            }
        }
    }

    private void renderPlayer(GuiGraphics graphics, LocalPlayer player) {
        int centerX = this.mapX + MAP_SIZE / 2;
        int centerY = this.mapY + MAP_SIZE / 2;
        double yaw = Math.toRadians(player.getYRot());
        double dx = -Math.sin(yaw);
        double dz = Math.cos(yaw);
        for (int i = 2; i <= 10; i += 2) {
            int x = (int) Math.round(centerX + dx * i);
            int y = (int) Math.round(centerY + dz * i);
            graphics.fill(x - 1, y - 1, x + 1, y + 1, 0xFF101018);
        }
        for (int i = 2; i <= 10; i += 2) {
            int x = (int) Math.round(centerX + dx * i);
            int y = (int) Math.round(centerY + dz * i);
            graphics.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
        }
        graphics.fill(centerX - 3, centerY - 3, centerX + 3, centerY + 3, 0xFF101018);
        graphics.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFFFFFF);
    }

    private void renderOtherDimensions(GuiGraphics graphics) {
        List<RadarDataPacket.RadarTarget> others = this.targets.stream()
                .filter(target -> !target.sameDimension())
                .toList();
        if (others.isEmpty()) {
            return;
        }
        int x = this.left + 186;
        int y = this.top + 26;
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.radar.other_dimensions"),
                x, y, 0xFFB0B0C0, false);
        y += 14;
        for (RadarDataPacket.RadarTarget target : others) {
            if (y > this.top + 180) {
                break;
            }
            String name = this.font.plainSubstrByWidth(target.name(), 82);
            graphics.drawString(this.font, name, x, y, styleColor(target.style()), false);
            y += 11;
            String dimension = this.font.plainSubstrByWidth(formatDimension(target.dimension()), 82);
            graphics.drawString(this.font, dimension, x, y, 0xFF707080, false);
            y += 13;
        }
    }

    private static void drawMarker(GuiGraphics graphics, int x, int y, int style, int size, int color) {
        drawShape(graphics, x, y, style, size + 1, 0xFF101018);
        drawShape(graphics, x, y, style, size, color);
    }

    private static void drawShape(GuiGraphics graphics, int x, int y, int style, int size, int color) {
        if (size <= 0) {
            return;
        }
        switch (style) {
            case 0 -> {
                for (int i = 0; i <= size; i++) {
                    graphics.fill(x - i, y - size + i, x + i + 1, y - size + i + 1, color);
                }
            }
            case 1 -> {
                for (int dy = -size; dy <= size; dy++) {
                    int width = size - Math.abs(dy);
                    graphics.fill(x - width, y + dy, x + width + 1, y + dy + 1, color);
                }
            }
            case 2 -> {
                for (int dy = -size; dy <= size; dy++) {
                    int width = (int) Math.sqrt(Math.max(0, size * size - dy * dy));
                    graphics.fill(x - width, y + dy, x + width + 1, y + dy + 1, color);
                }
            }
            case 3 -> {
                graphics.fill(x - 1, y - size, x + 2, y + size + 1, color);
                graphics.fill(x - size, y - 1, x + size + 1, y + 2, color);
            }
            case 4 -> graphics.fill(x - size, y - size, x + size + 1, y + size + 1, color);
            default -> {
                graphics.fill(x - 1, y - size, x + 2, y + size + 1, color);
                graphics.fill(x - size, y - 1, x + size + 1, y + 2, color);
                for (int i = -size + 2; i <= size - 2; i++) {
                    graphics.fill(x + i, y + i, x + i + 1, y + i + 1, color);
                    graphics.fill(x + i, y - i, x + i + 1, y - i + 1, color);
                }
            }
        }
    }

    private static int styleColor(int style) {
        return switch (Math.floorMod(style, 6)) {
            case 0 -> 0xFFE05050;
            case 1 -> 0xFF50D0E0;
            case 2 -> 0xFFE0D050;
            case 3 -> 0xFF60D070;
            case 4 -> 0xFFD060D0;
            default -> 0xFFE09040;
        };
    }

    private static String formatDimension(String dimension) {
        String key = "gui.futuregadgets.dimension." + dimension.replace(':', '.');
        String translated = Component.translatable(key).getString();
        if (!translated.equals(key)) {
            return translated;
        }
        ResourceLocation id = ResourceLocation.tryParse(dimension);
        return id == null ? dimension : id.getPath();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
