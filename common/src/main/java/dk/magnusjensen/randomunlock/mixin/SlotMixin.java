package dk.magnusjensen.randomunlock.mixin;

import dk.magnusjensen.randomunlock.Constants;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    @Final
    public Container container;

    // Handles blocking picking up the item in a result slot for crafting table menu.
    @Inject(method = "mayPickup", at = @At(value= "HEAD"), cancellable = true)
    private void mayPickup(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ResultSlot)) {
            return;
        }

        var data = Services.ATTACHMENT.<PlayerAttachment>getPlayerAttachment(player, PlayerAttachment.ID);
        var itemId = BuiltInRegistries.ITEM.getKey(getItem().getItem());
        if (!data.isUnlocked(itemId)) {
            Constants.LOG.debug("Blocking player {} from picking up item {}, because it is not unlocked.", player.getName().getString(), itemId);
            player.displayClientMessage(Component.translatable(getItem().getDescriptionId()).append(Component.literal(" has not been unlocked yet.")), true);
            cir.setReturnValue(false);
        }
    }
}
