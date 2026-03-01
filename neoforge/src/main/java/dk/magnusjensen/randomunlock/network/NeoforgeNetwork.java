package dk.magnusjensen.randomunlock.network;

import dk.magnusjensen.randomunlock.Constants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class NeoforgeNetwork {

    @SubscribeEvent
    public static void registerNetworkPackets(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
            SyncAttachmentDataS2C.TYPE,
            SyncAttachmentDataS2C.STREAM_CODEC,
            SyncAttachmentDataS2C::handlePacket
        );
        registrar.playToClient(
            RollItemPacket.TYPE,
            RollItemPacket.STREAM_CODEC,
            NeoforgeClientNetworkHandler::handleRollItemPacket
        );
    }
}
