package com.sthons.inkinessgold.client.screen;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.enhancement.EnhancementHandler;
import com.sthons.inkinessgold.enhancement.EnhancementMaterial;
import com.sthons.inkinessgold.enhancement.EnhancementOffer;
import com.sthons.inkinessgold.menu.EnhancementTableMenu;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 强化台界面。
 */
public class EnhancementTableScreen extends AbstractContainerScreen<EnhancementTableMenu> {
    private static final ResourceLocation TEXTURE =
            InkinessGoldMod.getResource("textures/gui/enhancement_table.png");

    private Button rollButton;
    private final List<Button> offerButtons = new ArrayList<>();
    private List<EnhancementOffer> shownOffers = List.of();

    public EnhancementTableScreen(EnhancementTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 276;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 22;
        this.inventoryLabelY = 176;
    }

    @Override
    protected void init() {
        super.init();
        this.rollButton = Button.builder(Component.translatable("enhancement.inkinessgold.button.enhance"),
                        button -> roll())
                .bounds(leftPos + 118, topPos + 82, 70, 20)
                .build();
        this.addRenderableWidget(this.rollButton);
        rebuildOfferButtons(menu.getOffers());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!menu.getOffers().equals(shownOffers)) {
            rebuildOfferButtons(menu.getOffers());
        }
        if (rollButton != null) {
            rollButton.active = menu.canRoll();
        }
    }

    private void rebuildOfferButtons(List<EnhancementOffer> offers) {
        for (Button button : offerButtons) {
            removeWidget(button);
        }
        offerButtons.clear();
        shownOffers = List.copyOf(offers);
        for (int i = 0; i < shownOffers.size(); i++) {
            EnhancementOffer offer = shownOffers.get(i);
            Button button = Button.builder(offer.display(), clicked -> choose(offer.attributeId()))
                    .bounds(leftPos + 12, topPos + 106 + i * 20, 176, 18)
                    .build();
            addRenderableWidget(button);
            offerButtons.add(button);
        }
        if (rollButton != null) {
            rollButton.visible = shownOffers.isEmpty();
        }
    }

    private void roll() {
        EnhancementNetwork.CHANNEL.sendToServer(new EnhancementNetwork.RollEnhancementPacket(menu.getPos()));
    }

    private void choose(String attributeId) {
        EnhancementNetwork.CHANNEL.sendToServer(
                new EnhancementNetwork.ChooseAttributePacket(menu.getPos(), attributeId));
        // 立即收起选项，服务端随后会下发空列表做最终确认
        menu.setOffers(List.of());
        rebuildOfferButtons(List.of());
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 背景为深色面板，标题与提示统一使用浅色文字
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xE8E8F0, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xA8A8B8, false);

        ItemStack tool = menu.getToolStack();
        EnhancementMaterial material = EnhancementMaterial.byStack(menu.getMaterialStack());
        int level = EnhancementHandler.getLevel(tool);

        int x = 56;
        graphics.drawString(font, EnhancementHandler.getLevelText(level), x, 30, 0xE8E8F0, false);
        if (material != null) {
            float chance = EnhancementHandler.successChance(material, level);
            graphics.drawString(font, Component.translatable("enhancement.inkinessgold.chance",
                    String.format("%.1f", chance * 100.0F)), x, 42, 0xE8E8F0, false);
            graphics.drawString(font, Component.translatable("enhancement.inkinessgold.material",
                    menu.getMaterialStack().getHoverName()), x, 54, 0xE8E8F0, false);
            Component penalty = Component.translatable(material.resetsOnFailure()
                    ? "enhancement.inkinessgold.penalty.reset"
                    : "enhancement.inkinessgold.penalty.normal");
            graphics.drawString(font, penalty, x, 66, 0xE8E8F0, false);
        } else {
            graphics.drawString(font, Component.translatable("enhancement.inkinessgold.no_material"),
                    x, 42, 0x9090A0, false);
        }

        if (!shownOffers.isEmpty()) {
            graphics.drawString(font, Component.translatable("enhancement.inkinessgold.choose")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), 12, 92, 0xE8E8F0, false);
        }
    }
}
