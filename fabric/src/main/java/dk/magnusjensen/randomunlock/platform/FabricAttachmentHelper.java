package dk.magnusjensen.randomunlock.platform;

import dk.magnusjensen.randomunlock.platform.services.IAttachmentHelper;
import dk.magnusjensen.randomunlock.registry.FabricAttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class FabricAttachmentHelper implements IAttachmentHelper {
    @Override
    public <T> T getPlayerAttachment(Player player, ResourceLocation id) {
        var attachmentType = FabricAttachmentRegistry.<T>findById(id);
        return player.getAttachedOrCreate(attachmentType);
    }

    @Override
    public <T> void setPlayerAttachment(ServerPlayer player, T attachment, ResourceLocation id) {
        AttachmentType<T> attachmentType = FabricAttachmentRegistry.findById(id);

        player.setAttached(attachmentType, attachment);
    }

    @Override
    public <T> void setPlayerAttachmentSync(ServerPlayer player, T attachment, ResourceLocation id) {
        this.setPlayerAttachment(player, attachment, id);
    }
}
