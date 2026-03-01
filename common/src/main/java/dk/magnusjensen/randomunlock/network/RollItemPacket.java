package dk.magnusjensen.randomunlock.network;

import dk.magnusjensen.randomunlock.Utils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;


public record RollItemPacket(
    ResourceLocation endItem,
    int durationInSeconds
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RollItemPacket> TYPE = new CustomPacketPayload.Type<>(Utils.modLoc("roll_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RollItemPacket> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, RollItemPacket::endItem,
        ByteBufCodecs.INT, RollItemPacket::durationInSeconds,
        RollItemPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
