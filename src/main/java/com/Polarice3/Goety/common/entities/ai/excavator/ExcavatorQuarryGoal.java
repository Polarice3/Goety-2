package com.Polarice3.Goety.common.entities.ai.excavator;

import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//Adapted/Stolen from @BrassAmber-Mods:https://github.com/BrassAmber-Mods/MinecraftMinionsRemastered/blob/Forge-1.19.2/src/main/java/io/github/jodlodi/minions/orders/MineDownOrder.java
public class ExcavatorQuarryGoal extends ExcavationOrder {
    public static final List<Direction> DIRECTIONS = List.of(Direction.NORTH, Direction.WEST, Direction.SOUTH, Direction.EAST);
    public static final double REACH = 3.5D;
    private final int startDir;
    private final int stairs;

    public ExcavatorQuarryGoal(ResourceKey<Level> dimension, BlockPos minPos, BlockPos maxPos, int startDir, int stairs, int currentY) {
        super(dimension, minPos, maxPos, currentY);
        this.startDir = startDir;
        this.stairs = stairs;
    }

    public static ExcavatorQuarryGoal create(ResourceKey<Level> dimension, BlockPos pos, int area, int depth) {
        int half = area / 2;
        BlockPos min = new BlockPos(pos.getX() - half, pos.getY() - depth + 1, pos.getZ() - half);
        BlockPos max = new BlockPos(pos.getX() + half, pos.getY(), pos.getZ() + half);
        return new ExcavatorQuarryGoal(dimension, min, max, 0, area >= 3 ? 1 : 0, max.getY());
    }

    @Override
    public CompoundTag save() {
        CompoundTag tag = super.save();
        tag.putInt("StartDir", this.startDir);
        tag.putInt("Stairs", this.stairs);
        return tag;
    }

    @Override
    public String getType() {
        return ExcavationPlan.QUARRY;
    }

    @Override
    public BlockPos getLayerMin() {
        return new BlockPos(this.minPos.getX(), this.current, this.minPos.getZ());
    }

    @Override
    public BlockPos getLayerMax() {
        return new BlockPos(this.maxPos.getX(), this.current, this.maxPos.getZ());
    }

    @Override
    protected boolean isInLayer(BlockPos pos) {
        return pos.getY() == this.current;
    }

    @Override
    protected boolean isCloseEnough(ExcavatorServant servant, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        if (servant.distanceToSqr(center) <= 4.0D) {
            return true;
        }
        Vec3 eye = servant.getEyePosition();
        if (eye.distanceToSqr(center) > REACH * REACH) {
            return false;
        }
        BlockHitResult hit = servant.level.clip(new ClipContext(eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, servant));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(pos);
    }

    @Override
    protected Vec3 getApproachPos(BlockPos pos) {
        return Vec3.atBottomCenterOf(pos.above());
    }

