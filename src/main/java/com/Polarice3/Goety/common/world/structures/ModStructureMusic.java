package com.Polarice3.Goety.common.world.structures;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;


public class ModStructureMusic {
    private static final Map<ResourceLocation, StructureMusic> REGISTRY = new LinkedHashMap<>();

    public static final StructureMusic ROYAL_TRIBUTE = register("royal_tribute", ModSounds.ROYAL_TRIBUTE_MUSIC, 0.05F, false);
    public static final StructureMusic SPIDER_DEN = register("spider_den", ModSounds.SPIDER_DEN_MUSIC, 0.5F, true);
    public static final StructureMusic GRAVEYARD = register("graveyard", ModSounds.GRAVEYARD_MUSIC, 0.25F, true);
    public static final StructureMusic WIND_SHRINE = register("wind_shrine", ModSounds.WIND_SHRINE_MUSIC, 1.0F, true);
    public static final StructureMusic CRYPT = register("crypt", ModSounds.CRYPT_MUSIC, 1.0F, true);
    public static final StructureMusic FINAL_TERMINAL = register("final_terminal", ModSounds.FINAL_TERMINAL_MUSIC, 0.5F, true);

    public static final StructureMusic ANCIENT_CITY = register("ancient_city", ModSounds.ANCIENT_CITY_MUSIC, 1.0F, true);
    public static final StructureMusic STRONGHOLD = register("stronghold", ModSounds.STRONGHOLD_MUSIC, 0.5F, true);

    public static StructureMusic register(String name, Supplier<SoundEvent> sound, float volume, boolean loop) {
        ResourceLocation id = Goety.location(name);
        TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE, Goety.location("music/" + name));
        StructureMusic music = new StructureMusic(id, tag, sound, volume, loop);
        REGISTRY.put(id, music);
        return music;
    }

    public static Collection<StructureMusic> getAll() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    @Nullable
    public static StructureMusic get(@Nullable ResourceLocation id) {
        return id == null ? null : REGISTRY.get(id);
    }

    public record StructureMusic(ResourceLocation id, TagKey<Structure> structures, Supplier<SoundEvent> sound, float volume, boolean loop) {
    }
}
