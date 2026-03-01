package dk.magnusjensen.randomunlock.platform;

import dk.magnusjensen.randomunlock.Constants;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.network.SyncAttachmentDataS2C;
import dk.magnusjensen.randomunlock.platform.services.IAttachmentHelper;
import dk.magnusjensen.randomunlock.registry.NeoforgeAttachmentRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoforgeAttachmentHelper implements IAttachmentHelper {
    @Override
    public <T> T getPlayerAttachment(Player player, ResourceLocation id) {
        AttachmentType<T> attachmentType = NeoforgeAttachmentRegistry.findById(id);
        return player.getData(attachmentType);
    }

    @Override
    public <T> void setPlayerAttachment(ServerPlayer player, T attachment, ResourceLocation id) {
        AttachmentType<T> attachmentType = NeoforgeAttachmentRegistry.findById(id);

        if (attachmentType == null) {
            Constants.LOG.error("No attachment found for {}", attachment.getClass());
            return;
        }

        player.setData(attachmentType, attachment);
    }

    @Override
    public <T> void setPlayerAttachmentSync(ServerPlayer player, T attachment, ResourceLocation id) {
        this.setPlayerAttachment(player, attachment, id);

        if (attachment instanceof PlayerAttachment playerDataAttachment) {
            // Send packet
            PacketDistributor.sendToPlayer(player, new SyncAttachmentDataS2C(playerDataAttachment));
        }
    }
}
