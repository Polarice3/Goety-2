package com.Polarice3.Goety.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class LargeRugBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty PART_6 = IntegerProperty.create("part", 0, 5);
    public static final IntegerProperty PART_12 = IntegerProperty.create("part", 0, 11);
    private static final VoxelShape FULL = Block.box(0, 0, 0, 16, 1, 16);
    private static final VoxelShape HALF_NORTH = Block.box(0, 0, 8, 16, 1, 16);
    private static final VoxelShape HALF_SOUTH = Block.box(0, 0, 0, 16, 1, 8);
    private static final VoxelShape HALF_EAST = Block.box(0, 0, 0, 8, 1, 16);
    private static final VoxelShape HALF_WEST = Block.box(8, 0, 0, 16, 1, 16);

    public LargeRugBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(this.partProperty(), 0));
    }

    public abstract IntegerProperty partProperty();

    public abstract int columns();

    public abstract int rows();

    public boolean halfLastRow() {
        return false;
    }

    public int column(BlockState state) {
        return state.getValue(this.partProperty()) % this.columns();
    }

    public int row(BlockState state) {
        return state.getValue(this.partProperty()) / this.columns();
    }

    public BlockPos partPos(BlockPos origin, Direction facing, int column, int row) {
        return origin.relative(facing.getClockWise(), column).relative(facing, row);
    }

    public BlockPos originPos(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return pos.relative(facing.getCounterClockWise(), this.column(state)).relative(facing.getOpposite(), this.row(state));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.halfLastRow() && this.row(state) == this.rows() - 1) {
            return switch (state.getValue(FACING)) {
                case SOUTH -> HALF_SOUTH;
                case EAST -> HALF_EAST;
                case WEST -> HALF_WEST;
                default -> HALF_NORTH;
            };
        }
        return FULL;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.isEmptyBlock(pos.below());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();
        BlockState state = this.defaultBlockState().setValue(FACING, facing);
        for (int row = 0; row < this.rows(); ++row) {
            for (int column = 0; column < this.columns(); ++column) {
                BlockPos pos = this.partPos(origin, facing, column, row);
                if (!level.getWorldBorder().isWithinBounds(pos)
                        || !level.getBlockState(pos).canBeReplaced(context)
                        || !this.canSurvive(state, level, pos)) {
                    return null;
                }
            }
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            for (int row = 0; row < this.rows(); ++row) {
                for (int column = 0; column < this.columns(); ++column) {
                    if (row == 0 && column == 0) {
                        continue;
                    }
                    level.setBlock(this.partPos(pos, facing, column, row),
                            state.setValue(this.partProperty(), row * this.columns() + column), 3);
                }
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            return this.canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
        }
        if (direction.getAxis().isHorizontal()) {
            Direction facing = state.getValue(FACING);
            int column = this.column(state);
            int row = this.row(state);
            if (direction == facing.getClockWise()) {
                ++column;
            } else if (direction == facing.getCounterClockWise()) {
                --column;
            } else if (direction == facing) {
                ++row;
            } else {
                --row;
            }
            if (column >= 0 && column < this.columns() && row >= 0 && row < this.rows()) {
                boolean intact = neighbor.is(this)
                        && neighbor.getValue(FACING) == facing
                        && neighbor.getValue(this.partProperty()) == row * this.columns() + column;
                if (!intact) {
                    return Blocks.AIR.defaultBlockState();
                }
            }
        }
        return state;
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(this.partProperty()) != 0) {
            BlockPos origin = this.originPos(state, pos);
            BlockState originState = level.getBlockState(origin);
            if (originState.is(this) && originState.getValue(this.partProperty()) == 0) {
                level.setBlock(origin, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, origin, Block.getId(originState));
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, this.partProperty());
    }

    public static class EnderRug extends LargeRugBlock {
        public EnderRug(Properties properties) {
            super(properties);
        }

        @Override
        public IntegerProperty partProperty() {
            return PART_12;
        }

        @Override
        public int columns() {
            return 6;
        }

        @Override
        public int rows() {
            return 2;
        }
    }

    public static class SmallEnderRug extends LargeRugBlock {
        public SmallEnderRug(Properties properties) {
            super(properties);
        }

        @Override
        public IntegerProperty partProperty() {
            return PART_6;
        }

        @Override
        public int columns() {
            return 3;
        }

        @Override
        public int rows() {
            return 2;
        }

        @Override
        public boolean halfLastRow() {
            return true;
        }
    }
}
