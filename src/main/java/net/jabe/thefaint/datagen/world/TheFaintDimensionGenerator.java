package net.jabe.thefaint.datagen.world;

import net.jabe.thefaint.client.TheFaintSkyboxRenderer;
import net.jabe.thefaint.world.TheFaintBiome;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.attribute.*;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes;

import java.util.List;
import java.util.Optional;

import static net.jabe.thefaint.world.TheFaintDimension.SKYBOX_RENDERER;

public class TheFaintDimensionGenerator {
    public static void bootstrapType(BootstrapContext<DimensionType> context) {
        var bedRule = new BedRule(
                BedRule.Rule.NEVER,
                BedRule.Rule.NEVER,
                false,
                false,
                Optional.of(Component.translatable("block.minecraft.bed.no_sleep")) //TODO "If you slept here, you wouldn't be there to wake up.
        );

        context.register(
                TheFaintDimension.DIMENSION_TYPE,
                new DimensionType(
                        true,
                        true,
                        false,
                        false,
                        1.0,
                        0,
                        256,
                        256,
                        context.lookup(Registries.BLOCK).getOrThrow(BlockTags.INFINIBURN_OVERWORLD),
                        0.5F,
                        new DimensionType.MonsterSettings(ConstantInt.of(0), 7),
                        DimensionType.Skybox.OVERWORLD,
                        CardinalLighting.Type.DEFAULT, //TODO experiment with this?
                        EnvironmentAttributeMap.builder()
                                .set(EnvironmentAttributes.STAR_BRIGHTNESS, 0.6f)
                                .set(EnvironmentAttributes.BED_RULE, bedRule)
                                .set(EnvironmentAttributes.STRAW_BED_RULE, bedRule)
                                .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, false)
                                .set(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(655385))
                                .set(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0))
                                //.set(EnvironmentAttributes.FOG_START_DISTANCE, 5f) //todo experiment with fog?
                                //.set(EnvironmentAttributes.FOG_END_DISTANCE, 5f)
                                .set(NeoForgeEnvironmentAttributes.CUSTOM_SKYBOX, SKYBOX_RENDERER)
//                                .set(NeoForgeEnvironmentAttributes.CUSTOM_CLOUDS, )
                                .build(),
                        HolderSet.empty(),
                        Optional.empty()
                )
        );
    }

    public static void bootstrapStem(BootstrapContext<LevelStem> context) {
        HolderGetter<DimensionType> dimensionTypes = context.lookup(Registries.DIMENSION_TYPE);

        context.register(
                TheFaintDimension.LEVEL_STEM,
                new LevelStem(
                        dimensionTypes.getOrThrow(TheFaintDimension.DIMENSION_TYPE),
                        new FlatLevelSource(
                                new FlatLevelGeneratorSettings(
                                        Optional.empty(),
                                        context.lookup(Registries.BIOME).getOrThrow(TheFaintBiome.THE_FAINT),
                                        List.of()
                                )
                        )
                )
        );
    }
}
