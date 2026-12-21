package net.jabe.thefaint.datagen.model;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;

import static net.jabe.thefaint.item.TheFaintItems.*;

public class TheFaintModelProvider extends ModelProvider {
    public TheFaintModelProvider(PackOutput output, String modid) {
        super(output, modid);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(FAINT_NEEDLE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FAINT_THREAD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(SEAM_RIPPER.get(), ModelTemplates.FLAT_ITEM);


    }
}
