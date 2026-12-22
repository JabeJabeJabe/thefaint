package net.jabe.thefaint.datagen.language;

import net.jabe.thefaint.world.TheFaintBiome;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import static net.jabe.thefaint.entity.TheFaintEntities.FAINT_SEAM;
import static net.jabe.thefaint.item.TheFaintItems.*;

public class TheFaintLanguageProvider extends LanguageProvider {
    public TheFaintLanguageProvider(PackOutput output, String modid) {
        super(output, modid, "en_us");
    }

    @Override
    protected void addTranslations() {
        addDimension(TheFaintDimension.LEVEL, "The Faint");
        addBiome(TheFaintBiome.THE_FAINT, "The Faint");
        addItem(FAINT_NEEDLE, "Faint Needle");
        addItem(FAINT_THREAD, "Faint Thread");
        addItem(SEAM_RIPPER, "Seam Ripper");
        add("itemGroup.thefaint", "The Faint");
        addEntityType(FAINT_SEAM, "Faint Seam");
    }
}
