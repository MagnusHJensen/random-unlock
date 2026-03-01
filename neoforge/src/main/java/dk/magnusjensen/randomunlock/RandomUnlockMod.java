package dk.magnusjensen.randomunlock;


import dk.magnusjensen.randomunlock.registry.NeoforgeAttachmentRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

@Mod(Constants.MOD_ID)
@EventBusSubscriber(modid = Constants.MOD_ID)
public class RandomUnlockMod {

    public RandomUnlockMod(IEventBus eventBus) {
        CommonClass.init();

        NeoforgeAttachmentRegistry.ATTACHMENT_TYPES.register(eventBus);
    }

    @SubscribeEvent
    public static void onPlayerPickupItem(ItemEntityPickupEvent.Pre event) {
        var canPickup = EventHandler.onPlayerPickupItem(event.getPlayer(), event.getItemEntity());
        if (!canPickup) {
            event.setCanPickup(TriState.FALSE);
        }
    }

}