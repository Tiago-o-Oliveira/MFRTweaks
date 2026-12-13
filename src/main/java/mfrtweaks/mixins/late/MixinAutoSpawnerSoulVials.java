package mfrtweaks.mixins.late;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mfrtweaks.compat.SoulVials;
import powercrystals.minefactoryreloaded.tile.machine.TileEntityAutoSpawner;

/** The Auto-Spawner takes a filled Ender IO soul vial like a reusable safari net (automation and its own check). */
@Mixin(value = TileEntityAutoSpawner.class, remap = false)
public abstract class MixinAutoSpawnerSoulVials {

    @Inject(method = "canInsertItem", at = @At("HEAD"), cancellable = true)
    private void mfrtweaks$acceptVial(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
        if (SoulVials.isFilledVial(stack)) cir.setReturnValue(true);
    }
}
