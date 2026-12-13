package mfrtweaks.mixins.late;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mfrtweaks.compat.SoulVials;
import powercrystals.minefactoryreloaded.gui.slot.SlotAcceptReusableSafariNet;

/** Lets a filled soul vial be placed in the Auto-Spawner's slot by hand. */
@Mixin(value = SlotAcceptReusableSafariNet.class, remap = false)
public abstract class MixinSlotReusableSafariNet {

    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true, remap = true)
    private void mfrtweaks$acceptVial(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (SoulVials.isFilledVial(stack)) cir.setReturnValue(true);
    }
}
