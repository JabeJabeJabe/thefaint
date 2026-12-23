package net.jabe.thefaint.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record SeamLink(UUID id, SeamEnd forward, Optional<SeamEnd> backwardOpt, UUID creator) {
    public static final Codec<SeamLink> CODEC = RecordCodecBuilder.create((i) ->
            i.group(
                    UUIDUtil.CODEC.fieldOf("id").forGetter(SeamLink::id),
                    SeamEnd.CODEC.fieldOf("forward").forGetter(SeamLink::forward),
                    SeamEnd.CODEC.optionalFieldOf("backward").forGetter(SeamLink::backwardOpt),
                    UUIDUtil.CODEC.fieldOf("creator").forGetter(SeamLink::creator)
            ).apply(i, SeamLink::new));

    public boolean isPending() {
        return this.backwardOpt.isEmpty();
    }

    public enum LINK_FINISH_PENDING_RESULT {
        SUCCESS, //everything as expected
        MISSING_REGISTRY, //forward link destroyed (in which case shouldn't get here)
        ALREADY_FINISHED //used in creative, so thread not consumed
    }
}
