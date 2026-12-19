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
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.tables.block.ITabbedBlock;
import slimeknights.tconstruct.tables.network.StationTabPacket;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 强化台界面。
 */
public class EnhancementTableScreen extends AbstractContainerScreen<EnhancementTableMenu> {
    private static final ResourceLocation TEXTURE =
            InkinessGoldMod.getResource("textures/gui/enhancement_table.png");

    /** 页签尺寸与间距（相对左上角绘制） */
    private static final int TAB_SIZE = 18;
    private static final int TAB_STEP = 20;
    private static final int TAB_TOP = 2;
    /** 一个工作台最多显示 6 个页签，与匠魂保持一致 */
    private static final int MAX_TABS = 6;

    private Button rollButton;
    private final List<Button> offerButtons = new ArrayList<>();
    private List<EnhancementOffer> shownOffers = List.of();
    private List<StationTab> stationTabs = List.of();
    private int tabRefreshTimer;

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
        rebuildStationTabs();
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
        // 界面打开期间相邻方块可能被放置/破坏，定时重新扫描
        if (++tabRefreshTimer >= 20) {
            tabRefreshTimer = 0;
            List<BlockPos> fresh = collectStationTabs().stream().map(StationTab::pos).toList();
            if (!fresh.equals(stationTabs.stream().map(StationTab::pos).toList())) {
                rebuildStationTabs();
            }
        }
    }

    private void rebuildStationTabs() {
        this.stationTabs = collectStationTabs();
    }

    /**
     * 扫描相邻的匠魂工作台方块（包括强化台自身），与匠魂的页签规则一致：
     * 以当前方块为起点在相邻方块间扩散，只收集 {@link ITabbedBlock}，最多 6 个。
     */
    private List<StationTab> collectStationTabs() {
        Level level = minecraft == null ? null : minecraft.level;
        if (level == null) {
            return List.of();
        }
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        List<StationTab> found = new ArrayList<>();
        queue.add(menu.getPos());
        while (!queue.isEmpty() && found.size() < MAX_TABS) {
            BlockPos pos = queue.poll();
            if (!visited.add(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ITabbedBlock)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                BlockPos offset = pos.relative(direction);
                if (!visited.contains(offset)) {
                    queue.add(offset);
                }
            }
            found.add(new StationTab(pos, state.getBlock().asItem().getDefaultInstance(), state.getBlock().getName()));
        }
        found.sort(Comparator.comparingInt(StationTab::orderKey));
        return found;
    }

    private int tabIndexAt(double mouseX, double mouseY) {
        double relX = mouseX - leftPos;
        double relY = mouseY - topPos - TAB_TOP;
        if (relY < 0 || relY > TAB_SIZE) {
            return -1;
        }
        int count = stationTabs.size();
        for (int i = 0; i < count; i++) {
            int x = imageWidth - 4 - (count - i) * TAB_STEP;
            if (relX >= x && relX < x + TAB_SIZE) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = tabIndexAt(mouseX, mouseY);
        if (button == 0 && index >= 0) {
            BlockPos pos = stationTabs.get(index).pos();
            if (!pos.equals(menu.getPos())) {
                // 交由匠魂的服务端逻辑打开目标工作台
                TinkerNetwork.getInstance().sendToServer(new StationTabPacket(pos));
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int index = tabIndexAt(mouseX, mouseY);
        if (index >= 0) {
            graphics.renderTooltip(font, stationTabs.get(index).name(), mouseX, mouseY);
        }
    }

    /** 绘制页签：底部与面板相接的小方块，选中与悬停有不同描边 */
    private void renderStationTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        int count = stationTabs.size();
        for (int i = 0; i < count; i++) {
            StationTab tab = stationTabs.get(i);
            int x = imageWidth - 4 - (count - i) * TAB_STEP;
            boolean selected = tab.pos().equals(menu.getPos());
            boolean hovered = tabIndexAt(mouseX, mouseY) == i;
            int border = selected ? 0xFFB9A46A : hovered ? 0xFF8A8AA0 : 0xFF45455A;
            graphics.fill(x, TAB_TOP, x + TAB_SIZE, TAB_TOP + TAB_SIZE, 0xFF1B1B24);
            graphics.fill(x, TAB_TOP, x + TAB_SIZE, TAB_TOP + 1, border);
            graphics.fill(x, TAB_TOP + TAB_SIZE - 1, x + TAB_SIZE, TAB_TOP + TAB_SIZE, border);
            graphics.fill(x, TAB_TOP, x + 1, TAB_TOP + TAB_SIZE, border);
            graphics.fill(x + TAB_SIZE - 1, TAB_TOP, x + TAB_SIZE, TAB_TOP + TAB_SIZE, border);
            graphics.renderItem(tab.icon(), x + 1, TAB_TOP + 1);
        }
    }

    /** 工作台页签：位置、方块图标与名称 */
    private record StationTab(BlockPos pos, ItemStack icon, Component name) {
        int orderKey() {
            return pos.getX() + pos.getY() + pos.getZ();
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
        // 显式传入贴图尺寸：默认重载按 256x256 采样，会把 200x276 的背景横向拉伸
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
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

        renderStationTabs(graphics, mouseX, mouseY);
    }
}
