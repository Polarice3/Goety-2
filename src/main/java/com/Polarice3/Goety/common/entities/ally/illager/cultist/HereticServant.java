package com.Polarice3.Goety.common.entities.ally.illager.cultist;

import com.Polarice3.Goety.api.entities.IHeretic;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ai.AvoidTargetGoal;
import com.Polarice3.Goety.common.entities.ai.WitchServantBarterGoal;
import com.Polarice3.Goety.common.entities.ai.heretic.HereticCastingGoal;
import com.Polarice3.Goety.common.entities.ai.heretic.HereticChantGoal;
import com.Polarice3.Goety.common.entities.ai.heretic.HereticPrayingGoal;
import com.Polarice3.Goety.common.entities.ally.Hellhound;
import com.Polarice3.Goety.common.entities.ally.MagmaCubeServant;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.Polarice3.Goety.common.entities.projectiles.HellChant;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.*;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.BiConsumer;

public class HereticServant extends CultistServant implements IHeretic {
    private static final EntityDataAccessor<Boolean> CHANTING = SynchedEntityData.defineId(HereticServant.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(HereticServant.class, EntityDataSerializers.BOOLEAN);
    private final DynamicGameEventListener<GameEventListener> gameEventListener;
    private AbstractObsidianMonolith monolith;
    public List<Vec3> convokePos = new ArrayList<>();
    public int chantCoolDown;
    public int chantTimes;
    public int castCoolDown;
    public float castAmount = 0.125F;
    public float castOld;
    public float cast;

    public HereticServant(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
        this.gameEventListener = new DynamicGameEventListener<>(new GameEventListener() {
            public PositionSource getListenerSource() {
                return new BlockPositionSource(HereticServant.this.blockPosition());
            }

            public int getListenerRadius() {
                return 32;
            }

            public GameEventListener.DeliveryMode getDeliveryMode() {
                return GameEventListener.DeliveryMode.BY_DISTANCE;
            }

            public boolean handleGameEvent(ServerLevel serverLevel, GameEvent p_282184_, GameEvent.Context p_283014_, Vec3 p_282350_) {
                if (!HereticServant.this.isRemoved()) {
                    if (p_282184_ == GameEvent.ENTITY_DIE) {
                        Entity sourceEntity = p_283014_.sourceEntity();
                        if (sourceEntity instanceof Mob mob && !(mob instanceof IOwned) && !(mob instanceof IHeretic)) {
                            HereticServant.this.getConvokePos().add(mob.position());
                            return true;
                        }
                    }

                }
                return false;
            }
        });
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new PrayToMonolithGoal(this));
        this.goalSelector.addGoal(1, new WitchServantBarterGoal(this));
        this.goalSelector.addGoal(2, new ChantAtTargetGoal(this));
        this.goalSelector.addGoal(3, new CastingGoal(this));
        this.goalSelector.addGoal(4, AvoidTargetGoal.newGoal(this, 4.0F, 1.0F, 1.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.HereticHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.HereticArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.HereticDamage.get())
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.HereticHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.HereticArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.HereticDamage.get());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.getEntityData().define(CHANTING, false);
        this.getEntityData().define(CASTING, false);
    }

    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("ChantCoolDown", this.getChantCoolDown());
        pCompound.putInt("ChantTimes", this.getChantTimes());
        pCompound.putInt("CastCoolDown", this.getCastCoolDown());
        if (!this.getConvokePos().isEmpty()) {
            ListTag listTag = new ListTag();
            for (Vec3 vec3 : this.getConvokePos()) {
                CompoundTag tag = new CompoundTag();
                tag.putDouble("PosX", vec3.x);
                tag.putDouble("PosY", vec3.y);
                tag.putDouble("PosZ", vec3.z);
                listTag.add(tag);
            }
            pCompound.put("ConvokePos", listTag);
        }
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("ChantCoolDown")) {
            this.setChantCoolDown(pCompound.getInt("ChantCoolDown"));
        }
        if (pCompound.contains("ChantTimes")) {
            this.setChantTimes(pCompound.getInt("ChantTimes"));
        }
        if (pCompound.contains("CastCoolDown")) {
            this.setCastCoolDown(pCompound.getInt("CastCoolDown"));
        }
        if (pCompound.contains("ConvokePos")) {
            ListTag listTag = pCompound.getList("ConvokePos", 10);
            for (int i = 0; i < listTag.size(); ++i) {
                CompoundTag tag = listTag.getCompound(i);
                Vec3 vec3 = new Vec3(tag.getDouble("PosX"), tag.getDouble("PosY"), tag.getDouble("PosZ"));
                this.getConvokePos().add(vec3);
            }
        }
    }

    protected SoundEvent getAmbientSound() {
        return ModSounds.HERETIC_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource p_34154_) {
        return ModSounds.HERETIC_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return ModSounds.HERETIC_DEATH.get();
    }

    public SoundEvent getCelebrateSound() {
        return ModSounds.HERETIC_CELEBRATE.get();
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        if (this.isNatural()){
            return ModEntityType.HERETIC.get().getDefaultLootTable();
        } else {
            return super.getDefaultLootTable();
        }
    }

    public void setChanting(boolean chanting) {
        this.getEntityData().set(CHANTING, chanting);
    }

    public boolean isChanting() {
        return this.getEntityData().get(CHANTING);
    }

    public int getChantCoolDown() {
        return this.chantCoolDown;
    }

    public void setChantCoolDown(int chantCoolDown) {
        this.chantCoolDown = chantCoolDown;
    }

    public int getChantTimes() {
        return this.chantTimes;
    }

    public void setChantTimes(int chantTimes) {
        this.chantTimes = chantTimes;
    }

    public void setCasting(boolean casting) {
        this.getEntityData().set(CASTING, casting);
    }

    public boolean isCasting() {
        return this.getEntityData().get(CASTING);
    }

    public int getCastCoolDown() {
        return this.castCoolDown;
    }

    public void setCastCoolDown(int castCoolDown) {
        this.castCoolDown = castCoolDown;
    }

    public List<Vec3> getConvokePos() {
        return this.convokePos;
    }

    public void setMonolith(@Nullable AbstractObsidianMonolith monolith) {
        this.monolith = monolith;
    }

    @Nullable
    public AbstractObsidianMonolith getMonolith() {
        return this.monolith;
    }

    @Override
    public void push(Entity p_21294_) {
        if (!this.level.isClientSide) {
            if (!this.isCasting() && this.tickCount >= 20) {
                super.push(p_21294_);
            }
        }
    }

    protected void doPush(Entity p_20971_) {
        if (!this.level.isClientSide) {
            if (!this.isCasting() && this.tickCount >= 20) {
                super.doPush(p_20971_);
            }
        }
    }

    public boolean canCollideWith(Entity p_20303_) {
        if (!this.isCasting() && this.tickCount >= 20){
            return super.canCollideWith(p_20303_);
        } else {
            return false;
        }
    }

    public boolean isBarterable() {
        return !this.isCasting();
    }

    @Override
    public void setCommandPosEntityOrder(LivingEntity living) {
        if (living instanceof AbstractObsidianMonolith monolith1 && MobUtil.areAllies(this, monolith1)) {
            this.setMonolith(monolith1);
        }
        super.setCommandPosEntityOrder(living);
    }

    @Override
    public void setCommandPosEntity(LivingEntity living) {
        if (living instanceof AbstractObsidianMonolith monolith1 && MobUtil.areAllies(this, monolith1)) {
            this.setMonolith(monolith1);
        }
        super.setCommandPosEntity(living);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide){
            if (this.chantCoolDown > 0){
                --this.chantCoolDown;
            }
            if (this.castCoolDown > 0){
                --this.castCoolDown;
            }
            if (this.getMonolith() == null){
                for (AbstractObsidianMonolith monolith1 : this.level.getEntitiesOfClass(AbstractObsidianMonolith.class, this.getBoundingBox().inflate(64.0D, 8.0D, 64.0D))){
                    if (MobUtil.areAllies(this, monolith1)){
                        this.setMonolith(monolith1);
                    }
                }
            }
        } else {
            this.castOld = this.cast;
            if (this.isCasting()){
                this.casting();
            } else {
                this.cast = Mth.clamp(this.cast - 0.1F, 0.0F, 1.0F);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.random.nextFloat() < 7.5E-4F) {
            this.level.broadcastEntityEvent(this, (byte)15);
        }
    }

    public void casting() {
        this.cast = Mth.clamp(this.cast + this.castAmount, 0.0F, 1.0F);
        if (this.cast == 0 || this.cast == 1) {
            this.castAmount *= -1;
        }
    }

    public float getCast(float p_268054_) {
        return Mth.lerp(p_268054_, this.castOld, this.cast);
    }

    protected float getDamageAfterMagicAbsorb(DamageSource damageSource, float damage) {
        damage = super.getDamageAfterMagicAbsorb(damageSource, damage);
        if (damageSource.getEntity() == this) {
            damage = 0.0F;
        }

        if (damageSource.is(DamageTypeTags.WITCH_RESISTANT_TO) || damageSource.is(DamageTypeTags.IS_FIRE)) {
            damage *= 0.15F;
        }

        return damage;
    }

    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> p_218348_) {
        Level level = this.level();
        if (level instanceof ServerLevel serverlevel) {
            p_218348_.accept(this.gameEventListener, serverlevel);
        }

    }

    @Override
    public void handleEntityEvent(byte pId) {
        if (pId == 4){
            this.setChanting(true);
        } else if (pId == 5){
            this.setChanting(false);
        } else if (pId == 6){
            this.setCasting(true);
        } else if (pId == 7){
            this.setCasting(false);
        } else if (pId == 15) {
            for(int i = 0; i < this.random.nextInt(35) + 10; ++i) {
                ColorUtil colorUtil = new ColorUtil(ChatFormatting.DARK_PURPLE);
                this.level.addParticle(ModParticleTypes.RISING_ENCHANT.get(), this.getX() + this.random.nextGaussian() * (double)0.13F, this.getBoundingBox().maxY + 0.5D + this.random.nextGaussian() * (double)0.13F, this.getZ() + this.random.nextGaussian() * (double)0.13F, colorUtil.red(), colorUtil.green(), colorUtil.blue());
            }
        } else {
            super.handleEntityEvent(pId);
        }
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        Item item = itemstack.getItem();
        boolean isOwner = this.getTrueOwner() != null && pPlayer == this.getTrueOwner();
        boolean isAlly = ((this.getTrueOwner() != null && MobUtil.areAllies(this.getTrueOwner(), pPlayer)) || this.getTrueOwner() == null) && CuriosFinder.isWitchFriendly(pPlayer);
        if (this.getMainHandItem().isEmpty() && pHand == InteractionHand.MAIN_HAND && itemstack.is(ModTags.Items.WITCH_CURRENCY)) {
            if (isOwner || isAlly) {
                if (!this.isAggressive()) {
                    this.playSound(this.getCelebrateSound());
                    ItemStack itemstack1;
                    if (pPlayer.isCreative()) {
                        itemstack1 = itemstack;
                    } else {
                        itemstack1 = itemstack.split(1);
                    }
                    this.setItemSlot(EquipmentSlot.MAINHAND, itemstack1);
                    this.setTrader(pPlayer);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        /*if (isOwner) {
            return ServantUtil.equipServantArmor(pPlayer, this, itemstack, super.mobInteract(pPlayer, pHand));
        }*/
        return super.mobInteract(pPlayer, pHand);
    }

    public static class ChantAtTargetGoal extends HereticChantGoal<HereticServant> {
        public ChantAtTargetGoal(HereticServant heretic){
            super(heretic);
        }

        @Override
        public boolean canUse() {
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return super.requiresUpdateEveryTick();
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public void tick() {
            super.tick();
        }
    }

    public static class CastingGoal extends HereticCastingGoal<HereticServant> {

        public CastingGoal(HereticServant heretic){
            super(heretic);
        }

        @Override
        public boolean canUse() {
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return super.requiresUpdateEveryTick();
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        public void findTargetPos(){
            super.findTargetPos();
        }

        @Override
        public void tick() {
            super.tick();
        }
    }

    public static class PrayToMonolithGoal extends HereticPrayingGoal<HereticServant> {
        public PrayToMonolithGoal(HereticServant heretic){
            super(heretic);
        }

        @Override
        public boolean canUse() {
            return super.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return super.requiresUpdateEveryTick();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public void tick() {
            super.tick();
        }

        private void drawParticleBeam(LivingEntity pSource, LivingEntity pTarget) {
        }
    }
}
