package dk.magnusjensen.randomunlock.platform.services;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public interface IAttachmentHelper {
    <T> T getPlayerAttachment(Player player, ResourceLocation id);
    <T> void setPlayerAttachment(ServerPlayer player, T attachment, ResourceLocation id);

    // Function that is primarily used for NeoForge to sync data attachments if a client field has changed.
    // Fabric just calls the other setPlayerAttachment
    <T> void setPlayerAttachmentSync(ServerPlayer player, T attachment, ResourceLocation id);
}
