package dk.magnusjensen.randomunlock.network;

import dk.magnusjensen.randomunlock.client.ClientPacketHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class NeoforgeClientNetworkHandler {
    public static void handleRollItemPacket(RollItemPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientPacketHandler.handleRollItemPacket(packet);
        });
    }
}
