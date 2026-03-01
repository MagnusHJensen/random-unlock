package dk.magnusjensen.randomunlock.network;

import dk.magnusjensen.randomunlock.Utils;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.registry.NeoforgeAttachmentRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncAttachmentDataS2C(PlayerAttachment attachment) implements CustomPacketPayload {

    public static final ResourceLocation ID = Utils.modLoc("sync_attachment_data");

    public static final Type<SyncAttachmentDataS2C> TYPE = new Type<>(Utils.modLoc("sync_attachment_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncAttachmentDataS2C> STREAM_CODEC = PlayerAttachment.SYNC_CODEC.map(SyncAttachmentDataS2C::new, SyncAttachmentDataS2C::attachment);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handlePacket(SyncAttachmentDataS2C packet, IPayloadContext context) {
        // This packet is only sent from server to client, so we can be sure that this code is only run on the client.
        context.enqueueWork(() -> {
            context.player().setData(NeoforgeAttachmentRegistry.PLAYER_DATA, packet.attachment);
        });
    }
}