    @Override
    protected Vec3 getApproachPos(Level level, BlockPos pos, ExcavatorServant servant) {
        BlockPos above = pos.above();
        BlockPos standable = null;
        double standDistance = Double.MAX_VALUE;
        List<BlockPos> spots = new java.util.ArrayList<>();
        spots.add(above);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            spots.add(pos.relative(direction));
            spots.add(above.relative(direction));
        }
        spots.add(above.above());
        for (BlockPos spot : spots) {
            if (isOpen(level, spot) && !level.getBlockState(spot.below()).getCollisionShape(level, spot.below()).isEmpty()) {
                double distance = servant.distanceToSqr(Vec3.atBottomCenterOf(spot));
                if (distance < standDistance) {
                    standDistance = distance;
                    standable = spot;
                }
            }
        }
        if (standable != null) {
            return Vec3.atBottomCenterOf(standable);
        }
        if (isOpen(level, above)) {
            return Vec3.atBottomCenterOf(above);
        }
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = above.relative(direction);
            if (isOpen(level, side)) {
                double distance = servant.distanceToSqr(Vec3.atBottomCenterOf(side));
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = side;
                }
            }
        }
        if (best != null) {
            return Vec3.atBottomCenterOf(best);
        }
        if (isOpen(level, above.above())) {
            return Vec3.atBottomCenterOf(above.above());
        }
        return Vec3.atBottomCenterOf(above);
    }

    protected static boolean isOpen(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
    }

    @Override
    public boolean isAtSite(ExcavatorServant servant) {
        AABB site = new AABB(this.minPos.getX(), this.current, this.minPos.getZ(), this.maxPos.getX() + 1, this.current + 1, this.maxPos.getZ() + 1)
                .inflate(1.0D, 1.0D, 1.0D)
                .expandTowards(0.0D, 3.0D, 0.0D);
        return site.contains(servant.position());
    }


    @Override
    public BlockPos getGuardPos() {
        return new BlockPos((this.minPos.getX() + this.maxPos.getX()) / 2, this.current + 1, (this.minPos.getZ() + this.maxPos.getZ()) / 2);
    }

    @Override
    protected void advance(Level level) {
        this.current -= 1;
        if (this.current < this.minPos.getY()) {
            this.finish(FinishReason.DONE);
        } else if (this.current <= level.getMinBuildHeight()) {
            this.finish(FinishReason.BEDROCK);
        }
    }

    @Override
    public Vec3 route(ExcavatorServant servant, Vec3 destination) {
        if (this.stairs <= 0) {
            return destination;
        }
        int top = this.maxPos.getY();
        int feetY = Mth.floor(servant.getY() + 0.25D);
        int destY = Mth.floor(destination.y);
        int x = servant.getBlockX();
        int z = servant.getBlockZ();
        boolean inside = x >= this.minPos.getX() && x <= this.maxPos.getX()
                && z >= this.minPos.getZ() && z <= this.maxPos.getZ()
                && feetY <= top;
        boolean insideXZ = x >= this.minPos.getX() && x <= this.maxPos.getX()
                && z >= this.minPos.getZ() && z <= this.maxPos.getZ();
        boolean near = x >= this.minPos.getX() - 4 && x <= this.maxPos.getX() + 4
                && z >= this.minPos.getZ() - 4 && z <= this.maxPos.getZ() + 4;
        int destX = Mth.floor(destination.x);
        int destZ = Mth.floor(destination.z);
        boolean destInside = destX >= this.minPos.getX() && destX <= this.maxPos.getX()
                && destZ >= this.minPos.getZ() && destZ <= this.maxPos.getZ()
                && destY <= top + 1;
        int layer;
        if (inside && destY > feetY + 1) {
            layer = Math.min(feetY + 2, top);
        } else if (!insideXZ && feetY < top && destInside) {
            layer = top;
        } else if (destY < feetY - 2 && (near || destInside)) {
            layer = near ? Math.min(feetY - 2, top) : top;
            if (layer <= this.current) {
                return destination;
            }
        } else {
            return destination;
        }
        BlockPos step = this.findStairs(layer, servant);
        if (step == null) {
            return destination;
        }
        Vec3 waypoint = Vec3.atBottomCenterOf(step.above());
        return servant.distanceToSqr(waypoint) > 2.25D ? waypoint : destination;
    }

    @Nullable
    protected BlockPos findStairs(int layer, ExcavatorServant servant) {
        BlockPos landing = null;
        for (BlockPos pos : BlockPos.betweenClosed(this.minPos.getX(), layer, this.minPos.getZ(), this.maxPos.getX(), layer, this.maxPos.getZ())) {
            BlockState state = this.stairCheck(pos, servant);
            if (state != null) {
                if (state.getBlock() instanceof StairBlock) {
                    return pos.immutable();
                } else if (landing == null) {
                    landing = pos.immutable();
                }
            }
        }
        return landing;
    }

    @Override
    public boolean canMine(BlockState state, Level level, BlockPos pos, ExcavatorServant servant) {
        if (this.stairs > 0) {
            BlockState stairCheck = this.stairCheck(pos, servant);
            if (stairCheck != null) {
                if (state.is(stairCheck.getBlock())) {
                    return false;
                }
                if (state.canBeReplaced()) {
                    level.setBlock(pos, stairCheck, 3);
                    if (stairCheck.is(servant.getLandingBlock().getBlock())) {
                        if (level.getBlockState(pos.above()).canBeReplaced() && level.getBrightness(LightLayer.BLOCK, pos.above()) < TORCH_LIGHT) {
                            ExcavatorServant carrier = this.findTorchCarrier(level, servant);
                            if (carrier != null) {
                                carrier.placeTorch(level, pos.above());
                            }
                        }
                    }
                    return false;
                }
            }
        }
        return super.canMine(state, level, pos, servant);
    }

    @Nullable
    protected BlockState stairCheck(BlockPos pos, ExcavatorServant servant) {
        int maxX = this.maxPos.getX();
        int minX = this.minPos.getX();
        int sizeMinusOne = maxX - minX;
        if (sizeMinusOne <= 0) {
            return null;
        }
        int maxZ = this.maxPos.getZ();
        int minZ = this.minPos.getZ();
        int x = pos.getX();
        int z = pos.getZ();

        boolean xMax = maxX == x;
        boolean xMin = minX == x;
        boolean zMax = maxZ == z;
        boolean zMin = minZ == z;

        int depth = this.maxPos.getY() - pos.getY();

        int adjustedSize = sizeMinusOne - 1;
        if (adjustedSize <= 0) adjustedSize = 1;

        boolean clockWise = this.stairs == 1;

        int index = (this.startDir + (depth / adjustedSize)) % 4;
        if (!clockWise) index = 3 - index;
        Direction dir = DIRECTIONS.get(index);

        int adjustedDepth = depth % adjustedSize;

        BlockState landing = servant.getLandingBlock();
        BlockState stairs = servant.getStairBlock();

        if (dir.getAxis() == Direction.Axis.X) {
            Direction faceDir = DIRECTIONS.get((DIRECTIONS.indexOf(dir) + 1) % 4);

            if (sizeMinusOne == 1) faceDir = clockWise ? dir : dir.getOpposite();
            int dirX = dir.getNormal().getX();
            if (dirX == 1) {
                if (clockWise ? xMax : xMin) {
                    if (sizeMinusOne > 1 && adjustedDepth == 0 && zMin) {
                        return landing;
                    }
                    if (z - 1 == minZ + adjustedDepth) {
                        return stairs.setValue(StairBlock.FACING, faceDir);
                    }
                }
            } else if (clockWise ? xMin : xMax) {
                if (sizeMinusOne > 1 && adjustedDepth == 0 && zMax) {
                    return landing;
                }
                if (z + 1 == maxZ - adjustedDepth) {
                    return stairs.setValue(StairBlock.FACING, faceDir);
                }
            }
        } else {
            Direction faceDir = DIRECTIONS.get((DIRECTIONS.indexOf(dir) + 3) % 4);
            if (sizeMinusOne == 1) faceDir = clockWise ? dir.getOpposite() : dir;
            int dirZ = dir.getNormal().getZ();
            if (dirZ == 1) {
                if (clockWise ? zMin : zMax) {
                    if (sizeMinusOne > 1 && adjustedDepth == 0 && xMin) {
                        return landing;
                    }
                    if (x - 1 == minX + adjustedDepth) {
                        return stairs.setValue(StairBlock.FACING, faceDir);
                    }
                }
            } else if (clockWise ? zMax : zMin) {
                if (sizeMinusOne > 1 && adjustedDepth == 0 && xMax) {
                    return landing;
                }
                if (x + 1 == maxX - adjustedDepth) {
                    return stairs.setValue(StairBlock.FACING, faceDir);
                }
            }
        }

        return null;
    }
}
