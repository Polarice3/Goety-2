package com.Polarice3.Goety.common.entities.ai.heretic;

import com.Polarice3.Goety.api.entities.IHeretic;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.projectiles.HellChant;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class HereticChantGoal<T extends Mob & IHeretic> extends Goal {
    public T heretic;
    public int chantTime;

    public HereticChantGoal(T heretic){
        this.heretic = heretic;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.heretic.getChantCoolDown() > 0){
            return false;
        }
        LivingEntity target = this.heretic.getTarget();
        return target != null && target.isAlive() && this.heretic.distanceTo(target) <= this.heretic.getAttributeValue(Attributes.FOLLOW_RANGE) && this.heretic.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.chantTime < 60;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        super.start();
        this.chantTime = 0;
        this.heretic.getNavigation().stop();
        this.heretic.setChanting(true);
        this.heretic.level.broadcastEntityEvent(this.heretic, (byte) 4);
        this.heretic.setChantTimes(0);
        this.heretic.playSound(ModSounds.HERETIC_CHANT.get(), 2.0F, 0.5F);
    }

    @Override
    public void stop() {
        super.stop();
        this.heretic.setChanting(false);
        this.heretic.level.broadcastEntityEvent(this.heretic, (byte) 5);
        this.heretic.setChantCoolDown(100);
        this.heretic.setChantTimes(0);
    }

    @Override
    public void tick() {
        ++this.chantTime;
        this.heretic.getNavigation().stop();
        this.heretic.getMoveControl().strafe(0.0F, 0.0F);
        if (this.heretic.getTarget() != null) {
            LivingEntity target = this.heretic.getTarget();
            MobUtil.instaLook(this.heretic, target.position().add(0, target.getBbHeight() / 2, 0));
        }
        if (this.chantTime % 10 == 0) {
            HellChant hellChant = ModEntityType.HELL_CHANT.get().create(this.heretic.level);
            if (hellChant != null) {
                int extra = this.heretic.getRandom().nextInt(1, 10);
                hellChant.setExtraDamage(extra);
                if (this.heretic.level.getDifficulty() == Difficulty.HARD){
                    hellChant.setBurning(1);
                }
                hellChant.chant(this.heretic);
                this.heretic.level.addFreshEntity(hellChant);
            }
        }
        super.tick();
    }
}
