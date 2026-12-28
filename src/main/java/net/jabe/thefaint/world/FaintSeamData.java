package net.jabe.thefaint.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.*;

import static net.jabe.thefaint.TheFaint.MODID;

public class FaintSeamData extends SavedData {
    private final Map<UUID, SeamLink> seamLinksMap = new HashMap<>();

    public FaintSeamData() {
    }

    public FaintSeamData(List<SeamLink> seamLinks) {
        seamLinks.forEach(l -> seamLinksMap.put(l.id(), l));
    }

    public static final Codec<FaintSeamData> CODEC = RecordCodecBuilder.create((i) ->
            i.group(
                    SeamLink.CODEC.listOf().fieldOf("links").forGetter(data -> List.copyOf(data.seamLinksMap.values()))
            ).apply(i, FaintSeamData::new));

    public static final SavedDataType<FaintSeamData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(MODID, "faint_seams"), FaintSeamData::new, CODEC);

    public static FaintSeamData get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public SeamLink createPendingLink(UUID creatorId, SeamEnd forward, Optional<Component> name) {
        UUID id = UUID.randomUUID();
        SeamLink link = new SeamLink(id, forward, Optional.empty(), creatorId, name);
        seamLinksMap.put(id, link);
        setDirty();
        return link;
    }

    public SeamLink.LINK_FINISH_PENDING_RESULT finishPendingLink(UUID linkId, SeamEnd backward) {
        Optional<SeamLink> linkOpt = findLink(linkId);
        if (linkOpt.isEmpty()) {
            return SeamLink.LINK_FINISH_PENDING_RESULT.MISSING_REGISTRY;
        }
        SeamLink oldLink = linkOpt.get();
        if (oldLink.isPending()) {
            seamLinksMap.put(linkId, new SeamLink(oldLink.id(), oldLink.forward(), Optional.of(backward), oldLink.creator(), oldLink.name()));
            setDirty();
            return SeamLink.LINK_FINISH_PENDING_RESULT.SUCCESS;
        }
        return SeamLink.LINK_FINISH_PENDING_RESULT.ALREADY_FINISHED;
    }

    public Optional<SeamLink> findLink(UUID linkId) {
        return Optional.ofNullable(seamLinksMap.get(linkId));
    }

    public void removeLink(UUID linkId) {
        seamLinksMap.remove(linkId);
        setDirty();
    }
}
