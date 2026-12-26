package net.jabe.thefaint.attachments;

import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Util;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.Tangibility.*;

public class TheFaintAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Tangibility>> TANGIBILITY =
            ATTACHMENT_TYPES.register("tangibility", () -> AttachmentType
                    .builder(() -> new Tangibility(MAX_TANGIBILITY, MAX_TANGIBILITY))
                    .serialize(MAP_CODEC)
                            .sync((iAttachmentHolder, serverPlayer) -> iAttachmentHolder == serverPlayer, STREAM_CODEC)
                    .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<UUID>> ENTRY_SEAM =
            ATTACHMENT_TYPES.register("entry_seam", () -> AttachmentType
                    .builder(() -> Util.NIL_UUID)
                    .serialize(UUIDUtil.CODEC.fieldOf("link_id"))
                    .build());

}
