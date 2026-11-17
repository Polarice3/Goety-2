package com.Polarice3.Goety.common.magic.construct;

import com.Polarice3.Goety.api.magic.IMold;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.GraveCube;
import com.Polarice3.Goety.init.ModTags;
import com.google.common.collect.ImmutableList;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class GraveCubeMold implements IMold {
    private static final List<BlockPos> SHADE_STONE_LOCATIONS = ImmutableList.of(
            new BlockPos(1, 0, 1),
            new BlockPos(-1, 0, 1),
            new BlockPos(1, 0, -1),
            new BlockPos(-1, 0, -1)
    );
    private static final List<BlockPos> GRAVE_SOIL_LOCATIONS = ImmutableList.of(
            new BlockPos(1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, -1)
    );
    private static final BlockPos BONE = new BlockPos(0, 0, 0);

    private static List<BlockPos> checkShadeStone(Level level, BlockPos blockPos){
        List<BlockPos> invalid = new ArrayList<>();
        for (BlockPos blockPos1 : SHADE_STONE_LOCATIONS){
            BlockPos blockPos2 = blockPos.offset(blockPos1);
            if (!level.getBlockState(blockPos2).is(ModTags.Blocks.SHADE_STONE)){
                invalid.add(blockPos1);
            }
        }
        return invalid;
    }

    private static List<BlockPos> checkGraveSoil(Level level, BlockPos blockPos){
        List<BlockPos> invalid = new ArrayList<>();
        for (BlockPos blockPos1 : GRAVE_SOIL_LOCATIONS){
            BlockPos blockPos2 = blockPos.offset(blockPos1);
            if (!level.getBlockState(blockPos2).is(ModBlocks.GRAVE_SOIL.get())){
                invalid.add(blockPos1);
            }
        }
        return invalid;
    }

    public static boolean checkBlocks(Level level, BlockPos blockPos){
        return checkShadeStone(level, blockPos).isEmpty()
                && checkGraveSoil(level, blockPos).isEmpty();
    }

    @Override
    public boolean isStructureValid(Level level, BlockPos blockPos) {
        return checkBlocks(level, blockPos);
    }

    @Override
    public boolean spawnServant(Player player, ItemStack stack, Level level, BlockPos blockPos) {
        if (!level.isClientSide) {
            if (level.getBlockState(blockPos).is(Blocks.BONE_BLOCK)) {
                if (checkBlocks(level, blockPos)) {
                    int h = 0;
                    for (int i = -1; i <= 1; ++i) {
                        for (int j = -1; j <= 1; ++j) {
                            BlockPos blockPos1 = blockPos.offset(i, 0, j);
                            Vec3 vec3 = Vec3.atBottomCenterOf(blockPos1).add(0, 0.05D, 0);
                            GraveCube graveCube = ModEntityType.GRAVE_CUBE.get().create(level);
                            if (graveCube != null) {
                                graveCube.setTrueOwner(player);
                                graveCube.moveTo(vec3);
                                graveCube.finalizeSpawn((ServerLevelAccessor) level, level.getCurrentDifficultyAt(graveCube.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                                if (level.addFreshEntity(graveCube)) {
                                    level.levelEvent(2001, blockPos1, Block.getId(level.getBlockState(blockPos1)));
                                    level.setBlockAndUpdate(blockPos1, Blocks.AIR.defaultBlockState());
                                    stack.shrink(1);
                                    if (player instanceof ServerPlayer serverPlayer) {
                                        CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, graveCube);
                                    }
                                    ++h;
                                }
                            }
                        }
                    }
                    return h > 0;
                } else {
                    player.displayClientMessage(Component.translatable("info.goety.block.fail"), true);
                }
            }
        }
        return false;
    }
}
