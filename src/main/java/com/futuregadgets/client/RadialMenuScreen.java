package com.futuregadgets.client;

import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.network.ModNetwork;
import com.futuregadgets.network.UseGadgetPacket;
import com.futuregadgets.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class RadialMenuScreen extends Screen {
    private static final double SINGLE_RADIUS = 76.0D;
    private static final double OUTER_RADIUS = 94.0D;
    private static final double INNER_RADIUS = 56.0D;
    private final List<GadgetType> favorites = new ArrayList<>();
    private GadgetType hovered;

    public RadialMenuScreen() {
        super(Component.translatable("gui.futuregadgets.radial"));
    }

    @Override
    protected void init() {
        this.favorites.clear();
        for (GadgetType type : GadgetType.values()) {
            if (PocketClientData.isFavorite(type) && PocketClientData.isUnlocked(type)) {
                this.favorites.add(type);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        this.hovered = null;

        if (this.favorites.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.futuregadgets.radial.empty"),
                    centerX, centerY - 4, 0xFFFFFFFF);
        } else {
            boolean twoRings = this.favorites.size() > 8;
            for (int i = 0; i < this.favorites.size(); i++) {
                GadgetType type = this.favorites.get(i);
                double angle;
                double radius;
                if (twoRings) {
                    int ring = i % 2;
                    int ringIndex = i / 2;
                    int ringCount = (this.favorites.size() - ring + 1) / 2;
                    radius = ring == 0 ? OUTER_RADIUS : INNER_RADIUS;
                    angle = -Math.PI / 2.0D + (Math.PI * 2.0D * ringIndex / ringCount);
                } else {
                    radius = SINGLE_RADIUS;
                    angle = -Math.PI / 2.0D + (Math.PI * 2.0D * i / this.favorites.size());
                }
                int x = (int) (centerX + Math.cos(angle) * radius);
                int y = (int) (centerY + Math.sin(angle) * radius);
                boolean isHovered = Math.abs(mouseX - x) < 20 && Math.abs(mouseY - y) < 20;
                if (isHovered) {
                    this.hovered = type;
                }

                int border = isHovered
                        ? 0xFFFFFFFF
                        : (PocketClientData.isActive(type)
                        ? 0xFF43D17A
                        : (PocketClientData.isSelected(type) ? 0xFFFFD34D : 0xFF8A8AA8));
                graphics.fill(x - 20, y - 20, x + 20, y + 20, 0xCC202030);
                drawBorder(graphics, x - 20, y - 20, 40, 40, border);
                graphics.renderItem(new ItemStack(ModItems.itemFor(type)), x - 8, y - 8);

                if (PocketClientData.isActive(type)) {
                    graphics.drawString(this.font, "ON", x - 18, y - 18, 0xFF43D17A, false);
                }
            }

            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.futuregadgets.radial.energy", PocketClientData.energy()),
                    centerX, centerY - 4, 0xFFB0B0C0);

            GadgetType selected = PocketClientData.selectedType();
            if (selected != null) {
                graphics.drawCenteredString(this.font,
                        Component.translatable("gui.futuregadgets.radial.selected",
                                Component.translatable(selected.translationKey())),
                        centerX, centerY + 30, 0xFFFFD34D);
            }
        }

        if (this.hovered != null) {
            graphics.drawCenteredString(this.font,
                    Component.translatable(this.hovered.translationKey()),
                    centerX, centerY + 16, 0xFFFFFFFF);
        }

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
        if (button == 0 && this.hovered != null) {
            ModNetwork.sendToServer(new UseGadgetPacket(this.hovered.id()));
            this.onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
