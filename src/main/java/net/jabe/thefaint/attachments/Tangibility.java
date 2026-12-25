package net.jabe.thefaint.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;

import static net.jabe.thefaint.attachments.TangibilityAttachment.TANGIBILITY;

public record Tangibility(int current, int max) {
    public static final int MAX_TANGIBILITY = 300;

    public static final MapCodec<Tangibility> mapCodec = RecordCodecBuilder.mapCodec( (i) ->
        i.group(
                Codec.INT.fieldOf("current").forGetter(Tangibility::current),
                Codec.INT.fieldOf("max").forGetter(Tangibility::max)
        ).apply(i, Tangibility::new));

    private static void setPlayer(Player player, Tangibility tangibility) {
        player.setData(TANGIBILITY, tangibility);
    }

    public Tangibility recover(int amount) {
        int increased = current + amount;
        if (increased >= max) {
            return new Tangibility(max, max);
        } else {
            return new Tangibility(increased, max);
        }
    }

    public static void recoverPlayer(Player player, int amount) {
        setPlayer(player, player.getData(TANGIBILITY).recover(amount));
    }

    public Tangibility drain(int amount) {
        int decreased = current - amount;
        if (decreased <= 0) {
            return new Tangibility(0, max);
        } else {
            return new Tangibility(decreased, max);
        }
    }

    public static void drainPlayer(Player player, int amount) {
        setPlayer(player, player.getData(TANGIBILITY).drain(amount));
    }
}
