package com.Polarice3.Goety.common.entities.ai.excavator;

import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public abstract class ExcavationOrder {
    private static final int STUCK_TICKS = 200;
    public static final int TORCH_LIGHT = 7;
    protected final ResourceKey<Level> dimension;
    protected final BlockPos minPos;
    protected final BlockPos maxPos;
    protected int current;
    @Nullable
    protected FinishReason finishReason;
    protected final Map<Integer, BlockPos> mineMap = new HashMap<>();
    protected final Map<BlockPos, Float> breakMap = new HashMap<>();
    protected final Map<Integer, Integer> stuckMap = new HashMap<>();
    protected final Map<Integer, Double> bestDistanceMap = new HashMap<>();
    protected final Map<Integer, Set<BlockPos>> skipped = new HashMap<>();
    protected boolean layerRetried;

    protected ExcavationOrder(ResourceKey<Level> dimension, BlockPos minPos, BlockPos maxPos, int current) {
        this.dimension = dimension;
        this.minPos = minPos;
        this.maxPos = maxPos;
        this.current = current;
    }

    @Nullable
    public static ExcavationOrder fromPlan(ItemStack planStack, Direction fallback) {
        CompoundTag tag = planStack.getTag();
        if (tag != null) {
            GlobalPos globalPos = ExcavationPlan.getPosition(tag);
            if (globalPos != null) {
                int area = ExcavationPlan.sanitizeArea(ExcavationPlan.getAreaRadius(tag), ExcavationPlan.getMode(tag));
                int depth = ExcavationPlan.getDepth(tag);
                if (depth <= 0) {
                    depth = ExcavationPlan.DEFAULT_DEPTH;
                }
                depth = Math.min(depth, ExcavationPlan.MAX_DEPTH);
                if (ExcavationPlan.getMode(tag) == ExcavationPlan.ExcavationMode.TUNNEL) {
                    Direction direction = ExcavationPlan.getDirection(tag);
                    if (direction == null || !direction.getAxis().isHorizontal()) {
                        direction = fallback;
                    }
                    return ExcavatorTunnelGoal.create(globalPos.dimension(), globalPos.pos(), direction, area, depth);
                }
                return ExcavatorQuarryGoal.create(globalPos.dimension(), globalPos.pos(), area, depth);
            }
        }
        return null;
    }

    @Nullable
    public static ExcavationOrder load(CompoundTag tag) {
        String type = tag.getString("Type");
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(tag.getString("Dimension")));
        BlockPos min = BlockPos.of(tag.getLong("Min"));
        BlockPos max = BlockPos.of(tag.getLong("Max"));
        int current = tag.getInt("Current");
        if (ExcavationPlan.TUNNEL.equals(type)) {
            return new ExcavatorTunnelGoal(dimension, min, max, Direction.from2DDataValue(tag.getInt("Direction")), tag.getInt("Depth"), current);
        } else if (ExcavationPlan.QUARRY.equals(type)) {
            return new ExcavatorQuarryGoal(dimension, min, max, tag.getInt("StartDir"), tag.getInt("Stairs"), current);
        }
        return null;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", this.getType());
        tag.putString("Dimension", this.dimension.location().toString());
        tag.putLong("Min", this.minPos.asLong());
        tag.putLong("Max", this.maxPos.asLong());
        tag.putInt("Current", this.current);
        return tag;
    }

    public abstract String getType();

    public abstract BlockPos getLayerMin();

    public abstract BlockPos getLayerMax();

    protected abstract boolean isInLayer(BlockPos pos);

    protected abstract boolean isCloseEnough(ExcavatorServant servant, BlockPos pos);

    protected abstract Vec3 getApproachPos(BlockPos pos);

    protected Vec3 getApproachPos(Level level, BlockPos pos, ExcavatorServant servant) {
        return this.getApproachPos(pos);
    }

    public abstract BlockPos getGuardPos();

    protected abstract void advance(Level level);

    public Vec3 route(ExcavatorServant servant, Vec3 destination) {
        return destination;
    }

    public boolean isAtSite(ExcavatorServant servant) {
        BlockPos min = this.getLayerMin();
        BlockPos max = this.getLayerMax();
        AABB site = new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1)
                .inflate(3.0D, 1.0D, 3.0D)
                .expandTowards(0.0D, 3.0D, 0.0D);
        return site.contains(servant.position());
    }

    public boolean hasOtherClaims(ExcavatorServant servant) {
        for (Integer id : this.mineMap.keySet()) {
            if (id != servant.getId()) {
                return true;
            }
        }
        return false;
    }

    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    public boolean isFinished() {
        return this.finishReason != null;
    }

    @Nullable
    public FinishReason getFinishReason() {
        return this.finishReason;
    }

    protected void finish(FinishReason reason) {
        this.finishReason = reason;
    }

    @Nullable
    public FinishReason checkStart(Level level, ExcavatorServant servant) {
        return this.checkLayer(level, servant);
    }

    @Nullable
    protected FinishReason checkLayer(Level level, ExcavatorServant servant) {
        BlockPos min = this.getLayerMin();
        BlockPos max = this.getLayerMax();
        if (level.isOutsideBuildHeight(min) || level.isOutsideBuildHeight(max) || !level.getWorldBorder().isWithinBounds(min) || !level.getWorldBorder().isWithinBounds(max)) {
            return FinishReason.BORDER;
        }
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockState(pos).is(Blocks.BEDROCK)) {
                return FinishReason.BEDROCK;
            }
        }
        if (this.isLayerBlocked(level, servant)) {
            return FinishReason.OBSTACLE;
        }
        return null;
    }

    protected boolean isNotObstacle(Level level, BlockPos pos, ExcavatorServant servant) {
        BlockState state = level.getBlockState(pos);
        if (!level.getWorldBorder().isWithinBounds(pos) || state.is(Blocks.BEDROCK)) {
            return true;
        }
        if (state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty()) {
            return true;
        }
        return this.canMine(state, level, pos, servant);
    }

    protected boolean isLayerBlocked(Level level, ExcavatorServant servant) {
        for (BlockPos pos : BlockPos.betweenClosed(this.getLayerMin(), this.getLayerMax())) {
            if (this.isNotObstacle(level, pos, servant)) {
                return false;
            }
        }
        return true;
    }

    public boolean canMine(BlockState state, Level level, BlockPos pos, ExcavatorServant servant) {
        if (!ExcavatorServant.isBlockBreakable(state, level, pos, servant)) {
            return false;
        }
        if (state.is(Blocks.BEDROCK) || !level.getWorldBorder().isWithinBounds(pos)) {
            return false;
        }
        if (state.is(ModTags.Blocks.EXCAVATOR_UNMINEABLE)) {
            return false;
        }
        if (state.is(BlockTags.MINEABLE_WITH_AXE) && !state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return false;
        }
        if (pos.equals(servant.getChestPos()) || pos.equals(servant.getDumpChestPos())) {
            return false;
        }
        return !(state.hasBlockEntity() && level.getBlockEntity(pos) instanceof Container);
    }

    public boolean goalTick(ExcavatorServant servant) {
        Level level = servant.level;
        int id = servant.getId();

        BlockPos pos = this.mineMap.get(id);
        if (pos != null) {
            if (!this.isInLayer(pos)
                    || (servant.tickCount % 5 == 0
                    && !this.canMine(level.getBlockState(pos), level, pos, servant))) {
                this.release(servant);
                pos = null;
            }
        }

        if (pos == null) {
            pos = this.findTarget(servant);
            if (pos == null) {
                servant.setMining(false);
                return false;
            }
            this.mineMap.put(id, pos);
            this.stuckMap.put(id, 0);
            this.bestDistanceMap.put(id, Double.MAX_VALUE);
        }

        BlockState state = level.getBlockState(pos);
        Vec3 center = Vec3.atCenterOf(pos);
        servant.getLookControl().setLookAt(center);

        if (!this.isCloseEnough(servant, pos)) {
            servant.setMining(false);
            Vec3 approach = this.getApproachPos(level, pos, servant);
            double distance = servant.distanceToSqr(approach);
            if (distance < this.bestDistanceMap.getOrDefault(id, Double.MAX_VALUE) - 0.25D) {
                this.bestDistanceMap.put(id, distance);
                this.stuckMap.put(id, 0);
            } else {
                int stuck = this.stuckMap.getOrDefault(id, 0) + 1;
                this.stuckMap.put(id, stuck);
                if (stuck > STUCK_TICKS) {
                    this.skipped.computeIfAbsent(id, key -> new HashSet<>()).add(pos.immutable());
                    this.release(servant);
                    return true;
                }
            }
            if (servant.getNavigation().isDone() || servant.tickCount % 20 == 0) {
                Vec3 next = this.route(servant, approach);
                servant.moveExcavator(next, 1.0D);
            }
            return true;
        }

        servant.getNavigation().stop();
        this.stuckMap.put(id, 0);
        servant.setMining(true);
        if (servant.getMineDelay() > 0) {
            return true;
        }

        if (servant.tickCount % 4 == 0) {
            servant.swing(InteractionHand.MAIN_HAND);
            SoundType soundType = state.getSoundType(level, pos, servant);
            level.playSound(null, pos, soundType.getHitSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 8.0F, soundType.getPitch() * 0.5F);
        }

        float breakProgress = this.breakMap.getOrDefault(pos, 0.0F) + servant.getExcavateSpeed(state, level, pos);
        if (breakProgress >= 1.0F) {
            this.breakMap.remove(pos);
            this.mineMap.remove(id);
            level.destroyBlockProgress(id, pos, -1);
            servant.excavateBlock(pos, state);
            servant.startMineDelay();
            ExcavatorServant.blockLiquids(servant, pos, level);
        } else {
            this.breakMap.put(pos, breakProgress);
            level.destroyBlockProgress(id, pos, (int) (breakProgress * 10.0F));
        }
        return true;
    }

    @Nullable
    protected BlockPos findTarget(ExcavatorServant servant) {
        Level level = servant.level;
        BlockPos closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(this.getLayerMin(), this.getLayerMax())) {
            if (!this.isSkippedBy(pos, servant.getId()) && !this.isClaimedByOther(pos, servant.getId())) {
                if (this.canMine(level.getBlockState(pos), level, pos, servant)) {
                    double distance = servant.distanceToSqr(Vec3.atCenterOf(pos));
                    if (distance < closestDistance) {
                        closestDistance = distance;
                        closest = pos.immutable();
                    }
                }
            }
        }
        return closest;
    }

    protected boolean isSkippedBy(BlockPos pos, int id) {
        Set<BlockPos> set = this.skipped.get(id);
        return set != null && set.contains(pos);
    }

    protected boolean isSkipped(BlockPos pos) {
        for (Set<BlockPos> set : this.skipped.values()) {
            if (set.contains(pos)) {
                return true;
            }
        }
        return false;
    }

    protected boolean isClaimedByOther(BlockPos pos, int id) {
        for (Map.Entry<Integer, BlockPos> entry : this.mineMap.entrySet()) {
            if (entry.getKey() != id && entry.getValue().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    public void tick(ExcavatorServant servant) {
        if (!this.isFinished()) {
            Level level = servant.level;
            if (servant.tickCount % 10 == 0) {
                this.prepareLayer(level, servant);
                this.mineMap.entrySet().removeIf(entry -> {
                    Entity entity = level.getEntity(entry.getKey());
                    boolean invalid = !(entity instanceof ExcavatorServant excavator) || !excavator.isAlive() || excavator.getActiveExcavation() != this;
                    if (invalid) {
                        level.destroyBlockProgress(entry.getKey(), entry.getValue(), -1);
                        servant.resetBreakProgress();
                        this.breakMap.remove(entry.getValue());
                    }
                    return invalid;
                });
                if (this.mineMap.isEmpty()) {
                    for (BlockPos pos : BlockPos.betweenClosed(this.getLayerMin(), this.getLayerMax())) {
                        if (!this.isSkipped(pos) && this.canMine(level.getBlockState(pos), level, pos, servant)) {
                            return;
                        }
                    }
                    if (!this.layerRetried && this.hasSkippedWork(level, servant)) {
                        this.layerRetried = true;
                        this.skipped.clear();
                        this.stuckMap.clear();
                        this.bestDistanceMap.clear();
                        return;
                    }
                    this.layerRetried = false;
                    servant.resetBreakProgress();
                    this.skipped.clear();
                    this.breakMap.clear();
                    this.advance(level);
                    if (!this.isFinished()) {
                        FinishReason reason = this.checkLayer(level, servant);
                        if (reason != null) {
                            this.finish(reason);
                        }
                    }
                }
            }
        }
    }

    protected boolean hasSkippedWork(Level level, ExcavatorServant servant) {
        for (Set<BlockPos> set : this.skipped.values()) {
            for (BlockPos pos : set) {
                if (this.isInLayer(pos) && this.canMine(level.getBlockState(pos), level, pos, servant)) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void prepareLayer(Level level, ExcavatorServant holder) {
    }

    @Nullable
    protected ExcavatorServant findTorchCarrier(Level level, ExcavatorServant servant) {
        if (servant.hasTorch()) {
            return servant;
        }
        for (Integer id : this.mineMap.keySet()) {
            if (level.getEntity(id) instanceof ExcavatorServant excavator && excavator.hasTorch()) {
                return excavator;
            }
        }
        return null;
    }

    public void release(ExcavatorServant servant) {
        int id = servant.getId();
        BlockPos pos = this.mineMap.remove(id);
        if (pos != null) {
            servant.level.destroyBlockProgress(id, pos, -1);
        }
        this.stuckMap.remove(id);
        this.bestDistanceMap.remove(id);
    }

    public void releaseAll(Level level) {
        for (Map.Entry<Integer, BlockPos> entry : this.mineMap.entrySet()) {
            level.destroyBlockProgress(entry.getKey(), entry.getValue(), -1);
        }
        this.mineMap.clear();
        this.breakMap.clear();
        this.stuckMap.clear();
        this.bestDistanceMap.clear();
    }

    public enum FinishReason {
        DONE("info.goety.excavate.done", "info.goety.excavate.denied.done"),
        BEDROCK("info.goety.excavate.bedrock", "info.goety.excavate.denied.bedrock"),
        OBSTACLE("info.goety.excavate.obstacle", "info.goety.excavate.denied.obstacle"),
        BORDER("info.goety.excavate.border", "info.goety.excavate.denied.border");

        private final String finishKey;
        private final String deniedKey;

        FinishReason(String finishKey, String deniedKey) {
            this.finishKey = finishKey;
            this.deniedKey = deniedKey;
        }

        public String getFinishKey() {
            return this.finishKey;
        }

        public String getDeniedKey() {
            return this.deniedKey;
        }
    }
}
