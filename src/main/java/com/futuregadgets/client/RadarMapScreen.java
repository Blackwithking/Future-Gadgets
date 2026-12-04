package com.futuregadgets.client;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RadarDataPacket;
import com.futuregadgets.network.RequestRadarPacket;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RadarMapScreen extends Screen {
    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 236;
    private static final int FRAME_SIZE = 160;
    private static final int MAP_INSET = 8;
    private static final int MAP_SIZE = FRAME_SIZE - MAP_INSET * 2;
    private static final int CELLS = 36;
    private static final int CELL_PX = MAP_SIZE / CELLS;
    private static final int[] SCALES = {128, 256, 512};
    private static final int[] STYLE_ICONS = {2, 3, 4, 5, 8, 9};
    private static final ResourceLocation MAP_BACKGROUND =
            new ResourceLocation("textures/map/map_background.png");
    private static final ResourceLocation MAP_ICONS =
            new ResourceLocation("textures/map/map_icons.png");

    private final List<RadarDataPacket.RadarTarget> targets = new ArrayList<>();
    private final int[] colors = new int[CELLS * CELLS];

    private int left;
    private int top;
    private int mapX;
    private int mapY;
    private int innerX;
    private int innerY;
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
        this.innerX = this.mapX + MAP_INSET;
        this.innerY = this.mapY + MAP_INSET;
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
            graphics.blit(MAP_BACKGROUND, this.mapX, this.mapY, 0, 0,
                    FRAME_SIZE, FRAME_SIZE, 64, 64);
            this.renderTerrain(graphics, player);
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
                int x = this.innerX + cx * CELL_PX;
                int y = this.innerY + cz * CELL_PX;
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
        var pos = new net.minecraft.core.BlockPos(x, height - 1, z);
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

    private void renderTargets(GuiGraphics graphics, LocalPlayer player, int mouseX, int mouseY) {
        this.hovered = null;
        int scale = SCALES[this.scaleIndex];
        double pixelsPerBlock = MAP_SIZE / (double) scale;
        int centerX = this.innerX + MAP_SIZE / 2;
        int centerY = this.innerY + MAP_SIZE / 2;

        for (RadarDataPacket.RadarTarget target : this.targets) {
            if (!target.sameDimension()) {
                continue;
            }
            double dx = target.x() + 0.5D - player.getX();
            double dz = target.z() + 0.5D - player.getZ();
            int x = (int) Math.round(centerX + dx * pixelsPerBlock);
            int y = (int) Math.round(centerY + dz * pixelsPerBlock);
            x = Math.max(this.innerX + 4, Math.min(this.innerX + MAP_SIZE - 4, x));
            y = Math.max(this.innerY + 4, Math.min(this.innerY + MAP_SIZE - 4, y));
            drawMapIcon(graphics, x, y, iconForStyle(target.style()));
            if (Math.abs(mouseX - x) <= 7 && Math.abs(mouseY - y) <= 7) {
                this.hovered = target;
            }
        }
    }

    private void renderPlayer(GuiGraphics graphics, LocalPlayer player) {
        int centerX = this.innerX + MAP_SIZE / 2;
        int centerY = this.innerY + MAP_SIZE / 2;
        graphics.pose().pushPose();
        graphics.pose().translate(centerX, centerY, 0.0D);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees(player.getYRot() + 180.0F));
        graphics.blit(MAP_ICONS, -4, -4, 0, 0, 8, 8, 128, 128);
        graphics.pose().popPose();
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
            drawMapIcon(graphics, x + 4, y + 4, iconForStyle(target.style()));
            String name = this.font.plainSubstrByWidth(target.name(), 76);
            graphics.drawString(this.font, name, x + 12, y, 0xFFFFFF, false);
            y += 11;
            String dimension = this.font.plainSubstrByWidth(formatDimension(target.dimension()), 76);
            graphics.drawString(this.font, dimension, x + 12, y, 0xFF707080, false);
            y += 13;
        }
    }

    private static void drawMapIcon(GuiGraphics graphics, int x, int y, int icon) {
        int u = (icon % 16) * 8;
        int v = (icon / 16) * 8;
        graphics.blit(MAP_ICONS, x - 4, y - 4, u, v, 8, 8, 128, 128);
    }

    private static int iconForStyle(int style) {
        return STYLE_ICONS[Math.floorMod(style, STYLE_ICONS.length)];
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
