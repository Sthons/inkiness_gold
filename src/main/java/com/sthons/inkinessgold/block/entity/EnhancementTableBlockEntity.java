package com.sthons.inkinessgold.block.entity;

import com.sthons.inkinessgold.block.ModEnhancement;
import com.sthons.inkinessgold.enhancement.EnhancementMaterial;
import com.sthons.inkinessgold.enhancement.EnhancementOffer;
import com.sthons.inkinessgold.menu.EnhancementTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 强化台方块实体：存放工具与材料，并暂存本次强化成功的三选一属性。
 */
public class EnhancementTableBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int TOOL_SLOT = 0;
    public static final int MATERIAL_SLOT = 1;
    public static final int SIZE = 2;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final List<EnhancementOffer> pendingOffers = new ArrayList<>();
    @Nullable
    private UUID pendingPlayer;

    public EnhancementTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModEnhancement.ENHANCEMENT_TABLE_BE.get(), pos, state);
    }

    /* 三选一暂存 */

    public List<EnhancementOffer> getPendingOffers() {
        return pendingOffers;
    }

    public boolean isPending(UUID player) {
        return !pendingOffers.isEmpty() && player.equals(pendingPlayer);
    }

    public void setPending(UUID player, List<EnhancementOffer> offers) {
        this.pendingPlayer = player;
        this.pendingOffers.clear();
        this.pendingOffers.addAll(offers);
    }

    public void clearPending() {
        this.pendingPlayer = null;
        this.pendingOffers.clear();
    }

    /* 容器 */

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(items, slot, amount);
        if (!stack.isEmpty()) {
            setChanged();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == TOOL_SLOT) {
            return stack.getItem() instanceof IModifiable;
        }
        return EnhancementMaterial.byStack(stack) != null;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        clearPending();
        setChanged();
    }

    /* 菜单 */

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.inkinessgold.enhancement_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new EnhancementTableMenu(id, inventory, this);
    }

    /* 存档 */

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
    }
}
