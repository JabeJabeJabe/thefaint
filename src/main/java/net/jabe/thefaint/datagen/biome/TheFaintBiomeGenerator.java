package net.jabe.thefaint.datagen.biome;

import net.jabe.thefaint.world.TheFaintBiome;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;

public class TheFaintBiomeGenerator {
    public static void bootstrap(BootstrapContext<Biome> context) {
        context.register(
                TheFaintBiome.THE_FAINT,
                new Biome.BiomeBuilder()
                        .hasPrecipitation(false)
                        .mobSpawnSettings(MobSpawnSettings.NO_SPAWNS)
                        .temperature(0.5f)
                        .downfall(0.5f)
                        .specialEffects(new BiomeSpecialEffects.Builder().waterColor(4159204).build()) //todo change water color?
                        .generationSettings(BiomeGenerationSettings.EMPTY)
                        .build()
        );
    }
}
