package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.golem.StoneMinistrosity;
import com.Polarice3.Goety.config.SpellConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class FieryCrucibleBlockEntity extends TrainingBlockEntity {
    public final List<EntityType<?>> variantQueue = new ArrayList<>();

    public FieryCrucibleBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.FIERY_CRUCIBLE.get(), p_155229_, p_155230_);
    }

    @Override
    public void tick(Level level, BlockPos blockPos, BlockState blockState, TrainingBlockEntity blockEntity) {
        int trainBefore = blockEntity.trainAmount;
        super.tick(level, blockPos, blockState, blockEntity);
        if (level instanceof ServerLevel && blockEntity.trainAmount < trainBefore) {
            this.nextInQueue();
        }
        if (blockEntity.isTraining()){
            if (blockEntity.trainTime != blockEntity.getMaxTrainTime()){
                if (level instanceof ServerLevel serverLevel) {
                    if (serverLevel.getRandom().nextInt(100) == 0) {
                        double d0 = (double)blockPos.getX() + (level.getRandom().nextDouble() * 0.75D);
                        double d1 = (double)blockPos.getY() + 1.0D;
                        double d2 = (double)blockPos.getZ() + (level.getRandom().nextDouble() * 0.75D);
                        serverLevel.sendParticles(ParticleTypes.LAVA, d0, d1, d2, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                        level.playSound(null, blockPos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                }
                if (this.trainTime == 20){
                    level.playSound(null, blockPos, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            } else {
                level.levelEvent(1501, blockPos, 0);
            }
        }
    }

    public EntityType<?> getVariant(ItemStack itemStack) {
        if (itemStack.is(Tags.Items.STORAGE_BLOCKS_REDSTONE)) {
            return ModEntityType.REDSTONE_MINISTROSITY.get();
        } else if (itemStack.is(Tags.Items.STORAGE_BLOCKS_COPPER)) {
            return ModEntityType.COPPER_MINISTROSITY.get();
        } else {
            return ModEntityType.STONE_MINISTROSITY.get();
        }
    }

    @Override
    public void setVariant(ItemStack itemStack, Level level, BlockPos blockPos) {
        if (level instanceof ServerLevel) {
            if (this.isTraining()) {
                return;
            }
            EntityType<?> variant = this.getVariant(itemStack);
            if (this.getTrainMob() != variant) {
                this.setEntityType(variant);
                this.markUpdated();
            }
        }
    }

    @Override
    public boolean placeItem(ItemStack pStack) {
        if (this.level != null && !this.level.isClientSide) {
            this.syncQueue();
        }
        EntityType<?> variant = this.getVariant(pStack);
        if (super.placeItem(pStack)) {
            if (this.level != null && !this.level.isClientSide) {
                this.variantQueue.add(variant);
                this.markUpdated();
            }
            return true;
        }
        return false;
    }

    public void nextInQueue() {
        if (!this.variantQueue.isEmpty()) {
            this.variantQueue.remove(0);
        }
        this.syncQueue();
        if (!this.variantQueue.isEmpty() && this.getTrainMob() != this.variantQueue.get(0)) {
            this.setEntityType(this.variantQueue.get(0));
        }
        this.markUpdated();
    }

    public void syncQueue() {
        while (this.variantQueue.size() > this.trainAmount) {
            this.variantQueue.remove(this.variantQueue.size() - 1);
        }
        while (this.variantQueue.size() < this.trainAmount) {
            this.variantQueue.add(this.getTrainMob());
        }
    }

    @Override
    public void readNetwork(CompoundTag tag) {
        super.readNetwork(tag);
        if (tag.contains("VariantQueue")) {
            this.variantQueue.clear();
            ListTag listTag = tag.getList("VariantQueue", Tag.TAG_STRING);
            for (int i = 0; i < listTag.size(); ++i) {
                ResourceLocation location = ResourceLocation.tryParse(listTag.getString(i));
                EntityType<?> entityType = location != null ? ForgeRegistries.ENTITY_TYPES.getValue(location) : null;
                this.variantQueue.add(entityType != null ? entityType : ModEntityType.STONE_MINISTROSITY.get());
            }
        }
    }

    @Override
    public CompoundTag writeNetwork(CompoundTag tag) {
        CompoundTag tag1 = super.writeNetwork(tag);
        ListTag listTag = new ListTag();
        for (EntityType<?> entityType : this.variantQueue) {
            ResourceLocation location = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
            if (location != null) {
                listTag.add(StringTag.valueOf(location.toString()));
            }
        }
        tag1.put("VariantQueue", listTag);
        return tag1;
    }

    public void startTraining(int amount, ItemStack itemStack){
        super.startTraining(amount, itemStack);
        if (this.level != null) {
            this.level.playSound(null, this.getBlockPos(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void playSpawnSound() {
        if (this.level != null) {
            this.level.playSound(null, this.getBlockPos(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public int maxTrainAmount() {
        return 5;
    }

    @Override
    public boolean summonLimit() {
        int count = 0;
        if (this.level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof StoneMinistrosity servant) {
                    if (this.getTrueOwner() != null && servant.getTrueOwner() == this.getTrueOwner() && servant.isAlive()) {
                        ++count;
                    }
                }
            }
        }
        return count >= SpellConfig.MinistrousLimit.get();
    }

    @Override
    public boolean isFuel(ItemStack itemStack) {
        return itemStack.is(Tags.Items.STONE) || itemStack.is(Tags.Items.STORAGE_BLOCKS_COPPER) || itemStack.is(Tags.Items.STORAGE_BLOCKS_REDSTONE);
    }
}
