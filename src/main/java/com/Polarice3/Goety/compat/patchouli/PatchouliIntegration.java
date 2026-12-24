package com.Polarice3.Goety.compat.patchouli;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.compat.ICompatable;
import com.Polarice3.Goety.init.ModTags;
import com.google.common.base.Suppliers;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import vazkii.patchouli.api.IMultiblock;
import vazkii.patchouli.api.IStateMatcher;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.function.Supplier;

public class PatchouliIntegration implements ICompatable {
    public void setup(FMLCommonSetupEvent event) {
        PatchouliAPI.get().registerMultiblock(Goety.location("whisperer"), WHISPERER.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("leapleaf"), LEAPLEAF.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("flame_construct"), FLAME_CONSTRUCT.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("mud_golem"), MUD_GOLEM.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("ice_golem"), ICE_GOLEM.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("squall_golem"), SQUALL_GOLEM.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("redstone_golem"), REDSTONE_GOLEM.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("redstone_golem_revive"), REDSTONE_GOLEM_REVIVE.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("grave_golem"), GRAVE_GOLEM.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("grave_golem_revive"), GRAVE_GOLEM_REVIVE.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("grave_cube"), GRAVE_CUBE.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("redstone_monstrosity"), REDSTONE_MONSTROSITY.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("redstone_monstrosity_revive"), REDSTONE_MONSTROSITY_REVIVE.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("grave_monstrosity"), GRAVE_MONSTROSITY.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("grave_monstrosity_revive"), GRAVE_MONSTROSITY_REVIVE.get());
        PatchouliAPI.get().registerMultiblock(Goety.location("so_example"), SO_EXAMPLE.get());
    }

    public static ItemStack getBlackBook(){
        return PatchouliAPI.get().getBookStack(Goety.location("black_book"));
    }

    public static ItemStack getWitchesBrew(){
        return PatchouliAPI.get().getBookStack(Goety.location("witches_brew"));
    }

