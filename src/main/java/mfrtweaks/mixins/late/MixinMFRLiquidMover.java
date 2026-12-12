package mfrtweaks.mixins.late;

import net.minecraft.entity.item.EntityXPOrb;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cofh.core.util.fluid.FluidTankAdv;
import mfrtweaks.compat.XpFluids;
import powercrystals.minefactoryreloaded.core.MFRLiquidMover;

/** Grinder and Sewer: turn experience orbs into the configured experience fluid instead of mob essence. */
@Mixin(value = MFRLiquidMover.class, remap = false)
public abstract class MixinMFRLiquidMover {

    @Inject(method = "fillTankWithXP", at = @At("HEAD"), cancellable = true)
    private static void mfrtweaks$xpOutput(FluidTankAdv tank, EntityXPOrb orb, CallbackInfoReturnable<Integer> cir) {
        Fluid out = XpFluids.outputFluid();
        if (out == null) return;
        float rate = XpFluids.outputRate();
        int perPoint = Math.max(1, (int) rate);
        // tank still holds mob essence (or another fluid): leave it to MFR so nothing is lost
        if (tank.fill(new FluidStack(out, perPoint), false) < perPoint) return;
        int maxXP = (int) (tank.getSpace() / rate);
        int found = Math.min(orb.xpValue, maxXP);
        if (found <= 0) {
            cir.setReturnValue(0);
            return;
        }
        orb.xpValue -= found;
        if (orb.xpValue <= 0) orb.setDead();
        int amount = (int) (found * rate);
        tank.fill(new FluidStack(out, amount), true);
        cir.setReturnValue(amount);
    }
}
