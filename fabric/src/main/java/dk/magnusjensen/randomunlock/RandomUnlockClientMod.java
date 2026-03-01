package dk.magnusjensen.randomunlock;

import dk.magnusjensen.randomunlock.client.ItemRoller;
import dk.magnusjensen.randomunlock.network.FabricClientNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class RandomUnlockClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricClientNetwork.register();
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            ItemRoller.renderItemRoller(guiGraphics);
        });
    }
}
