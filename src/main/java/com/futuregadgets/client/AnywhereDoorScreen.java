package com.futuregadgets.client;

import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.network.DoorTeleportPacket;
import com.futuregadgets.network.DoorTeleportToPacket;
import com.futuregadgets.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AnywhereDoorScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 228;

    private final BlockPos doorPos;
    private final int energy;
    private final String partnerDimension;
    private final BlockPos partnerPos;
    private final boolean linked;
    private final List<String> dimensions = new ArrayList<>();

    private int left;
    private int top;
    private int dimensionIndex;
    private EditBox xField;
    private EditBox yField;
    private EditBox zField;
    private Button dimensionButton;
    private Button teleportPaired;
    private Button teleportCustom;
    private String error = "";

    public AnywhereDoorScreen(BlockPos doorPos, int energy, String partnerDimension,
                              BlockPos partnerPos, boolean linked, List<String> serverDimensions) {
        super(Component.translatable("gui.futuregadgets.anywhere_door"));
        this.doorPos = doorPos;
        this.energy = energy;
        this.partnerDimension = partnerDimension;
        this.partnerPos = partnerPos;
        this.linked = linked;
        this.dimensions.addAll(serverDimensions);
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;

        var player = Minecraft.getInstance().player;
        String currentDimension = player == null
                ? "minecraft:overworld"
                : player.level().dimension().location().toString();
        if (this.dimensions.isEmpty()) {
            this.dimensions.add(currentDimension);
        }
        if (this.linked && this.dimensions.contains(this.partnerDimension)) {
            this.dimensionIndex = this.dimensions.indexOf(this.partnerDimension);
        } else {
            this.dimensionIndex = Math.max(0, this.dimensions.indexOf(currentDimension));
        }

        BlockPos defaults = this.linked
                ? this.partnerPos
                : (player == null ? BlockPos.ZERO : player.blockPosition());
        int fieldY = this.top + 122;
        this.xField = addCoordinateField(this.left + 14, fieldY, "X", defaults.getX());
        this.yField = addCoordinateField(this.left + 104, fieldY, "Y", defaults.getY());
        this.zField = addCoordinateField(this.left + 194, fieldY, "Z", defaults.getZ());

        this.dimensionButton = addRenderableWidget(Button.builder(
                        dimensionLabel(),
                        button -> {
                            if (!this.dimensions.isEmpty()) {
                                this.dimensionIndex = (this.dimensionIndex + 1) % this.dimensions.size();
                                button.setMessage(dimensionLabel());
                            }
                        })
                .bounds(this.left + 14, this.top + 146, PANEL_WIDTH - 28, 20)
                .build());

        this.teleportPaired = addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.teleport_paired"),
                        button -> {
                            ModNetwork.sendToServer(new DoorTeleportPacket(this.doorPos));
                            this.onClose();
                        })
                .bounds(this.left + 14, this.top + 172, 130, 20)
                .build());
        this.teleportPaired.active = this.linked
                && this.energy >= AnywhereDoorBlockEntity.TELEPORT_COST;

        this.teleportCustom = addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.teleport_coords"),
                        button -> teleportToCoordinates())
                .bounds(this.left + 150, this.top + 172, 136, 20)
                .build());

        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.fill_current"),
                        button -> fillCurrentPosition())
                .bounds(this.left + 14, this.top + 196, 130, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.close"),
                        button -> this.onClose())
                .bounds(this.left + 150, this.top + 196, 136, 20)
                .build());
    }

    private EditBox addCoordinateField(int x, int y, String name, int value) {
        EditBox field = new EditBox(this.font, x, y, 82, 18, Component.literal(name));
        field.setMaxLength(10);
        field.setFilter(text -> text.isEmpty() || text.equals("-") || text.matches("-?\\d{0,9}"));
        field.setValue(Integer.toString(value));
        addRenderableWidget(field);
        return field;
    }

    private void teleportToCoordinates() {
        Integer x = parse(this.xField);
        Integer y = parse(this.yField);
        Integer z = parse(this.zField);
        if (x == null || y == null || z == null) {
            this.error = Component.translatable("gui.futuregadgets.anywhere_door.invalid_coords").getString();
            return;
        }
        if (this.dimensions.isEmpty()) {
            this.error = Component.translatable("gui.futuregadgets.anywhere_door.no_dimensions").getString();
            return;
        }
        ModNetwork.sendToServer(new DoorTeleportToPacket(
                this.doorPos,
                this.dimensions.get(this.dimensionIndex),
                x, y, z
        ));
        this.onClose();
    }

    @Nullable
    private static Integer parse(EditBox field) {
        String value = field.getValue().trim();
        if (value.isEmpty() || value.equals("-")) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void fillCurrentPosition() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        BlockPos pos = player.blockPosition();
        this.xField.setValue(Integer.toString(pos.getX()));
        this.yField.setValue(Integer.toString(pos.getY()));
        this.zField.setValue(Integer.toString(pos.getZ()));
        String dimension = player.level().dimension().location().toString();
        int index = this.dimensions.indexOf(dimension);
        if (index >= 0) {
            this.dimensionIndex = index;
            this.dimensionButton.setMessage(dimensionLabel());
        }
        this.error = "";
    }

    private Component dimensionLabel() {
        String dimension = this.dimensions.isEmpty()
                ? "minecraft:overworld"
                : this.dimensions.get(this.dimensionIndex);
        String name = Component.translatable("gui.futuregadgets.dimension." + dimension.replace(':', '.')).getString();
        if (name.startsWith("gui.futuregadgets.dimension.")) {
            name = formatDimension(dimension);
        }
        String text = Component.translatable("gui.futuregadgets.anywhere_door.dimension", name).getString();
        return Component.literal(truncate(text, 250));
    }

    private String formatDimension(String dimension) {
        ResourceLocation id = ResourceLocation.tryParse(dimension);
        return id == null ? dimension : id.getPath();
    }

    private String truncate(String text, int width) {
        return this.font.plainSubstrByWidth(text, width);
    }

    @Override
    public void tick() {
        super.tick();
        boolean valid = parse(this.xField) != null && parse(this.yField) != null && parse(this.zField) != null;
        this.teleportCustom.active = valid && !this.dimensions.isEmpty()
                && this.energy >= AnywhereDoorBlockEntity.TELEPORT_COST;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + PANEL_HEIGHT, 0xE0202030);
        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + 2, 0xFFE06CA0);
        graphics.drawString(this.font, this.title, this.left + 12, this.top + 10, 0xFFFFFF, false);

        int barX = this.left + 12;
        int barY = this.top + 28;
        int barWidth = PANEL_WIDTH - 24;
        graphics.fill(barX, barY, barX + barWidth, barY + 8, 0xFF101018);
        int fill = (int) (barWidth * Math.min(1.0D,
                this.energy / (double) AnywhereDoorBlockEntity.CAPACITY));
        graphics.fill(barX, barY, barX + fill, barY + 8, 0xFFE06CA0);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.anywhere_door.energy",
                        this.energy, AnywhereDoorBlockEntity.CAPACITY),
                barX, this.top + 40, 0xFFB0B0C0, false);

        if (this.linked) {
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.linked",
                            this.partnerDimension),
                    barX, this.top + 56, 0xFFB0B0C0, false);
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.coords",
                            this.partnerPos.getX(), this.partnerPos.getY(), this.partnerPos.getZ()),
                    barX, this.top + 68, 0xFFB0B0C0, false);
        } else {
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.unlinked"),
                    barX, this.top + 56, 0xFFE06060, false);
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.unlinked_hint"),
                    barX, this.top + 68, 0xFF808090, false);
        }
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.anywhere_door.cost",
                        AnywhereDoorBlockEntity.TELEPORT_COST),
                barX, this.top + 82, 0xFFE0C060, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.anywhere_door.coord_section"),
                barX, this.top + 96, 0xFFB0B0C0, false);
        graphics.drawString(this.font, "X", this.left + 14, this.top + 110, 0xFF808090, false);
        graphics.drawString(this.font, "Y", this.left + 104, this.top + 110, 0xFF808090, false);
        graphics.drawString(this.font, "Z", this.left + 194, this.top + 110, 0xFF808090, false);

        if (!this.error.isEmpty()) {
            graphics.drawString(this.font, this.error, barX, this.top + 218, 0xFFE06060, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
