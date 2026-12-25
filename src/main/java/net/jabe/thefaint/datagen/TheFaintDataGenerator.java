package net.jabe.thefaint.datagen;

import net.jabe.thefaint.datagen.biome.TheFaintBiomeGenerator;
import net.jabe.thefaint.datagen.model.TheFaintModelProvider;
import net.jabe.thefaint.datagen.language.TheFaintLanguageProvider;
import net.jabe.thefaint.datagen.world.TheFaintDimensionGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;

import static net.jabe.thefaint.TheFaint.MODID;

@EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
public class TheFaintDataGenerator {
    public static final RegistrySetBuilder registrySetBuilder = new RegistrySetBuilder()
            .add(Registries.DIMENSION_TYPE, TheFaintDimensionGenerator::bootstrapType)
            .add(Registries.LEVEL_STEM, TheFaintDimensionGenerator::bootstrapStem)
            .add(Registries.BIOME, TheFaintBiomeGenerator::bootstrap);

    @SubscribeEvent
    public static void generate(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = event.getGenerator().getPackOutput();

        generator.addProvider(
                true,
                DatapackBuiltinEntriesProvider.forWorldLayer(
                        output,
                        "The Faint world registries",
                        event.getWorldLookupProvider(),
                        registrySetBuilder,
                        Set.of(MODID)
                )
        );

        event.createProvider(outputL ->
                new TheFaintModelProvider(outputL, MODID));
        event.createProvider(outputL ->
                new TheFaintLanguageProvider(outputL, MODID));
    }
}
