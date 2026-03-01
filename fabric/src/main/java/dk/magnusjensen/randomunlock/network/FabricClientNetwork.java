package dk.magnusjensen.randomunlock.network;

import dk.magnusjensen.randomunlock.client.ClientPacketHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class FabricClientNetwork {
    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(RollItemPacket.TYPE, (packet, context) -> {
            context.client().execute(() -> {
                ClientPacketHandler.handleRollItemPacket(packet);
            });
        });
    }

}
