package net.jabe.thefaint.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.jabe.thefaint.TheFaint.MODID;

public class TheFaintEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FaintSeam>> FAINT_SEAM = ENTITY_TYPES.registerEntityType("faint_seam",
            FaintSeam::new, MobCategory.MISC, builder -> builder.sized(0.5f, 2f));
}
