package dk.magnusjensen.randomunlock.registry;

import dk.magnusjensen.randomunlock.Constants;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentRegistryImpl;
import net.minecraft.resources.ResourceLocation;

public class FabricAttachmentRegistry {
    public static final AttachmentType<PlayerAttachment> PLAYER_DATA = AttachmentRegistry.create(
        ResourceLocation.tryBuild(Constants.MOD_ID, "player_data"),
        (builder) -> builder.initializer(PlayerAttachment::new)
            .persistent(PlayerAttachment.CODEC)
            .syncWith(PlayerAttachment.SYNC_CODEC, (attachmentTarget, serverPlayer) -> {
                return true; // Sync all?
            })
    );

    public static <T> AttachmentType<T> findById(ResourceLocation id) {
        var attachmentType = AttachmentRegistryImpl.get(id);

        return (AttachmentType<T>) attachmentType;
    }

    public static void register() {
        Constants.LOG.info("Registering attachments for Fabric.");
    }
}
