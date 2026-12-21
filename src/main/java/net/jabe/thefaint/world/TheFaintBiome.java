package net.jabe.thefaint.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

import static net.jabe.thefaint.TheFaint.MODID;

public class TheFaintBiome {

    private static final Identifier THE_FAINT_id = Identifier.fromNamespaceAndPath(MODID, "the_faint");

    public static final ResourceKey<Biome> THE_FAINT = ResourceKey.create(Registries.BIOME, THE_FAINT_id);
}
