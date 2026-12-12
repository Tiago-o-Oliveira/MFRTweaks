package mfrtweaks.mixins.late;

import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cofh.core.util.fluid.FluidTankAdv;
import mfrtweaks.compat.XpFluids;
import powercrystals.minefactoryreloaded.tile.base.TileEntityFactoryInventory;

/**
 * Lets every MFR machine with a mob essence tank (Auto-Enchanter, Auto-Spawner, Auto-Anvil, Auto-Disenchanter,
 * Block Smasher) be filled with other mods' experience fluids, converted by experience value.
 */
@Mixin(value = TileEntityFactoryInventory.class, remap = false)
public abstract class MixinTileEntityFactoryInventory {

    @Inject(method = "fill(Lnet/minecraftforge/fluids/FluidStack;Z)I", at = @At("HEAD"), cancellable = true)
    private void mfrtweaks$fillXp(FluidStack resource, boolean doFill, CallbackInfoReturnable<Integer> cir) {
        if (resource == null || resource.getFluid() == XpFluids.essence()) return;
        FluidTankAdv[] tanks = ((TileEntityFactoryInventory) (Object) this).getTanks();
        if (tanks == null) return;
        for (FluidTankAdv tank : tanks) {
            int used = XpFluids.fillConverted(tank, resource, doFill);
            if (used < 0) return; // not an experience fluid: MFR handles it
            if (used > 0) {
                cir.setReturnValue(used);
                return;
            }
        }
    }
}
