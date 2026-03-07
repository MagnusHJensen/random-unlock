package dk.magnusjensen.randomunlock.mixin;

import dk.magnusjensen.randomunlock.Constants;
import dk.magnusjensen.randomunlock.data.PlayerAttachment;
import dk.magnusjensen.randomunlock.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuMixin extends RecipeBookMenu<SingleRecipeInput, AbstractCookingRecipe> {

    @Shadow
    @Final
    protected Level level;

    @Shadow
    @Final
    private RecipeType<? extends AbstractCookingRecipe> recipeType;

    @Shadow
    public abstract int getResultSlotIndex();

    public AbstractFurnaceMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "canSmelt", at = @At("HEAD"), cancellable = true)
    private void canSmelt(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        var recipe = this.level.getRecipeManager().getRecipeFor(this.recipeType, new SingleRecipeInput(stack), this.level);
        if (recipe.isEmpty()) {
            return;
        }

        var slot = this.getSlot(this.getResultSlotIndex());
        if (!(slot instanceof FurnaceResultSlot rSlot)) {
            return;
        }

        var resultItem = recipe.get().value().getResultItem(this.level.registryAccess());
        var itemId = BuiltInRegistries.ITEM.getKey(resultItem.getItem());
        var data = Services.ATTACHMENT.<PlayerAttachment>getPlayerAttachment(rSlot.player, PlayerAttachment.ID);
        if (!data.isUnlocked(itemId)) {
            Constants.LOG.debug("Blocking player {} from smelting item {}, because it is not unlocked.",  rSlot.player.getName().getString(), itemId);
            rSlot.player.displayClientMessage(Component.translatable(resultItem.getDescriptionId()).append(" has not been unlocked yet."), true);
            cir.setReturnValue(false);
        }
    }
}
