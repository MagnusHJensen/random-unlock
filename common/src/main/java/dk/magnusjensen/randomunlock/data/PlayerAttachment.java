package dk.magnusjensen.randomunlock.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dk.magnusjensen.randomunlock.Utils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

public class PlayerAttachment {

    public static final ResourceLocation ID = Utils.modLoc("player_data");

    // Server saving serializing/deserializing CODECS
    public static final MapCodec<PlayerAttachment> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC).fieldOf("unlocked_items").forGetter(attachment -> attachment.unlockedItems),
        Codec.list(ResourceLocation.CODEC).fieldOf("rolled_items").forGetter(attachment -> new ArrayList<>(attachment.rolledItems))
    ).apply(instance, PlayerAttachment::new));
    public static final Codec<PlayerAttachment> CODEC = MAP_CODEC.codec();

    // Server <-> Client syncing CODECS
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerAttachment> SYNC_CODEC = StreamCodec.composite(
        ByteBufCodecs.map(value -> new HashMap<>(), ResourceLocation.STREAM_CODEC, ResourceLocation.STREAM_CODEC), playerAttachment -> playerAttachment.unlockedItems,
        ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), playerAttachment -> new ArrayList<>(playerAttachment.rolledItems),
        PlayerAttachment::new
    );

    // unlockedItems is a map of items that the player has unlocked (key) and what item was rolled to unlock it (value).
    private final Map<ResourceLocation, ResourceLocation> unlockedItems;
    // rolledItems is a set of items that the player has picked up and rolled for.
    private final Set<ResourceLocation> rolledItems;


    public PlayerAttachment() {
        this.unlockedItems = new HashMap<>();
        this.rolledItems = new HashSet<>();
    }

    public PlayerAttachment(Map<ResourceLocation, ResourceLocation> unlockedItems, List<ResourceLocation> rolledItems) {
        this.unlockedItems = new HashMap<>(unlockedItems);
        this.rolledItems = new HashSet<>(rolledItems);
    }

    public boolean canRoll(ResourceLocation itemId) {
        return !rolledItems.contains(itemId);
    }

    public boolean isUnlocked(ResourceLocation itemId) {
        return unlockedItems.containsKey(itemId);
    }

    public void unlockItem(ResourceLocation unlockedItemId, ResourceLocation rolledItemId) {
        unlockedItems.put(unlockedItemId, rolledItemId);
    }

    public void addRolledItem(ResourceLocation itemId) {
        rolledItems.add(itemId);
    }

    // Returns a list of all unlocked items, that we can use to roll for an item that is not already unlocked.
    public List<ResourceLocation> getUnlockedItems() {
        return new ArrayList<>(unlockedItems.keySet());
    }
}
