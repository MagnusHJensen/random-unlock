package dk.magnusjensen.randomunlock.registry;

import dk.magnusjensen.randomunlock.Constants;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class NeoforgeAttachmentRegistry {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MOD_ID);

    public static final Supplier<AttachmentType<PlayerAttachment>> PLAYER_DATA = ATTACHMENT_TYPES.register("player_data",
        () -> AttachmentType.builder(PlayerAttachment::new).serialize(PlayerAttachment.CODEC).build());


    public static <T> AttachmentType<T> findById(ResourceLocation id) {

        return (AttachmentType<T>) NeoForgeRegistries.ATTACHMENT_TYPES.get(id);
    }
}
