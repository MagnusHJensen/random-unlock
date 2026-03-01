package dk.magnusjensen.randomunlock.mixin;

import dk.magnusjensen.randomunlock.EventHandler;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {


    @Inject(method = "playerTouch", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"), cancellable = true)
    public void playerTouch(Player player, CallbackInfo ci) {
        var canPickup = EventHandler.onPlayerPickupItem(player, (ItemEntity) (Object) this);
        if (!canPickup) {
            ci.cancel();
        }
    }
}
