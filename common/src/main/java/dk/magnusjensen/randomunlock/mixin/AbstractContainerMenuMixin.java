package dk.magnusjensen.randomunlock.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

    @Shadow
    public abstract ItemStack getCarried();

    @Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
    private void doClick(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (!((Object)this instanceof AbstractFurnaceMenu menu)) {
            return;
        }

        if (slotId != 0) {
            return; // we only care about input slot
        }

        var currentItemStack = this.getCarried();

        if (currentItemStack.is(Items.AIR)) {
            return;
        }

        var canSmelt = menu.canSmelt(currentItemStack);
        if (!canSmelt) {
            // We called the mixin-ed canSmelt method, which handles sending the message
            ci.cancel();
        }
    }
}
