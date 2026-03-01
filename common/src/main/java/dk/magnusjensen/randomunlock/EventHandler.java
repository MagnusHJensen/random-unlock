package dk.magnusjensen.randomunlock;

import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public class EventHandler {

    public static boolean onPlayerPickupItem(Player player, ItemEntity itemEntity) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            // Not a server player, do nothing.
            return true;
        }

        var data = Services.ATTACHMENT.<PlayerAttachment>getPlayerAttachment(player, PlayerAttachment.ID);
        var resLoc = BuiltInRegistries.ITEM.getKey(itemEntity.getItem().getItem());



        if (data.canRoll(resLoc)) {
            data.addRolledItem(resLoc);
            Services.ATTACHMENT.setPlayerAttachment(serverPlayer, data, PlayerAttachment.ID);
            player.level().getServer().execute(new ItemRollerTask(serverPlayer, resLoc));

        }

        // true if the item should be picked up, false if it should not.
        return data.isUnlocked(resLoc);
    }
}
