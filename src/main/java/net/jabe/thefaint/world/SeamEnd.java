package net.jabe.thefaint.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record SeamEnd(ResourceKey<Level> dimension, Vec3 position) {
    public static final Codec<SeamEnd> CODEC = RecordCodecBuilder.create((i) ->
            i.group(
                    Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(SeamEnd::dimension),
                    Vec3.CODEC.fieldOf("position").forGetter(SeamEnd::position)
            ).apply(i, SeamEnd::new));

    public static Vec3 getSpawnPosition(Player player) {
        return player.position().add(0d, 0.3d, 0d);
    }
}
