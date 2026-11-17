package com.Polarice3.Goety.common.entities.ai.heretic;

import com.Polarice3.Goety.api.entities.IHeretic;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class HereticPrayingGoal<T extends Mob & IHeretic> extends Goal {
    public T heretic;

    public HereticPrayingGoal(T heretic){
        this.heretic = heretic;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.heretic.getMonolith() != null && this.heretic.getMonolith().isAlive() && this.heretic.getHealth() == this.heretic.getMaxHealth();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        super.stop();
        if (this.heretic.isCasting()){
            this.heretic.setCasting(false);
        }
    }

    @Override
    public void tick() {
        if (this.heretic.getMonolith() != null) {
            if (this.heretic.distanceTo(this.heretic.getMonolith()) <= 8.0D && this.heretic.hasLineOfSight(this.heretic.getMonolith())) {
                this.heretic.setTarget(null);
                if (!this.heretic.isCasting()){
                    this.heretic.setCasting(true);
                }
                MobUtil.instaLook(this.heretic, this.heretic.getMonolith());
                this.drawParticleBeam(this.heretic, this.heretic.getMonolith());
                if (this.heretic.tickCount % 20 == 0){
                    this.heretic.getMonolith().heal(1.0F);
                }
                this.heretic.getMonolith().empowered = 10;
                this.heretic.getNavigation().stop();
                this.heretic.setNoActionTime(0);
            } else {
                if (this.heretic.isCasting()){
                    this.heretic.setCasting(false);
                }
                Vec3 vec3 = this.heretic.getMonolith().position();
                this.heretic.getNavigation().moveTo(vec3.x, vec3.y, vec3.z, 1.0D);
            }
        }
    }

    private void drawParticleBeam(LivingEntity pSource, LivingEntity pTarget) {
        double d0 = pTarget.getX() - pSource.getX();
        double d1 = (pTarget.getY() + (double) pTarget.getBbHeight() * 0.5F) - (pSource.getY() + (double) pSource.getBbHeight() * 0.5D);
        double d2 = pTarget.getZ() - pSource.getZ();
        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        d0 = d0 / d3;
        d1 = d1 / d3;
        d2 = d2 / d3;
        double d4 = pSource.level.random.nextDouble();
        if (!pSource.level.isClientSide) {
            ServerLevel serverWorld = (ServerLevel) pSource.level;
            while (d4 < d3) {
                d4 += 0.5D;
                serverWorld.sendParticles(ModParticleTypes.CHANT.get(), pSource.getX() + d0 * d4, pSource.getY() + d1 * d4 + (double) pSource.getEyeHeight(), pSource.getZ() + d2 * d4, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }
}