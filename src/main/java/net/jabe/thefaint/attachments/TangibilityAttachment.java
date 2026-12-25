package net.jabe.thefaint.attachments;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.Tangibility.MAX_TANGIBILITY;
import static net.jabe.thefaint.attachments.Tangibility.mapCodec;

public class TangibilityAttachment {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Tangibility>> TANGIBILITY =
            ATTACHMENT_TYPES.register("tangibility", () -> AttachmentType
                    .builder(() -> new Tangibility(MAX_TANGIBILITY, MAX_TANGIBILITY))
                    .serialize(mapCodec)
                    .build()
            );

}
