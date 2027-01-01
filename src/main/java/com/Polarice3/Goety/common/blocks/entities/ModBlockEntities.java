package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Goety.MOD_ID);

    public static final RegistryObject<BlockEntityType<ArcaBlockEntity>> ARCA = BLOCK_ENTITY.register("arca",
            () -> BlockEntityType.Builder.of(ArcaBlockEntity::new, ModBlocks.ARCA_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<CursedInfuserBlockEntity>> CURSED_INFUSER = BLOCK_ENTITY.register("cursed_infuser",
            () -> BlockEntityType.Builder.of(CursedInfuserBlockEntity::new, ModBlocks.CURSED_INFUSER.get()).build(null));

    public static final RegistryObject<BlockEntityType<GrimInfuserBlockEntity>> GRIM_INFUSER = BLOCK_ENTITY.register("grim_infuser",
            () -> BlockEntityType.Builder.of(GrimInfuserBlockEntity::new, ModBlocks.GRIM_INFUSER.get()).build(null));

    public static final RegistryObject<BlockEntityType<CursedCageBlockEntity>> CURSED_CAGE = BLOCK_ENTITY.register("cursed_cage",
            () -> BlockEntityType.Builder.of(CursedCageBlockEntity::new, ModBlocks.CURSED_CAGE_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<DarkAltarBlockEntity>> DARK_ALTAR = BLOCK_ENTITY.register("dark_altar",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof DarkAltarBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(DarkAltarBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<PedestalBlockEntity>> PEDESTAL = BLOCK_ENTITY.register("pedestal",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof PedestalBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(PedestalBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<PlinthBlockEntity>> PLINTH = BLOCK_ENTITY.register("plinth",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof PlinthBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(PlinthBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<SoulAbsorberBlockEntity>> SOUL_ABSORBER = BLOCK_ENTITY.register("soul_absorber",
            () -> BlockEntityType.Builder.of(SoulAbsorberBlockEntity::new, ModBlocks.SOUL_ABSORBER.get()).build(null));

    public static final RegistryObject<BlockEntityType<SoulMenderBlockEntity>> SOUL_MENDER = BLOCK_ENTITY.register("soul_mender",
            () -> BlockEntityType.Builder.of(SoulMenderBlockEntity::new, ModBlocks.SOUL_MENDER.get()).build(null));

    public static final RegistryObject<BlockEntityType<IceBouquetTrapBlockEntity>> ICE_BOUQUET_TRAP = BLOCK_ENTITY.register("ice_bouquet_trap",
            () -> BlockEntityType.Builder.of(IceBouquetTrapBlockEntity::new, ModBlocks.ICE_BOUQUET_TRAP.get()).build(null));

    public static final RegistryObject<BlockEntityType<WindBlowerBlockEntity>> WIND_BLOWER = BLOCK_ENTITY.register("wind_blower",
            () -> BlockEntityType.Builder.of(WindBlowerBlockEntity::new, ModBlocks.WIND_BLOWER.get(), ModBlocks.MARBLE_WIND_BLOWER.get()).build(null));

    public static final RegistryObject<BlockEntityType<ResonanceCrystalBlockEntity>> RESONANCE_CRYSTAL = BLOCK_ENTITY.register("resonance_crystal",
            () -> BlockEntityType.Builder.of(ResonanceCrystalBlockEntity::new, ModBlocks.RESONANCE_CRYSTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<SculkDevourerBlockEntity>> SCULK_DEVOURER = BLOCK_ENTITY.register("sculk_devourer",
            () -> BlockEntityType.Builder.of(SculkDevourerBlockEntity::new, ModBlocks.SCULK_DEVOURER.get()).build(null));

    public static final RegistryObject<BlockEntityType<SculkConverterBlockEntity>> SCULK_CONVERTER = BLOCK_ENTITY.register("sculk_converter",
            () -> BlockEntityType.Builder.of(SculkConverterBlockEntity::new, ModBlocks.SCULK_CONVERTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<SculkGrowerBlockEntity>> SCULK_GROWER = BLOCK_ENTITY.register("sculk_grower",
            () -> BlockEntityType.Builder.of(SculkGrowerBlockEntity::new, ModBlocks.SCULK_GROWER.get()).build(null));

    public static final RegistryObject<BlockEntityType<ForbiddenGrassBlockEntity>> FORBIDDEN_GRASS = BLOCK_ENTITY.register("forbidden_grass",
            () -> BlockEntityType.Builder.of(ForbiddenGrassBlockEntity::new, ModBlocks.FORBIDDEN_GRASS.get()).build(null));

    public static final RegistryObject<BlockEntityType<HookBellBlockEntity>> HOOK_BELL = BLOCK_ENTITY.register("hook_bell",
            () -> BlockEntityType.Builder.of(HookBellBlockEntity::new, ModBlocks.HOOK_BELL.get()).build(null));

    public static final RegistryObject<BlockEntityType<ShriekObeliskBlockEntity>> SHRIEKING_OBELISK = BLOCK_ENTITY.register("shriek_obelisk",
            () -> BlockEntityType.Builder.of(ShriekObeliskBlockEntity::new, ModBlocks.SHRIEKING_OBELISK.get()).build(null));

    public static final RegistryObject<BlockEntityType<NecroBrazierBlockEntity>> NECRO_BRAZIER = BLOCK_ENTITY.register("necro_brazier",
            () -> BlockEntityType.Builder.of(NecroBrazierBlockEntity::new, ModBlocks.NECRO_BRAZIER.get()).build(null));

    public static final RegistryObject<BlockEntityType<AnimatorBlockEntity>> ANIMATOR = BLOCK_ENTITY.register("animator",
            () -> BlockEntityType.Builder.of(AnimatorBlockEntity::new, ModBlocks.ANIMATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<SealerBlockEntity>> SEALER = BLOCK_ENTITY.register("sealer",
            () -> BlockEntityType.Builder.of(SealerBlockEntity::new, ModBlocks.SEALER.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlackCrystalBlockEntity>> BLACK_CRYSTAL = BLOCK_ENTITY.register("black_crystal",
            () -> BlockEntityType.Builder.of(BlackCrystalBlockEntity::new, ModBlocks.BLACK_CRYSTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<SoulCandlestickBlockEntity>> SOUL_CANDLESTICK = BLOCK_ENTITY.register("soul_candlestick",
            () -> BlockEntityType.Builder.of(SoulCandlestickBlockEntity::new, ModBlocks.SOUL_CANDLESTICK.get()).build(null));

    public static final RegistryObject<BlockEntityType<NecroticCandlestickBlockEntity>> NECROTIC_CANDLESTICK = BLOCK_ENTITY.register("necrotic_candlestick",
            () -> BlockEntityType.Builder.of(NecroticCandlestickBlockEntity::new, ModBlocks.NECROTIC_GOLD_CANDLESTICK.get(), ModBlocks.WALL_NECROTIC_GOLD_CANDLESTICK.get()).build(null));

    public static final RegistryObject<BlockEntityType<BrewCauldronBlockEntity>> BREWING_CAULDRON = BLOCK_ENTITY.register("witch_cauldron",
            () -> BlockEntityType.Builder.of(BrewCauldronBlockEntity::new, ModBlocks.BREWING_CAULDRON.get()).build(null));

    public static final RegistryObject<BlockEntityType<HauntedMirrorBlockEntity>> HAUNTED_MIRROR = BLOCK_ENTITY.register("haunted_mirror",
            () -> BlockEntityType.Builder.of(HauntedMirrorBlockEntity::new, ModBlocks.HAUNTED_MIRROR.get()).build(null));

    public static final RegistryObject<BlockEntityType<HauntedJugBlockEntity>> HAUNTED_JUG = BLOCK_ENTITY.register("haunted_jug",
            () -> BlockEntityType.Builder.of(HauntedJugBlockEntity::new, ModBlocks.HAUNTED_JUG.get()).build(null));

    public static final RegistryObject<BlockEntityType<SpiderNestBlockEntity>> SPIDER_NEST = BLOCK_ENTITY.register("spider_nest",
            () -> BlockEntityType.Builder.of(SpiderNestBlockEntity::new, ModBlocks.SPIDER_NEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<GravestoneBlockEntity>> SHADE_GRAVESTONE = BLOCK_ENTITY.register("shade_gravestone",
            () -> BlockEntityType.Builder.of(GravestoneBlockEntity::new, ModBlocks.SHADE_GRAVESTONE.get()).build(null));

    public static final RegistryObject<BlockEntityType<OssuaryBlockEntity>> SHADE_OSSUARY = BLOCK_ENTITY.register("shade_ossuary",
            () -> BlockEntityType.Builder.of(OssuaryBlockEntity::new, ModBlocks.SHADE_OSSUARY.get()).build(null));

    public static final RegistryObject<BlockEntityType<BlazingCageBlockEntity>> BLAZING_CAGE = BLOCK_ENTITY.register("blazing_cage",
            () -> BlockEntityType.Builder.of(BlazingCageBlockEntity::new, ModBlocks.BLAZING_CAGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<FieryCrucibleBlockEntity>> FIERY_CRUCIBLE = BLOCK_ENTITY.register("fiery_crucible",
            () -> BlockEntityType.Builder.of(FieryCrucibleBlockEntity::new, ModBlocks.FIERY_CRUCIBLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<OminousPyreBlockEntity>> OMINOUS_PYRE = BLOCK_ENTITY.register("ominous_pyre",
            () -> BlockEntityType.Builder.of(OminousPyreBlockEntity::new, ModBlocks.OMINOUS_PYRE.get()).build(null));

    public static final RegistryObject<BlockEntityType<OminousIdolBlockEntity>> OMINOUS_IDOL = BLOCK_ENTITY.register("ominous_idol",
            () -> BlockEntityType.Builder.of(OminousIdolBlockEntity::new, ModBlocks.OMINOUS_IDOL.get()).build(null));

    public static final RegistryObject<BlockEntityType<OminousDecreeBlockEntity>> OMINOUS_DECREE = BLOCK_ENTITY.register("ominous_decree",
            () -> BlockEntityType.Builder.of(OminousDecreeBlockEntity::new, ModBlocks.OMINOUS_DECREE.get()).build(null));

    public static final RegistryObject<BlockEntityType<PithosBlockEntity>> PITHOS = BLOCK_ENTITY.register("pithos",
            () -> BlockEntityType.Builder.of(PithosBlockEntity::new, ModBlocks.PITHOS.get()).build(null));

    public static final RegistryObject<BlockEntityType<SpiderMotherDenBlockEntity>> SPIDER_MOTHER_DEN = BLOCK_ENTITY.register("spider_mother_den",
            () -> BlockEntityType.Builder.of(SpiderMotherDenBlockEntity::new, ModBlocks.SPIDER_MOTHER_DEN.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidSpawnerBlockEntity>> VOID_SPAWNER = BLOCK_ENTITY.register("void_spawner",
            () -> BlockEntityType.Builder.of(VoidSpawnerBlockEntity::new, ModBlocks.VOID_SPAWNER.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidVaultBlockEntity>> VOID_VAULT = BLOCK_ENTITY.register("void_vault",
            () -> BlockEntityType.Builder.of(VoidVaultBlockEntity::new, ModBlocks.VOID_VAULT.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidFrameBlockEntity>> VOID_FRAME = BLOCK_ENTITY.register("void_frame",
            () -> BlockEntityType.Builder.of(VoidFrameBlockEntity::new, ModBlocks.VOID_FRAME.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidShrineBlockEntity>> VOID_SHRINE = BLOCK_ENTITY.register("void_shrine",
            () -> BlockEntityType.Builder.of(VoidShrineBlockEntity::new, ModBlocks.VOID_SHRINE.get()).build(null));

    public static final RegistryObject<BlockEntityType<UrnBlockEntity>> URN = BLOCK_ENTITY.register("crypt_urn",
            () -> BlockEntityType.Builder.of(UrnBlockEntity::new, ModBlocks.CRYPT_URN.get(), ModBlocks.STASH_URN.get()).build(null));

    public static final RegistryObject<BlockEntityType<SpiderSacBlockEntity>> SPIDER_SAC = BLOCK_ENTITY.register("spider_sac",
            () -> BlockEntityType.Builder.of(SpiderSacBlockEntity::new, ModBlocks.SPIDER_SAC.get()).build(null));

    public static final RegistryObject<BlockEntityType<HoleBlockEntity>> HOLE = BLOCK_ENTITY.register("hole",
            () -> BlockEntityType.Builder.of(HoleBlockEntity::new, ModBlocks.HOLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<PartLiquidBlockEntity>> PART_LIQUID = BLOCK_ENTITY.register("part_liquid",
            () -> BlockEntityType.Builder.of(PartLiquidBlockEntity::new, ModBlocks.PART_LIQUID.get()).build(null));

    public static final RegistryObject<BlockEntityType<NightBeaconBlockEntity>> NIGHT_BEACON = BLOCK_ENTITY.register("night_beacon",
            () -> BlockEntityType.Builder.of(NightBeaconBlockEntity::new, ModBlocks.NIGHT_BEACON.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidBarrelBlockEntity>> VOID_BARREL = BLOCK_ENTITY.register("void_barrel",
            () -> BlockEntityType.Builder.of(VoidBarrelBlockEntity::new, ModBlocks.VOID_BARREL.get()).build(null));

    public static final RegistryObject<BlockEntityType<EndLanternBlockEntity>> END_LANTERN = BLOCK_ENTITY.register("end_lantern",
            () -> BlockEntityType.Builder.of(EndLanternBlockEntity::new, ModBlocks.END_WALL_LANTERN.get(), ModBlocks.END_STANDING_LANTERN.get(), ModBlocks.END_FLOATING_LANTERN.get()).build(null));

    public static final RegistryObject<BlockEntityType<MagicLightBlockEntity>> MAGIC_LIGHT = BLOCK_ENTITY.register("magic_light",
            () -> BlockEntityType.Builder.of(MagicLightBlockEntity::new, ModBlocks.SOUL_LIGHT_BLOCK.get(), ModBlocks.GLOW_LIGHT_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<MandalaBlockEntity>> MANDALA = BLOCK_ENTITY.register("mandala",
            () -> BlockEntityType.Builder.of(MandalaBlockEntity::new, ModBlocks.MANDALA.get()).build(null));

    public static final RegistryObject<BlockEntityType<OminousStatueBlockEntity>> OMINOUS_STATUE = BLOCK_ENTITY.register("ominous_statue",
            () -> BlockEntityType.Builder.of(OminousStatueBlockEntity::new, ModBlocks.OMINOUS_STATUE.get()).build(null));

    public static final RegistryObject<BlockEntityType<OminousBrazierStatueBlockEntity>> OMINOUS_BRAZIER_STATUE = BLOCK_ENTITY.register("ominous_brazier_statue",
            () -> BlockEntityType.Builder.of(OminousBrazierStatueBlockEntity::new, ModBlocks.OMINOUS_BRAZIER_STATUE.get()).build(null));

    public static final RegistryObject<BlockEntityType<ThroneBlockEntity>> THRONE = BLOCK_ENTITY.register("throne",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof ThroneBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(ThroneBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<SculpturedStatueBlockEntity>> SCULPTURED_STATUE = BLOCK_ENTITY.register("sculptured_statue",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof SculpturedStatueBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(SculpturedStatueBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<TallSkullBlockEntity>> TALL_SKULL = BLOCK_ENTITY.register("tall_skull",
            () -> BlockEntityType.Builder.of(TallSkullBlockEntity::new, ModBlocks.TALL_SKULL_BLOCK.get(), ModBlocks.WALL_TALL_SKULL_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<RedstoneGolemSkullBlockEntity>> REDSTONE_GOLEM_SKULL = BLOCK_ENTITY.register("redstone_golem_skull",
            () -> BlockEntityType.Builder.of(RedstoneGolemSkullBlockEntity::new, ModBlocks.REDSTONE_GOLEM_SKULL_BLOCK.get(), ModBlocks.WALL_REDSTONE_GOLEM_SKULL_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<GraveGolemSkullBlockEntity>> GRAVE_GOLEM_SKULL = BLOCK_ENTITY.register("grave_golem_skull",
            () -> BlockEntityType.Builder.of(GraveGolemSkullBlockEntity::new, ModBlocks.GRAVE_GOLEM_SKULL_BLOCK.get(), ModBlocks.WALL_GRAVE_GOLEM_SKULL_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<RedstoneMonstrosityHeadBlockEntity>> REDSTONE_MONSTROSITY_HEAD = BLOCK_ENTITY.register("redstone_monstrosity_head",
            () -> BlockEntityType.Builder.of(RedstoneMonstrosityHeadBlockEntity::new, ModBlocks.REDSTONE_MONSTROSITY_HEAD_BLOCK.get(), ModBlocks.WALL_REDSTONE_MONSTROSITY_HEAD_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<GraveMonstrosityHeadBlockEntity>> GRAVE_MONSTROSITY_HEAD = BLOCK_ENTITY.register("grave_monstrosity_head",
            () -> BlockEntityType.Builder.of(GraveMonstrosityHeadBlockEntity::new, ModBlocks.GRAVE_MONSTROSITY_HEAD_BLOCK.get(), ModBlocks.WALL_GRAVE_MONSTROSITY_HEAD_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<ModChestBlockEntity>> MOD_CHEST = BLOCK_ENTITY.register("chest",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof ModChestBlock
                                && !(block instanceof ModTrappedChestBlock)
                                && !(block instanceof CryptChestBlock)
                                && !(block instanceof LoftyChestBlock))
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(ModChestBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<ModTrappedChestBlockEntity>> MOD_TRAPPED_CHEST = BLOCK_ENTITY.register("trapped_chest",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof ModTrappedChestBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(ModTrappedChestBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<CryptChestBlockEntity>> CRYPT_CHEST = BLOCK_ENTITY.register("crypt_chest",
            () -> BlockEntityType.Builder.of(CryptChestBlockEntity::new,
                    ModBlocks.CRYPT_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<LoftyChestBlockEntity>> LOFTY_CHEST = BLOCK_ENTITY.register("lofty_chest",
            () -> BlockEntityType.Builder.of(LoftyChestBlockEntity::new,
                    ModBlocks.LOFTY_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<ModSignBlockEntity>> SIGN_BLOCK_ENTITIES = BLOCK_ENTITY.register("sign",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof ModStandSignBlock || block instanceof ModWallSignBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(ModSignBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<ModHangingSignBlockEntity>> HANGING_SIGN_BLOCK_ENTITIES = BLOCK_ENTITY.register("hanging_sign",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof ModHangingSignBlock || block instanceof ModWallHangingSignBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(ModHangingSignBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<SarcophagusBlockEntity>> SARCOPHAGUS = BLOCK_ENTITY.register("sarcophagus",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof SarcophagusBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(SarcophagusBlockEntity::new, blocks).build(null);
            }
    );

    public static final RegistryObject<BlockEntityType<PlushieBlockEntity>> PLUSHIE = BLOCK_ENTITY.register("plushie",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(RegistryObject::get)
                        .filter(block -> block instanceof PlushieBlock)
                        .toArray(Block[]::new);
                return BlockEntityType.Builder.of(PlushieBlockEntity::new, blocks).build(null);
            }
    );

}
