package com.Polarice3.Goety.common.entities.ai.excavator;

import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

//Adapted/Stolen from @BrassAmber-Mods:https://github.com/BrassAmber-Mods/MinecraftMinionsRemastered/blob/Forge-1.19.2/src/main/java/io/github/jodlodi/minions/orders/MineAheadOrder.java
public class ExcavatorTunnelGoal extends ExcavationOrder {
    public static final double REACH = 32.0D;
    private final Direction direction;
    private final int depth;

    public ExcavatorTunnelGoal(ResourceKey<Level> dimension, BlockPos minPos, BlockPos maxPos, Direction direction, int depth, int current) {
        super(dimension, minPos, maxPos, current);
        this.direction = direction;
        this.depth = depth;
    }

    public static ExcavatorTunnelGoal create(ResourceKey<Level> dimension, BlockPos pos, Direction direction, int area, int depth) {
        int half = area / 2;
        int height = Math.max(2, area);
        Direction side = direction.getClockWise();
        BlockPos one = pos.relative(side, -half);
        BlockPos two = pos.relative(side, half).above(height - 1);
        BlockPos min = new BlockPos(Math.min(one.getX(), two.getX()), Math.min(one.getY(), two.getY()), Math.min(one.getZ(), two.getZ()));
        BlockPos max = new BlockPos(Math.max(one.getX(), two.getX()), Math.max(one.getY(), two.getY()), Math.max(one.getZ(), two.getZ()));
        return new ExcavatorTunnelGoal(dimension, min, max, direction, depth, 0);
    }

    @Override
    public CompoundTag save() {
        CompoundTag tag = super.save();
        tag.putInt("Direction", this.direction.get2DDataValue());
        tag.putInt("Depth", this.depth);
        return tag;
    }

    @Override
    public String getType() {
        return ExcavationPlan.TUNNEL;
    }

    @Override
    public BlockPos getLayerMin() {
        return this.minPos.relative(this.direction, this.current);
    }

    @Override
    public BlockPos getLayerMax() {
        return this.maxPos.relative(this.direction, this.current);
    }

    @Override
    protected boolean isInLayer(BlockPos pos) {
        Direction.Axis axis = this.direction.getAxis();
        return pos.get(axis) == this.getLayerMin().get(axis);
    }

    @Override
    protected boolean isCloseEnough(ExcavatorServant servant, BlockPos pos) {
        Vec3 destiny = this.getApproachPos(pos);
        return airDistanceSqr(destiny, servant.position()) <= REACH - 2.0D
                && servant.getY() >= this.minPos.getY() - 1
                && servant.getY() <= this.maxPos.getY()
                && servant.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) <= REACH * REACH;
    }

    @Override
    protected Vec3 getApproachPos(BlockPos pos) {
        BlockPos floor = new BlockPos(pos.getX(), this.minPos.getY(), pos.getZ());
        return Vec3.atBottomCenterOf(floor.relative(this.direction, -1));
    }

    @Override
    protected boolean isLayerBlocked(Level level, ExcavatorServant servant) {
        BlockPos min = this.getLayerMin();
        BlockPos max = this.getLayerMax();
        int floor = this.minPos.getY();
        for (BlockPos pos : BlockPos.betweenClosed(min.getX(), floor, min.getZ(), max.getX(), floor, max.getZ())) {
            if (this.isNotObstacle(level, pos, servant) && this.isNotObstacle(level, pos.above(), servant)) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void prepareLayer(Level level, ExcavatorServant servant) {
        BlockPos min = this.getLayerMin();
        BlockPos max = this.getLayerMax();
        int floor = this.minPos.getY();
        for (BlockPos pos : BlockPos.betweenClosed(min.getX(), floor - 1, min.getZ(), max.getX(), floor - 1, max.getZ())) {
            if (this.needsBridge(level, pos)) {
                ExcavatorServant.stoneUp(servant, pos.immutable(), level);
            }
        }
        if (this.current > 0) {
            BlockPos torchPos = new BlockPos(min.getX(), floor, min.getZ()).relative(this.direction, -1);
            if (level.isEmptyBlock(torchPos) && level.getBrightness(LightLayer.BLOCK, torchPos) < TORCH_LIGHT) {
                ExcavatorServant carrier = this.findTorchCarrier(level, servant);
                if (carrier != null) {
                    carrier.placeTorch(level, torchPos);
                }
            }
        }
    }

    protected boolean needsBridge(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty();
    }

    @Override
    public BlockPos getGuardPos() {
        BlockPos center = new BlockPos((this.minPos.getX() + this.maxPos.getX()) / 2, this.minPos.getY(), (this.minPos.getZ() + this.maxPos.getZ()) / 2);
        return center.relative(this.direction, this.current - 1);
    }

    @Override
    protected void advance(Level level) {
        this.current += 1;
        if (this.current >= this.depth) {
            this.finish(FinishReason.DONE);
        }
    }

    public static double airDistanceSqr(Position pos1, Position pos2) {
        double x = pos1.x() - pos2.x();
        double z = pos1.z() - pos2.z();
        return x * x + z * z;
    }
}
