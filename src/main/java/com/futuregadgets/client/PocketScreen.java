package com.futuregadgets.client;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.RequestBarrierFilterPacket;
import com.futuregadgets.network.ToggleFavoritePacket;
import com.futuregadgets.network.UseGadgetPacket;
import com.futuregadgets.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public class PocketScreen extends Screen {
    private static final int PANEL_WIDTH = 264;
    private static final int PANEL_HEIGHT = 236;
    private static final int COLUMNS = 6;
    private static final int CELL_WIDTH = 40;
    private static final int CELL_HEIGHT = 34;
    private static final int ROWS = 4;
    private static final int PAGE_SIZE = COLUMNS * ROWS;

    private int left;
    private int top;
    private int page;
    private GadgetType hovered;

    public PocketScreen() {
        super(Component.translatable("gui.futuregadgets.pocket"));
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - PANEL_HEIGHT) / 2;
        int pages = pages();
        if (this.page >= pages) {
            this.page = pages - 1;
        }
    }

    private static int pages() {
        return Math.max(1, (GadgetType.values().length + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + PANEL_HEIGHT, 0xE0202030);
        graphics.fill(this.left, this.top, this.left + PANEL_WIDTH, this.top + 2, 0xFF6C8CFF);
        graphics.drawString(this.font, this.title, this.left + 10, this.top + 10, 0xFFFFFF, false);

        int capacity = Math.max(1, PocketClientData.capacity());
        int energy = PocketClientData.energy();
        int barX = this.left + 10;
        int barY = this.top + 28;
        int barWidth = PANEL_WIDTH - 20;
        graphics.fill(barX, barY, barX + barWidth, barY + 8, 0xFF101018);
        int fillWidth = (int) (barWidth * Math.min(1.0D, energy / (double) capacity));
        graphics.fill(barX, barY, barX + fillWidth, barY + 8, 0xFF43D17A);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.pocket.energy", energy, capacity),
                barX, this.top + 39, 0xFFB0B0C0, false);

        this.hovered = null;
        int gridX = this.left + 12;
        int gridY = this.top + 56;
        GadgetType[] types = GadgetType.values();
        int start = this.page * PAGE_SIZE;
        int end = Math.min(types.length, start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            GadgetType type = types[i];
            int slot = i - start;
            int x = gridX + (slot % COLUMNS) * CELL_WIDTH;
            int y = gridY + (slot / COLUMNS) * CELL_HEIGHT;
            boolean unlocked = PocketClientData.isUnlocked(type);
            boolean favorite = PocketClientData.isFavorite(type);
            boolean active = PocketClientData.isActive(type);
            boolean selected = PocketClientData.isSelected(type);
            boolean isHovered = mouseX >= x && mouseX < x + 38 && mouseY >= y && mouseY < y + 34;
            if (isHovered) {
                this.hovered = type;
            }

            graphics.fill(x, y, x + 38, y + 34, unlocked ? 0xFF34344A : 0xFF202028);
            int border = active
                    ? 0xFF43D17A
                    : (selected ? 0xFFFFD34D : (isHovered ? 0xFFFFFFFF : 0xFF6C6C8C));
            drawBorder(graphics, x, y, 38, 34, border);

            if (unlocked) {
                graphics.renderItem(new ItemStack(ModItems.itemFor(type)), x + 11, y + 9);
            } else {
                graphics.drawString(this.font, "?", x + 16, y + 13, 0xFF808090, false);
            }

            graphics.fill(x + 26, y + 3, x + 33, y + 10, 0xFF101018);
            if (favorite) {
                graphics.fill(x + 27, y + 4, x + 32, y + 9, 0xFFFFD34D);
            }
            if (active) {
                graphics.drawString(this.font, "ON", x + 2, y + 2, 0xFF43D17A, false);
            }
            if (selected) {
                graphics.drawString(this.font, "R", x + 2, y + 24, 0xFFFFD34D, false);
            }
        }

        if (this.hovered != null) {
            String status;
            if (!PocketClientData.isUnlocked(this.hovered)) {
                status = Component.translatable("gui.futuregadgets.locked").getString();
            } else {
                long cooldown = PocketClientData.cooldownRemaining(this.hovered);
                status = cooldown > 0
                        ? Component.translatable("gui.futuregadgets.cooldown", cooldown / 20.0F).getString()
                        : Component.translatable("gui.futuregadgets.ready").getString();
            }
            graphics.renderTooltip(this.font, List.of(
                    Component.translatable(this.hovered.translationKey()),
                    Component.translatable(this.hovered.usageKey()),
                    Component.literal(status)
            ), Optional.empty(), mouseX, mouseY);
        }

        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.pocket.legend"),
                this.left + 10, this.top + 202, 0xFFFFD34D, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.pocket.legend2"),
                this.left + 10, this.top + 214, 0xFF808090, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.pocket.legend3"),
                this.left + 10, this.top + 226, 0xFFFFD34D, false);

        int pages = pages();
        int arrowY = this.top + 10;
        int leftArrowX = this.left + PANEL_WIDTH - 78;
        int rightArrowX = this.left + PANEL_WIDTH - 32;
        int arrowColor = pages > 1 ? 0xFFFFFFFF : 0xFF606070;
        graphics.drawString(this.font, "<", leftArrowX, arrowY, arrowColor, false);
        graphics.drawString(this.font, ">", rightArrowX, arrowY, arrowColor, false);
        graphics.drawString(this.font,
                Component.translatable("gui.futuregadgets.pocket.page", this.page + 1, pages),
                leftArrowX + 14, arrowY, 0xFFB0B0C0, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static void drawBorder(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + 1, color);
        graphics.fill(x, y + height - 1, x + width, y + height, color);
        graphics.fill(x, y, x + 1, y + height, color);
        graphics.fill(x + width - 1, y, x + width, y + height, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int pages = pages();
        if (button == 0 && pages > 1) {
            int arrowY = this.top + 10;
            if (mouseX >= this.left + PANEL_WIDTH - 82 && mouseX <= this.left + PANEL_WIDTH - 68
                    && mouseY >= arrowY - 2 && mouseY <= arrowY + 10) {
                this.page = (this.page - 1 + pages) % pages;
                return true;
            }
            if (mouseX >= this.left + PANEL_WIDTH - 36 && mouseX <= this.left + PANEL_WIDTH - 22
                    && mouseY >= arrowY - 2 && mouseY <= arrowY + 10) {
                this.page = (this.page + 1) % pages;
                return true;
            }
        }
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            GadgetType type = GadgetType.values()[index];
            if (button == 1) {
                ModNetwork.sendToServer(new ToggleFavoritePacket(type.id()));
            } else if (button == 0) {
                if (type.opensFilterGui() && hasShiftDown()) {
                    ModNetwork.sendToServer(new RequestBarrierFilterPacket());
                } else {
                    ModNetwork.sendToServer(new UseGadgetPacket(type.id()));
                }
                this.onClose();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int indexAt(double mouseX, double mouseY) {
        int gridX = this.left + 12;
        int gridY = this.top + 56;
        int start = this.page * PAGE_SIZE;
        int end = Math.min(GadgetType.values().length, start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            int slot = i - start;
            int x = gridX + (slot % COLUMNS) * CELL_WIDTH;
            int y = gridY + (slot / COLUMNS) * CELL_HEIGHT;
            if (mouseX >= x && mouseX < x + 38 && mouseY >= y && mouseY < y + 34) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
