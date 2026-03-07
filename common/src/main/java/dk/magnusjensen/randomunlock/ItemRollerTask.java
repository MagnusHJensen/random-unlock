package dk.magnusjensen.randomunlock;

import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.network.RollItemPacket;
import dk.magnusjensen.randomunlock.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ItemRollerTask implements Runnable {

    private final ServerPlayer player;
    private final ResourceLocation itemRollingFor;

    public ItemRollerTask(ServerPlayer player, ResourceLocation itemRollingFor) {
        this.player = player;
        this.itemRollingFor = itemRollingFor;
    }

    @Override
    public void run() {
        var data = Services.ATTACHMENT.<PlayerAttachment>getPlayerAttachment(player, PlayerAttachment.ID);

        var unlockedItems = data.getUnlockedItems();

        var totalCount = BuiltInRegistries.ITEM.asLookup().listElementIds().count();
        if (unlockedItems.size() >= totalCount) {
            Constants.LOG.debug("Player {} has unlocked all items, skipping item roll.", player.getName().getString());
            // All items are unlocked, do nothing.
            return;
        }

        Holder.Reference<Item> itemToUnlock = null;
        while (itemToUnlock == null || unlockedItems.contains(itemToUnlock)) {
            var randomItem = BuiltInRegistries.ITEM.getRandom(RandomSource.create());
            if (randomItem.isPresent() &&
                !(randomItem.get().value() instanceof SpawnEggItem)) {
                // Don't allow spawn eggs.
                itemToUnlock = randomItem.get();
            }
        }


        Services.NETWORK.sendToPlayer(player, new RollItemPacket(itemToUnlock.key().location(), 5)); // TODO: Always 5? remove from packet if that is the case
        var scheduler = Executors.newSingleThreadScheduledExecutor();
        Holder.Reference<Item> finalItemToUnlock = itemToUnlock;
        Item finalItemRollingFor = BuiltInRegistries.ITEM.get(itemRollingFor);
        scheduler.schedule(() -> {
            Constants.LOG.info("Player {} unlocked item {}, with a roll for {}.", player.getName().getString(), finalItemToUnlock.key().location(), itemRollingFor);
            data.unlockItem(finalItemToUnlock.key().location(), itemRollingFor);
            Services.ATTACHMENT.setPlayerAttachmentSync(player, data, PlayerAttachment.ID);
            player.sendSystemMessage(Component.literal("You unlocked ").append(Component.translatable(finalItemToUnlock.value().getDescriptionId())).append(Component.literal(" by picking up ")).append(Component.translatable(finalItemRollingFor.getDescriptionId())).append(Component.literal("!")).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
            scheduler.shutdown();
        }, 5, TimeUnit.SECONDS);
    }
}
