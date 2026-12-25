package net.jabe.thefaint.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Tangibility(int current, int max) {
    public static final int MAX_TANGIBILITY = 300;

    public static final MapCodec<Tangibility> mapCodec = RecordCodecBuilder.mapCodec( (i) ->
        i.group(
                Codec.INT.fieldOf("current").forGetter(Tangibility::current),
                Codec.INT.fieldOf("max").forGetter(Tangibility::max)
        ).apply(i, Tangibility::new));

    public Tangibility raise(int amount) {
        int increased = current + amount;
        if (increased >= max) {
            return new Tangibility(max, max);
        } else {
            return new Tangibility(increased, max);
        }
    }

    public Tangibility lower(int amount) {
        int decreased = current - amount;
        if (decreased <= 0) {
            return new Tangibility(0, max);
        } else {
            return new Tangibility(decreased, max);
        }
    }
}
