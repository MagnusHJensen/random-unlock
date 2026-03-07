package dk.magnusjensen.randomunlock.client;

import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.network.RollItemPacket;
import dk.magnusjensen.randomunlock.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

public class ClientPacketHandler {
    public static void handleRollItemPacket(RollItemPacket packet) {
        var player = Minecraft.getInstance().level.getPlayerByUUID(Minecraft.getInstance().player.getUUID());
        var data = Services.ATTACHMENT.<PlayerAttachment>getPlayerAttachment(player, PlayerAttachment.ID);
        var unlockedItems = data.getUnlockedItems();
        unlockedItems.add(packet.endItem()); // We add the end item, since we don't allow the pickup/unlock until after 5 seconds

        var unlockableItems = BuiltInRegistries.ITEM.stream()
            .filter(item -> item != Items.AIR)
            .filter(item -> !(item instanceof SpawnEggItem))
            .filter(item -> !unlockedItems.contains(BuiltInRegistries.ITEM.getKey(item)))
            .map(BuiltInRegistries.ITEM::getKey).toList();

        ItemRoller.currentRollData = new ItemRoller.Data(unlockableItems, packet.endItem(), packet.durationInSeconds(), System.currentTimeMillis());
    }
}
