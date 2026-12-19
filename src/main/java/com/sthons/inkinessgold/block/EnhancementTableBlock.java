package com.sthons.inkinessgold.block;

import com.sthons.inkinessgold.block.entity.EnhancementTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import slimeknights.tconstruct.tables.block.ITabbedBlock;

import javax.annotation.Nullable;

/**
 * 强化台：以铁砧为原型的多功能方块，右键打开强化界面。
 * <p>同时实现匠魂的 {@link ITabbedBlock}，与工匠站等方块相邻时会出现在彼此的可切换页签中。</p>
 */
public class EnhancementTableBlock extends HorizontalDirectionalBlock implements EntityBlock, ITabbedBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    /** 南北朝向的碰撞箱（与铁砧模型一致） */
    private static final VoxelShape SHAPE_Z = Shapes.or(
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 4.0D, 14.0D),
            Block.box(4.0D, 4.0D, 3.0D, 12.0D, 5.0D, 13.0D),
            Block.box(6.0D, 5.0D, 4.0D, 10.0D, 10.0D, 12.0D),
            Block.box(3.0D, 10.0D, 0.0D, 13.0D, 16.0D, 16.0D));
    /** 东西朝向的碰撞箱 */
    private static final VoxelShape SHAPE_X = Shapes.or(
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 4.0D, 14.0D),
            Block.box(3.0D, 4.0D, 4.0D, 13.0D, 5.0D, 12.0D),
            Block.box(4.0D, 5.0D, 6.0D, 12.0D, 10.0D, 10.0D),
            Block.box(0.0D, 10.0D, 3.0D, 16.0D, 16.0D, 13.0D));

    public EnhancementTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnhancementTableBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        openGui(player, level, pos);
        return InteractionResult.CONSUME;
    }

    /** 匠魂页签切换时由服务端调用，与本方块右键进入同一界面 */
    @Override
    public boolean openGui(Player player, Level world, BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer
                && world.getBlockEntity(pos) instanceof EnhancementTableBlockEntity table) {
            NetworkHooks.openScreen(serverPlayer, table, pos);
            return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EnhancementTableBlockEntity table) {
            Containers.dropContents(level, pos, table);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING).getAxis()) {
            case X -> SHAPE_X;
            default -> SHAPE_Z;
        };
    }
}
