package net.jabe.thefaint.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static net.jabe.thefaint.TheFaint.MODID;

public class TheFaintDimension {
    private static final Identifier THE_FAINT = Identifier.fromNamespaceAndPath(MODID, "the_faint");
    public static final Identifier THE_FAINT_TYPE = Identifier.fromNamespaceAndPath(MODID, "the_faint_type");
    public static final Identifier SKYBOX_RENDERER = Identifier.fromNamespaceAndPath(MODID, "skybox_renderer");

    public static final ResourceKey<DimensionType> DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, THE_FAINT_TYPE);
    public static final ResourceKey<LevelStem> LEVEL_STEM = ResourceKey.create(Registries.LEVEL_STEM, THE_FAINT);
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, THE_FAINT);

    public static final Vec3 DEFAULT_ARRIVAL_VEC = new Vec3(0, 128, 0);
    public static final SeamEnd DEFAULT_ARRIVAL_SEAM = new SeamEnd(TheFaintDimension.LEVEL, DEFAULT_ARRIVAL_VEC);
    public static final AABB GUARD_BOX = AABB.ofSize(DEFAULT_ARRIVAL_VEC, 6, 6, 6);

    public static boolean isInTheFaint(Level level) {
        return level.dimension().equals(LEVEL);
    }
    public static boolean isInTheFaint(SeamEnd seamEnd) {
        return seamEnd.dimension().equals(LEVEL);
    }
    public static boolean isInGuardBox(Level level, AABB aabb) {
        return isInTheFaint(level) && aabb.intersects(GUARD_BOX);
    }
}
