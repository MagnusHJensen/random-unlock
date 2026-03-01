package dk.magnusjensen.randomunlock;

import dk.magnusjensen.randomunlock.network.FabricNetwork;
import dk.magnusjensen.randomunlock.registry.FabricAttachmentRegistry;
import net.fabricmc.api.ModInitializer;

public class RandomUnlockMod implements ModInitializer {
    
    @Override
    public void onInitialize() {

        CommonClass.init();

        FabricAttachmentRegistry.register();
        FabricNetwork.register();
    }
}
