package dk.magnusjensen.randomunlock.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class FabricNetwork {
    public static void register() {
        PayloadTypeRegistry.playS2C().register(RollItemPacket.TYPE, RollItemPacket.STREAM_CODEC);
    }

}
