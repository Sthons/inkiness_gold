package com.sthons.inkinessgold.menu;

import com.sthons.inkinessgold.block.ModEnhancement;
import com.sthons.inkinessgold.block.entity.EnhancementTableBlockEntity;
import com.sthons.inkinessgold.enhancement.EnhancementHandler;
import com.sthons.inkinessgold.enhancement.EnhancementMaterial;
import com.sthons.inkinessgold.enhancement.EnhancementOffer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 强化台容器：槽 0 放工具、槽 1 放材料，右侧为强化与三选一区域。
 */
public class EnhancementTableMenu extends AbstractContainerMenu {
    private final Container container;
    private final BlockPos pos;
    @Nullable
    private final EnhancementTableBlockEntity table;
    private List<EnhancementOffer> offers = List.of();

    /** 客户端由网络包中的坐标构建 */
    public EnhancementTableMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, resolve(inventory, pos), pos);
    }

    /** 服务端由方块实体构建 */
    public EnhancementTableMenu(int id, Inventory inventory, EnhancementTableBlockEntity table) {
        this(id, inventory, table, table.getBlockPos());
    }

    private EnhancementTableMenu(int id, Inventory inventory, Container container, BlockPos pos) {
        super(ModEnhancement.ENHANCEMENT_TABLE_MENU.get(), id);
        this.container = container;
        this.pos = pos;
        this.table = container instanceof EnhancementTableBlockEntity blockEntity ? blockEntity : null;

        this.addSlot(new Slot(container, EnhancementTableBlockEntity.TOOL_SLOT, 30, 28) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof IModifiable;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(container, EnhancementTableBlockEntity.MATERIAL_SLOT, 30, 60) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnhancementMaterial.byStack(stack) != null;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 22 + col * 18, 186 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 22 + col * 18, 250));
        }
    }

    private static Container resolve(Inventory inventory, BlockPos pos) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof EnhancementTableBlockEntity table) {
            return table;
        }
        return new SimpleContainer(EnhancementTableBlockEntity.SIZE);
    }

    public BlockPos getPos() {
        return pos;
    }

    public ItemStack getToolStack() {
        return container.getItem(EnhancementTableBlockEntity.TOOL_SLOT);
    }

    public ItemStack getMaterialStack() {
        return container.getItem(EnhancementTableBlockEntity.MATERIAL_SLOT);
    }

    public List<EnhancementOffer> getOffers() {
        return offers;
    }

    /** 收到服务端三选一结果 */
    public void setOffers(List<EnhancementOffer> offers) {
        this.offers = List.copyOf(offers);
    }

    /** 是否可以进行一次强化 */
    public boolean canRoll() {
        return !getToolStack().isEmpty() && EnhancementMaterial.byStack(getMaterialStack()) != null && offers.isEmpty();
    }

    /** 点击强化按钮（服务端） */
    public void roll(ServerPlayer player) {
        if (table != null && canRoll()) {
            EnhancementHandler.roll(player, table);
        }
    }

    /** 选择属性（服务端） */
    public void choose(ServerPlayer player, String attributeId) {
        if (table != null) {
            EnhancementHandler.choose(player, table, attributeId);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (table != null) {
            table.clearPending();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 2) {
                if (!this.moveItemStackTo(stack, 2, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }
}
