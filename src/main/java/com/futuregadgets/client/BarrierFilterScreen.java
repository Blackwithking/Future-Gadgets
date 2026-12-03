package com.futuregadgets.client;

import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.UpdateBarrierFilterPacket;
import com.futuregadgets.pocket.BarrierFilter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BarrierFilterScreen extends Screen {
    private boolean monsters;
    private boolean animals;
    private boolean players;
    private boolean items;
    private boolean projectiles;
    private boolean breakBlocks;

    public BarrierFilterScreen(BarrierFilter filter) {
        super(Component.translatable("gui.futuregadgets.barrier_filter"));
        this.monsters = filter.monsters();
        this.animals = filter.animals();
        this.players = filter.players();
        this.items = filter.items();
        this.projectiles = filter.projectiles();
        this.breakBlocks = filter.breakBlocks();
    }

    @Override
    protected void init() {
        int x = (this.width - 190) / 2;
        int y = this.height / 2 - 64;
        addToggle(x, y, 0, "gui.futuregadgets.barrier_filter.monsters");
        addToggle(x, y + 22, 1, "gui.futuregadgets.barrier_filter.animals");
        addToggle(x, y + 44, 2, "gui.futuregadgets.barrier_filter.players");
        addToggle(x, y + 66, 3, "gui.futuregadgets.barrier_filter.items");
        addToggle(x, y + 88, 4, "gui.futuregadgets.barrier_filter.projectiles");
        addToggle(x, y + 110, 5, "gui.futuregadgets.barrier_filter.break_blocks");
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.futuregadgets.barrier_filter.done"),
                        button -> this.onClose())
                .bounds(x, y + 132, 190, 20)
                .build());
    }

    private void addToggle(int x, int y, int index, String translationKey) {
        Button button = Button.builder(label(translationKey, index), clicked -> {
            toggle(index);
            clicked.setMessage(label(translationKey, index));
            sendUpdate();
        }).bounds(x, y, 190, 20).build();
        addRenderableWidget(button);
    }

    private Component label(String translationKey, int index) {
        return Component.translatable(translationKey)
                .append(": ")
                .append(Component.translatable(isEnabled(index)
                        ? "gui.futuregadgets.barrier_filter.on"
                        : "gui.futuregadgets.barrier_filter.off"));
    }

    private boolean isEnabled(int index) {
        return switch (index) {
            case 0 -> this.monsters;
            case 1 -> this.animals;
            case 2 -> this.players;
            case 3 -> this.items;
            case 4 -> this.projectiles;
            case 5 -> this.breakBlocks;
            default -> false;
        };
    }

    private void toggle(int index) {
        switch (index) {
            case 0 -> this.monsters = !this.monsters;
            case 1 -> this.animals = !this.animals;
            case 2 -> this.players = !this.players;
            case 3 -> this.items = !this.items;
            case 4 -> this.projectiles = !this.projectiles;
            case 5 -> this.breakBlocks = !this.breakBlocks;
            default -> {
            }
        }
    }

    private void sendUpdate() {
        ModNetwork.sendToServer(new UpdateBarrierFilterPacket(new BarrierFilter(
                this.monsters,
                this.animals,
                this.players,
                this.items,
                this.projectiles,
                this.breakBlocks
        )));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int panelLeft = (this.width - 220) / 2;
        int panelTop = this.height / 2 - 100;
        graphics.fill(panelLeft, panelTop, panelLeft + 220, panelTop + 200, 0xE0202030);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, panelTop + 10, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.futuregadgets.barrier_filter.hint"),
                this.width / 2, panelTop + 24, 0xFFB0B0C0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