    public static final Supplier<IMultiblock> WHISPERER = Suppliers.memoize(() -> {
        IStateMatcher leaves = PatchouliAPI.get().predicateMatcher(ModBlocks.OVERGROWN_ROOTS.get(),
                state -> state.is(ModBlocks.OVERGROWN_ROOTS.get()));
        IStateMatcher moss = PatchouliAPI.get().predicateMatcher(Blocks.MOSS_BLOCK,
                state -> state.is(Blocks.MOSS_BLOCK));
        IStateMatcher blossom = PatchouliAPI.get().predicateMatcher(ModBlocks.CORPSE_BLOSSOM.get(),
                state -> state.is(ModBlocks.CORPSE_BLOSSOM.get()));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "C"
                        },
                        {
                                "0"
                        },
                        {
                                "H",
                        }
                },
                'H', leaves,
                'C', blossom,
                '0', moss
        );
    });

    public static final Supplier<IMultiblock> LEAPLEAF = Suppliers.memoize(() -> {
        IStateMatcher roots = PatchouliAPI.get().predicateMatcher(ModBlocks.OVERGROWN_ROOTS.get(),
                state -> state.is(ModBlocks.OVERGROWN_ROOTS.get()));
        IStateMatcher leaves = PatchouliAPI.get().predicateMatcher(Blocks.JUNGLE_LEAVES,
                state -> state.is(Blocks.JUNGLE_LEAVES));
        IStateMatcher blossom = PatchouliAPI.get().predicateMatcher(ModBlocks.CORPSE_BLOSSOM.get(),
                state -> state.is(ModBlocks.CORPSE_BLOSSOM.get()));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_C_"
                        },
                        {
                                "L0L"
                        },
                        {
                                "HHH"
                        }
                },
                'H', roots,
                'L', leaves,
                'C', blossom,
                '0', roots
        );
    });

    public static final Supplier<IMultiblock> FLAME_CONSTRUCT = Suppliers.memoize(() -> {
        IStateMatcher brazier = PatchouliAPI.get().predicateMatcher(ModBlocks.DEEPSLATE_BRAZIER.get(),
                state -> state.is(ModTags.Blocks.BRAZIER));
        IStateMatcher magma = PatchouliAPI.get().predicateMatcher(Blocks.MAGMA_BLOCK,
                state -> state.is(Blocks.MAGMA_BLOCK));
        IStateMatcher deepslate = PatchouliAPI.get().predicateMatcher(Blocks.DEEPSLATE,
                state -> state.getBlock().getDescriptionId().contains("deepslate") && state.isSolid());
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "B"
                        },
                        {
                                "0"
                        },
                        {
                                "D"
                        }
                },
                'B', brazier,
                'D', deepslate,
                '0', magma
        );
    });

    public static final Supplier<IMultiblock> MUD_GOLEM = Suppliers.memoize(() -> {
        IStateMatcher mud = PatchouliAPI.get().predicateMatcher(Blocks.MUD,
                state -> state.is(Blocks.MUD));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "M0M"
                        }
                },
                'M', mud,
                '0', mud
        );
    });

    public static final Supplier<IMultiblock> ICE_GOLEM = Suppliers.memoize(() -> {
        IStateMatcher packed_ice = PatchouliAPI.get().predicateMatcher(Blocks.PACKED_ICE,
                state -> state.is(Blocks.PACKED_ICE));
        IStateMatcher blue_ice = PatchouliAPI.get().predicateMatcher(Blocks.BLUE_ICE,
                state -> state.is(Blocks.BLUE_ICE));
        IStateMatcher snow = PatchouliAPI.get().predicateMatcher(Blocks.SNOW_BLOCK,
                state -> state.is(Blocks.SNOW_BLOCK));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_S_"
                        },
                        {
                                "P0P"
                        },
                        {
                                "_P_"
                        }
                },
                'P', packed_ice,
                'S', snow,
                '0', blue_ice
        );
    });

    public static final Supplier<IMultiblock> SQUALL_GOLEM = Suppliers.memoize(() -> {
        IStateMatcher highrockMold = PatchouliAPI.get().predicateMatcher(ModBlocks.POLISHED_HIGHROCK_BLOCK.get(),
                state -> state.is(ModBlocks.POLISHED_HIGHROCK_BLOCK.get()));
        IStateMatcher grateMold = PatchouliAPI.get().predicateMatcher(ModBlocks.RUSTY_IRON_GRATE.get(),
                state -> state.is(ModBlocks.RUSTY_IRON_GRATE.get()));
        IStateMatcher bricks = PatchouliAPI.get().predicateMatcher(Blocks.STONE_BRICKS,
                state -> state.is(Blocks.STONE_BRICKS));
        IStateMatcher gold = PatchouliAPI.get().predicateMatcher(ModBlocks.INDENTED_GOLD_BLOCK.get(),
                state -> state.is(ModTags.Blocks.INDENTED_GOLD_BLOCKS));
        IStateMatcher jade = PatchouliAPI.get().predicateMatcher(ModBlocks.JADE_BLOCK.get(),
                state -> state.is(ModBlocks.JADE_BLOCK.get()));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_________",
                                "___HHH___",
                                "__HSGSH__",
                                "__HGJGH__",
                                "__HSGSH__",
                                "___HHH___",
                                "_________"
                        },
                        {
                                "_________",
                                "_________",
                                "___III___",
                                "___I0I___",
                                "___III___",
                                "_________",
                                "_________"
                        }
                },
                'H', highrockMold,
                'S', bricks,
                'G', gold,
                'J', jade,
                'I', grateMold,
                '0', grateMold
        );
    });

    public static final Supplier<IMultiblock> REDSTONE_GOLEM = Suppliers.memoize(() -> {
        IStateMatcher diamondMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DIAMOND_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DIAMOND_MOLD_BLOCK.get()));
        IStateMatcher redstoneCore = PatchouliAPI.get().predicateMatcher(Blocks.REDSTONE_BLOCK,
                state -> state.is(Tags.Blocks.STORAGE_BLOCKS_REDSTONE));
        IStateMatcher stoneMold = PatchouliAPI.get().predicateMatcher(Blocks.STONE_BRICKS,
                state -> state.getBlock().getDescriptionId().contains("bricks") && !(state.getBlock() instanceof SlabBlock) && !(state.getBlock() instanceof StairBlock) && !(state.getBlock() instanceof WallBlock));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "___LLL___",
                                "__LSDSL__",
                                "_LDRRRDL_",
                                "LSRRRRRSL",
                                "LDRRRRRDL",
                                "LSRRRRRSL",
                                "_LDRRRDL_",
                                "__LSDSL__",
                                "___LLL___",
                        },
                        {
                                "_________",
                                "___LLL___",
                                "__LSDSL__",
                                "_LSSSSSL_",
                                "_LDS0SDL_",
                                "_LSSSSSL_",
                                "__LSDSL__",
                                "___LLL___",
                                "_________",
                        }
                },
                'L', Blocks.LAVA,
                'D', diamondMold,
                'R', redstoneCore,
                'S', stoneMold,
                '0', stoneMold
        );
    });

    public static final Supplier<IMultiblock> REDSTONE_GOLEM_REVIVE = Suppliers.memoize(() -> {
        IStateMatcher diamond = PatchouliAPI.get().predicateMatcher(ModBlocks.DIAMOND_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DIAMOND_MOLD_BLOCK.get()));
        IStateMatcher redstoneCore = PatchouliAPI.get().predicateMatcher(Blocks.REDSTONE_BLOCK,
                state -> state.is(Tags.Blocks.STORAGE_BLOCKS_REDSTONE));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "__H__"
                        },
                        {
                                "RRRRR"
                        },
                        {
                                "_RRR_"
                        },
                        {
                                "__0__"
                        }
                },
                'H', ModBlocks.REDSTONE_GOLEM_SKULL_BLOCK.get(),
                'R', redstoneCore,
                '0', diamond
        );
    });

    public static final Supplier<IMultiblock> GRAVE_GOLEM = Suppliers.memoize(() -> {
        IStateMatcher cryptMold = PatchouliAPI.get().predicateMatcher(ModBlocks.CRYPT_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.CRYPT_STONE));
        IStateMatcher darkMetalMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DARK_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DARK_MOLD_BLOCK.get()));
        IStateMatcher graveSoil = PatchouliAPI.get().predicateMatcher(ModBlocks.GRAVE_SOIL.get(),
                state -> state.is(ModBlocks.GRAVE_SOIL.get()));
        IStateMatcher skullPiles = PatchouliAPI.get().predicateMatcher(ModBlocks.SKULL_PILE.get(),
                state -> state.is(ModBlocks.SKULL_PILE.get()));
        IStateMatcher shadeBody = PatchouliAPI.get().predicateMatcher(ModBlocks.SHADE_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.SHADE_STONE));
        IStateMatcher boneMold = PatchouliAPI.get().predicateMatcher(Blocks.BONE_BLOCK,
                state -> state.is(Blocks.BONE_BLOCK));
        IStateMatcher soulSand = PatchouliAPI.get().predicateMatcher(Blocks.SOUL_SAND,
                state -> state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "___BDB___",
                                "_DBLLLBD_",
                                "_BLCSCLB_",
                                "BLCOPOCLB",
                                "DLSPPPSLD",
                                "BLCOPOCLB",
                                "_BLCSCLB_",
                                "_DBLLLBD_",
                                "___BDB___",
                        },
                        {
                                "_________",
                                "___BDB___",
                                "__DBBBD__",
                                "_BBBBBBB_",
                                "_DBB0BBD_",
                                "_BBBBBBB_",
                                "__DBBBD__",
                                "___BDB___",
                                "_________",
                        }
                },
                'L', shadeBody,
                'B', cryptMold,
                'D', darkMetalMold,
                'P', skullPiles,
                'O', boneMold,
                'C', graveSoil,
                'S', soulSand,
                '0', cryptMold
        );
    });

    public static final Supplier<IMultiblock> GRAVE_GOLEM_REVIVE = Suppliers.memoize(() -> {
        IStateMatcher shadeStone = PatchouliAPI.get().predicateMatcher(ModBlocks.SHADE_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.SHADE_STONE));
        IStateMatcher graveSoil = PatchouliAPI.get().predicateMatcher(ModBlocks.GRAVE_SOIL.get(),
                state -> state.is(ModBlocks.GRAVE_SOIL.get()));
        IStateMatcher skullPile = PatchouliAPI.get().predicateMatcher(ModBlocks.SKULL_PILE.get(),
                state -> state.is(ModBlocks.SKULL_PILE.get()));
        IStateMatcher boneBlock = PatchouliAPI.get().predicateMatcher(Blocks.BONE_BLOCK,
                state -> state.is(Blocks.BONE_BLOCK));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "__H__"
                        },
                        {
                                "#GGG#"
                        },
                        {
                                "#DDD#"
                        },
                        {
                                "B_0_B"
                        }
                },
                'H', ModBlocks.GRAVE_GOLEM_SKULL_BLOCK.get(),
                '#', shadeStone,
                'G', graveSoil,
                'B', boneBlock,
                'D', skullPile,
                '0', skullPile
        );
    });

    public static final Supplier<IMultiblock> GRAVE_CUBE = Suppliers.memoize(() -> {
        IStateMatcher shadeStone = PatchouliAPI.get().predicateMatcher(ModBlocks.SHADE_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.SHADE_STONE));
        IStateMatcher graveSoil = PatchouliAPI.get().predicateMatcher(ModBlocks.GRAVE_SOIL.get(),
                state -> state.is(ModBlocks.GRAVE_SOIL.get()));
        IStateMatcher boneBlock = PatchouliAPI.get().predicateMatcher(Blocks.BONE_BLOCK,
                state -> state.is(Blocks.BONE_BLOCK));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "#G#",
                                "G0G",
                                "#G#"
                        }
                },
                '#', shadeStone,
                'G', graveSoil,
                '0', boneBlock
        );
    });

    public static final Supplier<IMultiblock> REDSTONE_MONSTROSITY = Suppliers.memoize(() -> {
        IStateMatcher diamondMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DIAMOND_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DIAMOND_MOLD_BLOCK.get()));
        IStateMatcher redstone = PatchouliAPI.get().predicateMatcher(Blocks.REDSTONE_BLOCK,
                state -> state.is(Tags.Blocks.STORAGE_BLOCKS_REDSTONE));
        IStateMatcher redstoneCore = PatchouliAPI.get().predicateMatcher(ModBlocks.MONSTROUS_CORE.get(),
                state -> state.is(ModBlocks.MONSTROUS_CORE.get()));
        IStateMatcher stoneMold = PatchouliAPI.get().predicateMatcher(Blocks.STONE_BRICKS,
                state -> state.getBlock().getDescriptionId().contains("bricks") && !(state.getBlock() instanceof SlabBlock) && !(state.getBlock() instanceof StairBlock) && !(state.getBlock() instanceof WallBlock));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_____LLLLL_____",
                                "____LDSDSDL____",
                                "___LSRRRRRSL___",
                                "__LDRRRRRRRDL__",
                                "_LSRRRRRRRRRSL_",
                                "LDRRRRRRRRRRRDL",
                                "LSRRRRRRRRRRRSL",
                                "LDRRRRRCRRRRRDL",
                                "LSRRRRRRRRRRRSL",
                                "LDRRRRRRRRRRRDL",
                                "_LSRRRRRRRRRSL_",
                                "__LDRRRRRRRDL__",
                                "___LSRRRRRSL___",
                                "____LDSDSDL____",
                                "_____LLLLL_____"
                        },
                        {
                                "_______________",
                                "_____LLLLL_____",
                                "____LDSDSDL____",
                                "___LSSDSDSSL___",
                                "__LSSSSSSSSSL__",
                                "_LDSSSSSSSSSDL_",
                                "_LSDSSSDSSSDSL_",
                                "_LDSSSD0DSSSDL_",
                                "_LSDSSSDSSSDSL_",
                                "_LDSSSSSSSSSDL_",
                                "__LSSSSSSSSSL__",
                                "___LSSDSDSSL___",
                                "____LDSDSDL____",
                                "_____LLLLL_____",
                                "_______________"
                        }
                },
                'L', Blocks.LAVA,
                'D', diamondMold,
                'R', redstone,
                'C', redstoneCore,
                'S', stoneMold,
                '0', stoneMold
        );
    });

    public static final Supplier<IMultiblock> REDSTONE_MONSTROSITY_REVIVE = Suppliers.memoize(() -> {
        IStateMatcher redstoneBlocks = PatchouliAPI.get().predicateMatcher(Blocks.REDSTONE_BLOCK,
                state -> state.is(Tags.Blocks.STORAGE_BLOCKS_REDSTONE));
        IStateMatcher diamondMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DIAMOND_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DIAMOND_MOLD_BLOCK.get()));
        IStateMatcher core = PatchouliAPI.get().predicateMatcher(ModBlocks.MONSTROUS_CORE.get(),
                state -> state.is(ModBlocks.MONSTROUS_CORE.get()));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "___H___"
                        },
                        {
                                "D#####D"
                        },
                        {
                                "###R###"
                        },
                        {
                                "_#####_"
                        },
                        {
                                "_##0##_"
                        }
                },
                'H', ModBlocks.REDSTONE_MONSTROSITY_HEAD_BLOCK.get(),
                '#', redstoneBlocks,
                'R', core,
                'D', diamondMold,
                '0', diamondMold
        );
    });

    public static final Supplier<IMultiblock> GRAVE_MONSTROSITY = Suppliers.memoize(() -> {
        IStateMatcher darkMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DARK_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DARK_MOLD_BLOCK.get()));
        IStateMatcher skullPile = PatchouliAPI.get().predicateMatcher(ModBlocks.SKULL_PILE.get(),
                state -> state.is(ModBlocks.SKULL_PILE.get()));
        IStateMatcher core = PatchouliAPI.get().predicateMatcher(ModBlocks.MONSTROUS_CORE.get(),
                state -> state.is(ModBlocks.MONSTROUS_CORE.get()));
        IStateMatcher soulSand = PatchouliAPI.get().predicateMatcher(Blocks.SOUL_SAND,
                state -> state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS));
        IStateMatcher boneBlocks = PatchouliAPI.get().predicateMatcher(Blocks.BONE_BLOCK,
                state -> state.is(Blocks.BONE_BLOCK));
        IStateMatcher graveSoil = PatchouliAPI.get().predicateMatcher(ModBlocks.GRAVE_SOIL.get(),
                state -> state.is(ModBlocks.GRAVE_SOIL.get()));
        IStateMatcher shadeStone = PatchouliAPI.get().predicateMatcher(ModBlocks.SHADE_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.SHADE_STONE));
        IStateMatcher cryptMold = PatchouliAPI.get().predicateMatcher(ModBlocks.CRYPT_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.CRYPT_STONE));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_______________",
                                "_____GSGSG_____",
                                "____SLLLLLS____",
                                "___GLLIIILLG___",
                                "__SLLIIBIILLS__",
                                "_GLLIIBNBIILLG_",
                                "_SLIIBRRRBIILS_",
                                "_GLIBNRCRNBILG_",
                                "_SLIIBRRRBIILS_",
                                "_GLLIIBNBIILLG_",
                                "__SLLIIBIILLS__",
                                "___GLLIIILLG___",
                                "____SLLLLLS____",
                                "_____GSGSG_____",
                                "_______________"
                        },
                        {
                                "_______________",
                                "_______________",
                                "_____GSGSG_____",
                                "____SSGSGSS____",
                                "___SSSSSSSSS___",
                                "__GSSSSSSSSSG__",
                                "__SGSSSGSSSGS__",
                                "__GSSSG0GSSSG__",
                                "__SGSSSGSSSGS__",
                                "__GSSSSSSSSSG__",
                                "___SSSSSSSSS___",
                                "____SSGSGSS____",
                                "_____GSGSG_____",
                                "_______________",
                                "_______________"
                        }
                },
                'L', shadeStone,
                'N', boneBlocks,
                'B', soulSand,
                'I', graveSoil,
                'G', darkMold,
                'R', skullPile,
                'C', core,
                'S', cryptMold,
                '0', cryptMold
        );
    });

    public static final Supplier<IMultiblock> GRAVE_MONSTROSITY_REVIVE = Suppliers.memoize(() -> {
        IStateMatcher darkMold = PatchouliAPI.get().predicateMatcher(ModBlocks.DARK_MOLD_BLOCK.get(),
                state -> state.is(ModBlocks.DARK_MOLD_BLOCK.get()));
        IStateMatcher skullPile = PatchouliAPI.get().predicateMatcher(ModBlocks.SKULL_PILE.get(),
                state -> state.is(ModBlocks.SKULL_PILE.get()));
        IStateMatcher core = PatchouliAPI.get().predicateMatcher(ModBlocks.MONSTROUS_CORE.get(),
                state -> state.is(ModBlocks.MONSTROUS_CORE.get()));
        IStateMatcher soulSand = PatchouliAPI.get().predicateMatcher(Blocks.SOUL_SAND,
                state -> state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS));
        IStateMatcher boneBlocks = PatchouliAPI.get().predicateMatcher(Blocks.BONE_BLOCK,
                state -> state.is(Blocks.BONE_BLOCK));
        IStateMatcher graveSoil = PatchouliAPI.get().predicateMatcher(ModBlocks.GRAVE_SOIL.get(),
                state -> state.is(ModBlocks.GRAVE_SOIL.get()));
        IStateMatcher shadeStone = PatchouliAPI.get().predicateMatcher(ModBlocks.SHADE_STONE_BLOCK.get(),
                state -> state.is(ModTags.Blocks.SHADE_STONE));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                            "___H___"
                        },
                        {
                            "SGG#GGS"
                        },
                        {
                            "NB#R#BN"
                        },
                        {
                            "_SB#BS_"
                        },
                        {
                            "_SS0SS_"
                        }
                },
                'H', ModBlocks.GRAVE_MONSTROSITY_HEAD_BLOCK.get(),
                '#', skullPile,
                'R', core,
                'G', graveSoil,
                'B', soulSand,
                'S', shadeStone,
                'N', boneBlocks,
                '0', darkMold
        );
    });

    public static final Supplier<IMultiblock> SO_EXAMPLE = Suppliers.memoize(() -> {
        IStateMatcher obelisk = PatchouliAPI.get().predicateMatcher(ModBlocks.SHRIEKING_OBELISK.get(),
                state -> state.is(ModBlocks.SHRIEKING_OBELISK.get()));
        IStateMatcher cage = PatchouliAPI.get().predicateMatcher(ModBlocks.CURSED_CAGE_BLOCK.get(),
                state -> state.is(ModBlocks.CURSED_CAGE_BLOCK.get()));
        IStateMatcher filler = PatchouliAPI.get().predicateMatcher(Blocks.COBBLESTONE,
                state -> state.is(Blocks.COBBLESTONE));
        IStateMatcher skull = PatchouliAPI.get().predicateMatcher(ModBlocks.TALL_SKULL_BLOCK.get(),
                state -> state.is(ModBlocks.TALL_SKULL_BLOCK.get()));
        IStateMatcher air = PatchouliAPI.get().predicateMatcher(Blocks.AIR,
                state -> state.is(Blocks.AIR));
        return PatchouliAPI.get().makeMultiblock(
                new String[][] {
                        {
                                "_____",
                                "_____",
                                "__O__",
                                "_____",
                                "_____"
                        },
                        {
                                "_____",
                                "_SSS_",
                                "_SCS_",
                                "_SSS_",
                                "_____"
                        },
                        {
                                "SSSSS",
                                "SFFFS",
                                "SF0FS",
                                "SFFFS",
                                "SSSSS"
                        }
                },
                'O', obelisk,
                'C', cage,
                'S', skull,
                'F', filler,
                '0', air
        );
    });
}
