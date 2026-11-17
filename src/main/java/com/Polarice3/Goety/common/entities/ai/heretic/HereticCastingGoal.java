package com.Polarice3.Goety.common.entities.ai.heretic;

import com.Polarice3.Goety.api.entities.IHeretic;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.Hellhound;
import com.Polarice3.Goety.common.entities.ally.MagmaCubeServant;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.ConcurrentModificationException;
import java.util.EnumSet;
import java.util.Optional;

public class HereticCastingGoal<T extends Mob & IHeretic> extends Goal {
    public T heretic;
    public int movingTime;
    public int castingTime;
    public Vec3 targetPos = null;
    public static int TOTAL_CAST_TIME = 15;

    public HereticCastingGoal(T heretic){
        this.heretic = heretic;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.heretic.getTarget();
        return target != null && target.isAlive() && !this.heretic.getConvokePos().isEmpty() && this.heretic.getCastCoolDown() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && this.movingTime <= 100 && this.castingTime <= TOTAL_CAST_TIME;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        super.start();
        this.movingTime = 0;
        this.castingTime = 0;
        this.findTargetPos();
    }

    @Override
    public void stop() {
        super.stop();
        this.heretic.setCasting(false);
        this.heretic.level.broadcastEntityEvent(this.heretic, (byte) 7);
    }

    public void findTargetPos(){
        double hitDist = 0.0D;
        if (!this.heretic.getConvokePos().isEmpty()) {
            for (Vec3 vec31 : this.heretic.getConvokePos()) {
                if (this.heretic.getNavigation().isStableDestination(BlockPos.containing(vec31))) {
                    Optional<Vec3> interceptPos = this.heretic.getBoundingBox().clip(vec31, vec31.add(1.0D, 1.0D, 1.0D));
                    if (this.heretic.getBoundingBox().inflate(this.heretic.getAttributeValue(Attributes.FOLLOW_RANGE)).contains(vec31)) {
                        if (0.0D <= hitDist) {
                            this.targetPos = vec31;
                            hitDist = 0.0D;
                        }
                    } else if (interceptPos.isPresent()) {
                        double possibleDist = vec31.distanceTo(interceptPos.get());

                        if (possibleDist < hitDist || hitDist == 0.0D) {
                            this.targetPos = vec31;
                            hitDist = possibleDist;
                        }
                    }
                }
            }
            try {
                if (this.targetPos != null) {
                    try {
                        for (LivingEntity livingEntity : this.heretic.level.getEntitiesOfClass(LivingEntity.class, this.heretic.getBoundingBox().inflate(this.heretic.getAttributeValue(Attributes.FOLLOW_RANGE)), livingEntity -> livingEntity instanceof IHeretic)){
                            if (livingEntity instanceof IHeretic heretic1) {
                                if (heretic1 != this.heretic) {
                                    if (!heretic1.getConvokePos().isEmpty()) {
                                        heretic1.getConvokePos().remove(this.targetPos);
                                    }
                                }
                            }
                        }
                    } catch (ConcurrentModificationException ignored) {
                    }
                }
            } catch (NullPointerException ignored) {
            }
        } else {
            this.targetPos = null;
        }
    }

    @Override
    public void tick() {
        if (this.targetPos != null) {
            if (this.heretic.level instanceof ServerLevel serverLevel) {
                ColorUtil colorUtil = new ColorUtil(ChatFormatting.DARK_PURPLE);
                ServerParticleUtil.circularParticles(serverLevel, ModParticleTypes.RISING_ENCHANT.get(), this.targetPos.x, this.targetPos.y, this.targetPos.z, colorUtil.red, colorUtil.green, colorUtil.blue, 1.0F);
            }
            if (this.heretic.distanceToSqr(this.targetPos) > Mth.square(4.0D)){
                ++this.movingTime;
                this.heretic.getNavigation().moveTo(this.targetPos.x, this.targetPos.y, this.targetPos.z, 1.1F);
            } else {
                MobUtil.instaLook(this.heretic, this.targetPos);
                ++this.castingTime;
                if (!this.heretic.isCasting()){
                    this.heretic.setCasting(true);
                    this.heretic.level.broadcastEntityEvent(this.heretic, (byte) 6);
                }
                if (this.castingTime == TOTAL_CAST_TIME){
                    int h = 0;
                    int type = 0;
                    if (this.heretic.getRandom().nextFloat() <= 0.5F) {
                        type = 1;
                    } else if (this.heretic.getRandom().nextFloat() <= 0.25F) {
                        type = 2;
                    } else if (this.heretic.getRandom().nextFloat() <= 0.05F) {
                        type = 3;
                    }
                    int amount = 1;
                    if (type == 0 || type == 3) {
                        amount = this.heretic.getRandom().nextInt(1, 3);
                    } else if (type == 1) {
                        amount = 3;
                    }
                    for (int i = 0; i < amount; ++i) {
                        Summoned summon = new ZPiglinServant(ModEntityType.ZPIGLIN_SERVANT.get(), this.heretic.level);
                        if (type == 1){
                            summon = new Hellhound(ModEntityType.HELLHOUND.get(), this.heretic.level);
                        } else if (type == 2){
                            summon = new MagmaCubeServant(ModEntityType.MAGMA_CUBE_SERVANT.get(), this.heretic.level);
                        } else if (type == 3){
                            summon = new BlazeServant(ModEntityType.BLAZE_SERVANT.get(), this.heretic.level);
                            if (this.heretic.level.getDifficulty() == Difficulty.HARD) {
                                if (this.heretic.getRandom().nextFloat() <= 0.05F) {
                                    summon = new Inferno(ModEntityType.INFERNO.get(), this.heretic.level);
                                }
                            }
                        } else {
                            if (this.heretic.level.getDifficulty() == Difficulty.HARD) {
                                if (this.heretic.getRandom().nextFloat() <= 0.25F) {
                                    summon = new ZPiglinBruteServant(ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(), this.heretic.level);
                                }
                            }
                        }
                        if (i == 0) {
                            summon.moveTo(this.targetPos);
                        } else {
                            Vec3 vec3 = this.targetPos.offsetRandom(this.heretic.getRandom(), 1.0F);
                            vec3 = new Vec3(vec3.x, this.targetPos.y, vec3.z);
                            summon.moveTo(vec3);
                        }
                        summon.setTrueOwner(this.heretic);
                        if (this.heretic.level instanceof ServerLevel serverLevel) {
                            summon.finalizeSpawn(serverLevel, this.heretic.level.getCurrentDifficultyAt(BlockPos.containing(this.targetPos)), MobSpawnType.MOB_SUMMONED, null, null);
                            ServerParticleUtil.addParticlesAroundMiddleSelf(serverLevel, ParticleTypes.FLAME, summon);
                        }
                        if (summon instanceof MagmaCubeServant cube){
                            cube.setSize(2, true);
                        }
                        if (this.heretic.getTarget() != null) {
                            summon.setTarget(this.heretic.getTarget());
                        }
                        summon.setLimitedLife(MathHelper.minutesToTicks(5));
                        if (this.heretic.level.addFreshEntity(summon)){
                            ++h;
                        }
                    }
                    if (h > 0){
                        this.heretic.level.playSound(null, this.targetPos.x, this.targetPos.y, this.targetPos.z, ModSounds.SUMMON_SPELL_FIERY.get(), this.heretic.getSoundSource(), 1.0F, 1.0F);
                        this.heretic.getConvokePos().remove(this.targetPos);
                        this.heretic.setCastCoolDown(100);
                    }
                }
            }
        } else {
            this.findTargetPos();
        }
        super.tick();
    }
}
