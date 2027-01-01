package com.Polarice3.Goety.api.entities.ally;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.blocks.ISeat;
import com.Polarice3.Goety.api.entities.IChunkLoader;
import com.Polarice3.Goety.api.entities.IGolem;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.common.entities.vehicle.SeatEntity;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public interface IServant extends IOwned, IChunkLoader {
    int GUARDING_RANGE = MobsConfig.ServantGuardingRange.get();
    Codec<List<GlobalPos>> LIST_CODEC = GlobalPos.CODEC.listOf();

    boolean isWandering();

    void setWandering(boolean wandering);

    boolean isStaying();

    void setStaying(boolean staying);

    default boolean canWander(){
        return true;
    }

    default boolean canStay(){
        return true;
    }

    default boolean isGuardingArea(){
        if (this instanceof Entity entity) {
            if (entity.level.dimension() != this.getBoundLevel()){
                return false;
            }
        }
        return this.getBoundPos() != null;
    }

    default boolean canGuardArea(){
        return true;
    }

    default boolean canPatrol(){
        return this.canGuardArea();
    }

    default BlockPos getBoundPos(){
        return null;
    }

    default Vec3 vec3BoundPos(){
        return Vec3.atBottomCenterOf(this.getBoundPos());
    }

    default void setBoundPos(BlockPos blockPos){
        if (this instanceof Entity entity) {
            this.setBoundDim(entity.level.dimension());
        }
    }

    default ResourceKey<Level> getBoundLevel() {
        ResourceLocation resourcelocation = new ResourceLocation(this.getBoundDim());
        return ResourceKey.create(Registries.DIMENSION, resourcelocation);
    }

    default String getBoundDim(){
        return Level.OVERWORLD.location().toString();
    }

    default void setBoundDim(ResourceKey<Level> resourceKey) {
        this.setBoundDim(resourceKey.location().toString());
    }

    default void setBoundDim(String string) {

    }

    default boolean isWithinGuard(BlockPos p_21445_){
        if (this.getBoundPos() == null) {
            return true;
        } else {
            return this.getBoundPos().distSqr(p_21445_) < Mth.square(GUARDING_RANGE);
        }
    }

    default List<GlobalPos> getPatrolRoute() {
        return new ArrayList<>();
    }

    default void setPatrolRoute(List<GlobalPos> list) {

    }

    default int getPatrolIndex() {
        return 0;
    }

    default void setPatrolIndex(int index) {

    }

    default boolean isPatrolling() {
        return !this.getPatrolRoute().isEmpty();
    }

    @Nullable
    default GlobalPos getCurrentWaypoint() {
        List<GlobalPos> route = this.getPatrolRoute();
        if (route.isEmpty()) {
            return null;
        }
        return route.get(Mth.clamp(this.getPatrolIndex(), 0, route.size() - 1));
    }

    default void advancePatrol() {
        List<GlobalPos> route = this.getPatrolRoute();
        if (route.isEmpty()) {
            return;
        }
        this.setPatrolIndex((this.getPatrolIndex() + 1) % route.size());
        this.setBoundPos(route.get(this.getPatrolIndex()).pos());
    }

    default void clearPatrol() {
        this.setPatrolRoute(List.of());
        this.setPatrolIndex(0);
        this.setBoundPos(null);
    }

    default boolean isInPatrolPoint(BlockPos blockPos) {
        AABB aabb = new AABB(blockPos).inflate(1.0D);
        if (this instanceof Entity entity) {
            return entity.getBoundingBox().inflate(1.0D).intersects(aabb);
        }
        return false;
    }

    default boolean moveToPatrolPoint(BlockPos pos, double speed) {
        if (this instanceof PathfinderMob mob) {
            return mob.getNavigation().moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, speed);
        }
        return false;
    }

    @Nullable
    default LivingEntity getPriorityTarget() {
        return null;
    }

    default void setPriorityTarget(@Nullable LivingEntity target) {
        this.overrideSetTarget(target);
        if (target != null) {
            this.setPriorityTime(100);
            this.setPriorityPos(target.blockPosition());
        }
    }

    default boolean isPrioritizing() {
        return this.getPriorityTime() > 0;
    }

    default int getPriorityTime() {
        return 0;
    }

    default void setPriorityTime(int time) {
    }

    default BlockPos getPriorityPos() {
        return null;
    }

    default void setPriorityPos(BlockPos blockPos) {
    }

    default void overrideSetTarget(@Nullable LivingEntity target) {
    }

    default void setWandering() {
        this.setBoundPos(null);
        this.setWandering(true);
        this.setStaying(false);
    }

    default void setStaying() {
        this.setBoundPos(null);
        this.setWandering(false);
        this.setStaying(true);
    }

    default void setGuarding() {
        if (this instanceof LivingEntity living) {
            this.setBoundPos(living.blockPosition());
            this.setWandering(false);
            this.setStaying(false);
        }
    }

    default void setFollowing(){
        this.setBoundPos(null);
        this.setWandering(false);
        this.setStaying(false);
    }

    default void copyStance(IServant servant) {
        if (servant.isFollowing()) {
            this.setFollowing();
        } else if (servant.isWandering()) {
            this.setWandering();
        } else if (servant.isGuardingArea()) {
            this.setBoundPos(servant.getBoundPos());
            this.setBoundDim(servant.getBoundLevel());
        }
    }

    default boolean isFollowing(){
        return !this.isWandering() && !this.isStaying() && !this.isGuardingArea() && this.canFollow();
    }

    default boolean canFollow() {
        return true;
    }

    default void spawnUpgraded(){
        if (this instanceof Mob mob) {
            LivingEntity owner = this.getTrueOwner();
            if (MobsConfig.ServantOwnedServantPlayerBenefit.get()) {
                owner = this.getMasterOwner();
            }
            boolean matched = false;
            boolean upgraded = false;
            if (ServantUtil.isNecroHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasUndeadCape(owner) || this.getTrueOwner() instanceof AbstractNecromancer;
            }
            if (ServantUtil.isWildHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasWildRobe(owner);
            }
            if (ServantUtil.isFrostHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasFrostRobes(owner);
            }
            if (ServantUtil.isAbyssHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasAbyssRobes(owner);
            }
            if (ServantUtil.isNetherHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasNetherRobe(owner);
            }
            if (ServantUtil.isWindHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasWindRobes(owner);
            }
            if (ServantUtil.isVoidHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasVoidRobe(owner);
            }
            if (ServantUtil.isGeoHeal(mob)) {
                matched = true;
                upgraded |= CuriosFinder.hasGeoRobe(owner);
            }
            if (matched) {
                this.setUpgraded(upgraded);
            }
        }
    }

    boolean canUpdateMove();

    default void updateMoveMode(Player player){
        if (this instanceof LivingEntity living) {
            boolean flag = false;
            if (!this.isWandering() && !this.isStaying() && !this.isGuardingArea() && this.canWander()) {
                this.clearPatrol();
                this.setBoundPos(null);
                this.setWandering(true);
                this.setStaying(false);
                player.displayClientMessage(Component.translatable("info.goety.servant.wander", living.getDisplayName()), true);
                flag = true;
            } else if (!this.isStaying() && !this.isGuardingArea() && this.canStay()) {
                this.clearPatrol();
                this.setBoundPos(null);
                this.setWandering(false);
                this.setStaying(true);
                player.displayClientMessage(Component.translatable("info.goety.servant.staying", living.getDisplayName()), true);
                flag = true;
            } else if (!this.isGuardingArea() && this.canGuardArea()) {
                this.clearPatrol();
                this.setBoundPos(living.blockPosition());
                this.setWandering(false);
                this.setStaying(false);
                player.displayClientMessage(Component.translatable("info.goety.servant.guard", living.getDisplayName()), true);
                flag = true;
            } else if (this.canFollow()) {
                this.clearPatrol();
                this.setBoundPos(null);
                this.setWandering(false);
                this.setStaying(false);
                player.displayClientMessage(Component.translatable("info.goety.servant.follow", living.getDisplayName()), true);
                flag = true;
            }
            if (flag){
                living.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.0f, 1.0f);
            }
        }
    }

    default boolean canBeCommanded(){
        return true;
    }

    boolean isCommanded();

    default boolean canCommandToBlock(Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.getBlock() instanceof ISeat) {
            return true;
        }
        if (blockState.isSolidRender(level, blockPos)) {
            return false;
        }
        VoxelShape shape = blockState.getCollisionShape(level, blockPos);
        return shape.isEmpty() || shape.max(Direction.Axis.Y) <= 0.5D;
    }

    default boolean isValidCommandDestination(Mob mob, BlockPos blockPos) {
        if (mob.getNavigation().isStableDestination(blockPos)) {
            return true;
        }
        Level level = mob.level();
        BlockPos below = blockPos.below();
        VoxelShape belowShape = level.getBlockState(below).getCollisionShape(level, below);
        if (!belowShape.isEmpty() && belowShape.max(Direction.Axis.Y) > 0.5D) {
            return true;
        }
        VoxelShape shape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
        return !shape.isEmpty() && shape.max(Direction.Axis.Y) <= 0.5D;
    }

    default double getCommandStandY(Mob mob, BlockPos blockPos) {
        Level level = mob.level();
        BlockState blockState = level.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof ISeat)) {
            VoxelShape shape = blockState.getCollisionShape(level, blockPos);
            if (!shape.isEmpty() && shape.max(Direction.Axis.Y) <= 0.5D) {
                return blockPos.getY() + shape.max(Direction.Axis.Y);
            }
        }
        return blockPos.getY();
    }

    default void setCommandPos(BlockPos blockPos) {
        this.setCommandPos(blockPos, true);
    }

    default BlockPos getCommandPos(){
        return null;
    }

    default void setCommandPos(BlockPos blockPos, boolean removeEntity) {
        if (removeEntity) {
            this.setCommandPosEntity(null);
        }
        this.setCommandPos(blockPos);
        this.setCommandTick(MathHelper.secondsToTicks(10));
    }

    default void setCommandPosEntityOrder(LivingEntity living){
        this.setCommandPosEntity(living);
    }

    void setCommandPosEntity(LivingEntity living);

    @Nullable
    default LivingEntity getCommandPosEntity(){
        return null;
    }

    default int getCommandTick(){
        return 0;
    }

    default void setCommandTick(int time){
    }

    default int getNoHealTime(){
        return 0;
    }

    default void setNoHealTime(int time){
    }

    default int getKillChance(){
        return 0;
    }

    default void setKillChance(int time){
    }

    void tryKill(Player player);

    default boolean isUpgraded() {
        return false;
    }

    default void setUpgraded(boolean upgraded){

    }

    default boolean servantSunBurn() {
        return false;
    }

    default boolean burnSunTick() {
        if (this instanceof LivingEntity living) {
            if (living.level.isDay() && !living.level.isClientSide) {
                float f = living.getLightLevelDependentMagicValue();
                BlockPos blockpos = BlockPos.containing(living.getX(), living.getEyeY(), living.getZ());
                boolean flag = living.isInWaterRainOrBubble() || living.isInPowderSnow || living.wasInPowderSnow;
                return f > 0.5F && living.getRandom().nextFloat() * 30.0F < (f - 0.4F) * 2.0F && !flag && living.level.canSeeSky(blockpos);
            }
        }

        return false;
    }

    default boolean isAbleToRide(LivingEntity livingEntity) {
        if (!(this instanceof PlayerRideable)
                && !(this instanceof IGolem)
                && (livingEntity instanceof PlayerRideable || livingEntity.getType().is(ModTags.EntityTypes.SERVANT_RIDEABLE))
                && livingEntity.getFirstPassenger() == null){
            if (livingEntity instanceof AbstractHorse horse){
                return horse.isTamed();
            } else if (MobUtil.getOwner(livingEntity) != null){
                return MobUtil.getOwner(livingEntity) == this.getTrueOwner();
            }
        }
        if (livingEntity instanceof IServant servant && this instanceof LivingEntity rider){
            return servant.canBeRidden(rider);
        }
        return false;
    }

    @Deprecated
    default boolean canRide(LivingEntity livingEntity){
        return this.isAbleToRide(livingEntity);
    }

    default boolean canBeRidden(LivingEntity livingEntity){
        return false;
    }

    default void servantTick(){
        if (this instanceof Mob owned){
            this.stayingMode();
            if (this.getKillChance() > 0){
                this.setKillChance(this.getKillChance() - 1);
            }
            if (owned.isAlive()) {
                this.chunkLoad();
            }
            this.commandMode();
            if (this.isWandering() || this.isGuardingArea()){
                if (this.isStaying()) {
                    this.setStaying(false);
                }
            }
            if (this.isGuardingArea()){
                if (!this.isPrioritizing()) {
                    if (owned.getTarget() != null){
                        if (owned.getTarget() != this.getPriorityTarget() && owned.getTarget().distanceToSqr(this.vec3BoundPos()) > Mth.square(GUARDING_RANGE * 2)){
                            owned.setTarget(null);
                            if (!this.isCommanded()){
                                owned.getNavigation().moveTo(this.getBoundPos().getX(), this.getBoundPos().getY(), this.getBoundPos().getZ(), 1.0F);
                            }
                        }
                    } else if (!this.isCommanded() && !this.isPatrolling()) {
                        boolean noSeat = true;
                        if (ISeat.canBePickedUp(owned) && !(this.getTrueOwner() instanceof IServant)) {
                            BlockState blockState = owned.level.getBlockState(this.getBoundPos());
                            if (blockState.getBlock() instanceof ISeat seat) {
                                if (!ISeat.isSeatOccupied(owned.level, this.getBoundPos())) {
                                    if (!owned.isPassenger() && owned.getTarget() == null) {
                                        noSeat = false;
                                        AABB aabb = new AABB(this.getBoundPos());
                                        if (owned.getBoundingBox().inflate(0.5F).intersects(aabb)) {
                                            BlockPos blockPos = this.getBoundPos();
                                            if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                                                if (blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                                                    blockPos = this.getBoundPos().below();
                                                }
                                            }
                                            seat.placeSeat(owned.level, blockPos, owned);
                                        } else {
                                            owned.getNavigation().moveTo(this.getBoundPos().getX(), this.getBoundPos().getY(), this.getBoundPos().getZ(), this.getCommandSpeed());
                                        }
                                    }
                                }
                            } else {
                                if (owned.getVehicle() instanceof SeatEntity) {
                                    owned.stopRiding();
                                }
                            }
                        }
                        if (noSeat) {
                            if (owned.distanceToSqr(this.vec3BoundPos()) > Mth.square(GUARDING_RANGE)) {
                                owned.getNavigation().moveTo(this.getBoundPos().getX(), this.getBoundPos().getY(), this.getBoundPos().getZ(), 1.0F);
                            }
                        }
                    }
                } else if (!this.isCommanded() && this.getPriorityPos() != null && owned.getTarget() == null) {
                    owned.getNavigation().moveTo(this.getPriorityPos().getX(), this.getPriorityPos().getY(), this.getPriorityPos().getZ(), 1.0F);
                }
            }
            if (this.isPrioritizing() && (owned.getTarget() == null || owned.getTarget().isDeadOrDying())) {
                this.setPriorityTime(this.getPriorityTime() - 1);
            }
            if (this.getPriorityTarget() != null) {
                if (!this.getPriorityTarget().isAlive()) {
                    this.setPriorityTarget(null);
                }
            }
            if (this.getNoHealTime() <= 0){
                this.healServant();
            } else {
                this.setNoHealTime(this.getNoHealTime() - 1);
            }
            this.burnServant(owned);
            this.ownedByServantTick();
        }
    }

    default void ownedByServantTick() {
        if (this instanceof Mob mob) {
            if (this.getTrueOwner() instanceof IServant owner) {
                if (owner.isGuardingArea()) {
                    if (!this.isGuardingArea()) {
                        if (owner.getBoundPos() != null && owner.getBoundLevel() == mob.level.dimension()) {
                            this.setBoundPos(owner.getBoundPos());
                        }
                    }
                } else {
                    this.setFollowing();
                }
            }
        }
    }

    default boolean shouldChunkLoad(){
        if (this.getTrueOwner() instanceof Player) {
            if (this.isStaying()) {
                return MobsConfig.StayingServantChunkLoad.get();
            }
            if (this.isGuardingArea()) {
                return MobsConfig.GuardingServantChunkLoad.get();
            }
            if (this.isFollowing()) {
                return MobsConfig.FollowingServantChunkLoad.get();
            }
        }
        return false;
    }

    default void healServant(){
        if (this instanceof LivingEntity self) {
            LivingEntity owner = this.getTrueOwner();
            if (MobsConfig.ServantOwnedServantPlayerBenefit.get()) {
                owner = this.getMasterOwner();
            }
            if (owner != null) {
                boolean crown = (ServantUtil.isFrostHeal(self) && CuriosFinder.hasFrostCrown(owner))
                        || (ServantUtil.isWindHeal(self) && CuriosFinder.hasWindCrown(owner))
                        || (ServantUtil.isStormHeal(self) && CuriosFinder.hasStormCrown(owner))
                        || (ServantUtil.isWildHeal(self) && CuriosFinder.hasWildCrown(owner))
                        || (ServantUtil.isGeoHeal(self) && CuriosFinder.hasAmethystNecklace(owner))
                        || (ServantUtil.isNetherHeal(self) && CuriosFinder.hasNetherCrown(owner))
                        || (ServantUtil.isAbyssHeal(self) && CuriosFinder.hasAbyssCrown(owner))
                        || (ServantUtil.isVoidHeal(self) && CuriosFinder.hasVoidCrown(owner))
                        || (ServantUtil.isNecroHeal(self) && CuriosFinder.hasUndeadCrown(owner));
                if (!crown) {
                    if (this.getLifespan() > 0) {
                        this.setHasLifespan(true);
                    }
                } else {
                    this.setHasLifespan(false);
                }
                if (!self.level.isClientSide) {
                    if (!this.hasLifespan() || this.getLifespan() > 20) {
                        ServantUtil.healServant(owner, self);
                    }
                }
            }
        }
    }

    default void burnServant(LivingEntity livingEntity){
        boolean flag = this.servantSunBurn() && this.burnSunTick() && !livingEntity.fireImmune() && MobsConfig.UndeadServantSunlightBurn.get();
        if (flag) {
            ItemStack itemstack = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
            if (!itemstack.isEmpty()) {
                if (itemstack.isDamageableItem() && MobsConfig.UndeadServantSunlightHelmet.get()) {
                    itemstack.setDamageValue(itemstack.getDamageValue() + livingEntity.getRandom().nextInt(2));
                    if (itemstack.getDamageValue() >= itemstack.getMaxDamage()) {
                        livingEntity.broadcastBreakEvent(EquipmentSlot.HEAD);
                        livingEntity.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                    }
                }

                flag = false;
            }

            if (flag) {
                livingEntity.setSecondsOnFire(8);
            }
        }
    }

    default double getFollowSpeed() {
        return 1.0D;
    }

    default double getCommandSpeed(){
        return 1.25D;
    }

    default void commandMode(){
        if (this instanceof Mob owned){
            if (this.isCommanded()){
                if (this.getCommandPosEntity() != null || (this.getCommandPos() != null && this.isValidCommandDestination(owned, this.getCommandPos()))){
                    this.setCommandTick(this.getCommandTick() - 1);
                    if (this.getCommandPosEntity() != null){
                        owned.getLookControl().setLookAt(this.getCommandPosEntity());
                        owned.getNavigation().moveTo(this.getCommandPosEntity(), this.getCommandSpeed());
                    } else {
                        owned.getNavigation().moveTo(this.getCommandPos().getX() + 0.5D, this.getCommandStandY(owned, this.getCommandPos()), this.getCommandPos().getZ() + 0.5D, this.getCommandSpeed());
                    }

                    AABB aabb = new AABB(this.getCommandPos());
                    Entity entity = owned.getControlledVehicle() != null ? owned.getControlledVehicle() : owned;
                    if (owned.getNavigation().isStuck() || this.getCommandTick() <= 0){
                        this.setCommandPosEntity(null);
                        this.setCommandPos(null);
                    } else if (entity.getBoundingBox().inflate(0.5F).intersects(aabb)){
                        if (this.getCommandPosEntity() != null &&
                                owned.getBoundingBox().inflate(1.25D).intersects(this.getCommandPosEntity().getBoundingBox())){
                            if (this.isAbleToRide(this.getCommandPosEntity())) {
                                if (owned.startRiding(this.getCommandPosEntity())) {
                                    if (this.getTrueOwner() instanceof Player player){
                                        player.displayClientMessage(Component.translatable("info.goety.servant.dismount"), true);
                                    }
                                }
                            }
                            this.setCommandPosEntity(null);
                        }
                        if (this.isGuardingArea()){
                            this.setBoundPos(this.getCommandPos());
                        }
                        if (owned.level.getBlockState(this.getCommandPos()).getBlock() instanceof ISeat seat) {
                            BlockState blockState = owned.level.getBlockState(this.getCommandPos());
                            if (!owned.isPassenger() && ISeat.canBePickedUp(owned) && !ISeat.isSeatOccupied(owned.level, this.getCommandPos())) {
                                BlockPos blockPos = this.getCommandPos();
                                if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                                    if (blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                                        blockPos = this.getCommandPos().below();
                                    }
                                }
                                seat.placeSeat(owned.level, blockPos, owned);
                            }
                        }
                        owned.getNavigation().stop();
                        owned.getMoveControl().strafe(0.0F, 0.0F);
                        owned.moveTo(this.getCommandPos().getX() + 0.5D, this.getCommandStandY(owned, this.getCommandPos()), this.getCommandPos().getZ() + 0.5D, owned.getYRot(), owned.getXRot());
                        this.setCommandPos(null);
                    }
                } else {
                    this.setCommandPos(null);
                }
            }
        }
    }

    default boolean altStaying() {
        return false;
    }

    default void stayingMode(){
        if (this instanceof Mob owned) {
            AttributeInstance modifiableattributeinstance = owned.getAttribute(Attributes.MOVEMENT_SPEED);
            if (modifiableattributeinstance != null) {
                boolean isRidden = owned.getControllingPassenger() instanceof IServant servant && servant.isStaying();
                if (this.isStaying() || isRidden || this.altStaying()) {
                    if (owned.getNavigation().getPath() != null) {
                        owned.getNavigation().stop();
                    }
                    if (owned.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
                        modifiableattributeinstance.removeModifier(SPEED_MODIFIER);
                        modifiableattributeinstance.addTransientModifier(SPEED_MODIFIER);
                    }
                    this.stayingPosition();
                    if (!isRidden) {
                        if (this.isWandering()) {
                            this.setWandering(false);
                        }
                    }
                } else {
                    if (modifiableattributeinstance.hasModifier(SPEED_MODIFIER)) {
                        modifiableattributeinstance.removeModifier(SPEED_MODIFIER);
                    }
                }
            }
        }
    }

    default void stayingPosition(){
        if (this instanceof Mob owned) {
            if (owned.getTarget() != null) {
                owned.getLookControl().setLookAt(owned.getTarget(), owned.getMaxHeadYRot(), owned.getMaxHeadXRot());
                double d2 = owned.getTarget().getX() - owned.getX();
                double d1 = owned.getTarget().getZ() - owned.getZ();
                owned.setYRot(-((float) Mth.atan2(d2, d1)) * (180F / (float) Math.PI));
                owned.yBodyRot = owned.getYRot();
            }
        }
    }

    default void dropEquipment(EquipmentSlot equipmentSlot, ItemStack stack) {
    }

    default boolean canWearArmor() {
        return false;
    }

    default boolean canWearArmorSlot(EquipmentSlot slot) {
        return this.canWearArmor();
    }

    default boolean canHaveWeapon() {
        return false;
    }

    default boolean canHaveEquipment() {
        return this.canWearArmor() || this.canHaveWeapon();
    }

    default void readServantData(CompoundTag compound){
        if (compound.contains("Upgraded")) {
            this.setUpgraded(compound.getBoolean("Upgraded"));
        }
        if (compound.contains("wandering")) {
            this.setWandering(compound.getBoolean("wandering"));
        }
        if (compound.contains("staying")) {
            this.setStaying(compound.getBoolean("staying"));
        }
        if (compound.contains("commandPos")){
            this.setCommandPos(NbtUtils.readBlockPos(compound.getCompound("commandPos")));
        }
        if (compound.contains("commandPosEntity")){
            if (EntityFinder.getLivingEntityByUuiD(compound.getUUID("commandPosEntity")) != null) {
                this.setCommandPosEntity(EntityFinder.getLivingEntityByUuiD(compound.getUUID("commandPosEntity")));
            }
        }
        if (compound.contains("boundPos")){
            this.setBoundPos(NbtUtils.readBlockPos(compound.getCompound("boundPos")));
            if (compound.contains("boundDim")){
                this.setBoundDim(compound.getString("boundDim"));
            } else {
                if (this instanceof Entity entity) {
                    this.setBoundDim(entity.level.dimension());
                }
            }
        }
        if (compound.contains("PatrolPath")) {
            this.setPatrolRoute(LIST_CODEC.parse(NbtOps.INSTANCE, compound.get("PatrolPath"))
                    .resultOrPartial(Goety.LOGGER::error)
                    .<List<GlobalPos>>map(ArrayList::new)
                    .orElseGet(ArrayList::new));
        }
        if (compound.contains("PatrolIndex")){
            this.setPatrolIndex(compound.getInt("PatrolIndex"));
        }
        if (compound.contains("noHealTime")){
            this.setNoHealTime(compound.getInt("noHealTime"));
        }
        if (compound.contains("priorityTargetTime")){
            this.setPriorityTime(compound.getInt("priorityTargetTime"));
        }
        if (compound.contains("priorityPos")){
            this.setPriorityPos(NbtUtils.readBlockPos(compound.getCompound("priorityPos")));
        }
    }

    default void saveServantData(CompoundTag compound){
        compound.putBoolean("Upgraded", this.isUpgraded());
        compound.putBoolean("wandering", this.isWandering());
        compound.putBoolean("staying", this.isStaying());
        if (this.getCommandPos() != null){
            compound.put("commandPos", NbtUtils.writeBlockPos(this.getCommandPos()));
        }
        if (this.getCommandPosEntity() != null) {
            compound.putUUID("commandPosEntity", this.getCommandPosEntity().getUUID());
        }
        compound.putInt("commandTick", this.getCommandTick());
        if (this.getBoundPos() != null){
            compound.put("boundPos", NbtUtils.writeBlockPos(this.getBoundPos()));
            compound.putString("boundDim", this.getBoundDim());
        }
        if (!this.getPatrolRoute().isEmpty()) {
            LIST_CODEC.encodeStart(NbtOps.INSTANCE, this.getPatrolRoute())
                    .resultOrPartial(Goety.LOGGER::error)
                    .ifPresent(encoded -> compound.put("PatrolPath", encoded));
            compound.putInt("PatrolIndex", this.getPatrolIndex());
        }
        compound.putInt("noHealTime", this.getNoHealTime());
        compound.putInt("priorityTargetTime", this.getPriorityTime());
        if (this.getPriorityPos() != null){
            compound.put("priorityPos", NbtUtils.writeBlockPos(this.getPriorityPos()));
        }
    }
}
