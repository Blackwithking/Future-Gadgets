package com.futuregadgets.client;

import com.futuregadgets.block.entity.AnywhereDoorBlockEntity;
import com.futuregadgets.network.DoorTeleportPacket;
import com.futuregadgets.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class AnywhereDoorScreen extends Screen {
    private static final int PANEL_WIDTH = 248;
    private static final int PANEL_HEIGHT = 148;

    private final BlockPos doorPos;
    private final int energy;
    private final String partnerDimension;
    private final BlockPos partnerPos;
    private final boolean linked;
    private int left;
    private int top;

    public AnywhereDoorScreen(BlockPos doorPos, int energy, String partnerDimension,
                              BlockPos partnerPos, boolean linked) {
        super(Component.translatable("gui.futuregadgets.anywhere_door"));
        this.doorPos = doorPos;
        this.energy = energy;
        this.partnerDimension = partnerDimension;
        this.partnerPos = partnerPos;
        this.linked = linked;
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        Button teleport = Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.teleport"),
                        button -> {
                            ModNetwork.sendToServer(new DoorTeleportPacket(this.doorPos));
                            this.onClose();
                        })
                .bounds(this.left + 12, this.top + 114, 108, 20)
                .build();
        teleport.active = this.linked && this.energy >= AnywhereDoorBlockEntity.TELEPORT_COST;
        addRenderableWidget(teleport);
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.anywhere_door.close"),
                        button -> this.onClose())
                .bounds(this.left + 128, this.top + 114, 108, 20)
                .build());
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
                    barX, this.top + 70, 0xFFB0B0C0, false);
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.cost",
                            AnywhereDoorBlockEntity.TELEPORT_COST),
                    barX, this.top + 84, 0xFFE0C060, false);
        } else {
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.unlinked"),
                    barX, this.top + 56, 0xFFE06060, false);
            graphics.drawString(this.font,
                    Component.translatable("gui.futuregadgets.anywhere_door.unlinked_hint"),
                    barX, this.top + 70, 0xFF808090, false);
        }
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.anywhere_door.charge_hint"),
                barX, this.top + 98, 0xFF808090, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
