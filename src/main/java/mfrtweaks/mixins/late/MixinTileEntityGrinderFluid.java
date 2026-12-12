package mfrtweaks.mixins.late;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import mfrtweaks.compat.XpFluids;
import powercrystals.minefactoryreloaded.tile.machine.TileEntityGrinder;

/** The Grinder's tank is locked to its output fluid; follow the configured experience fluid. */
@Mixin(value = TileEntityGrinder.class, remap = false)
public abstract class MixinTileEntityGrinderFluid {

    @Redirect(
        method = "<init>(Lpowercrystals/minefactoryreloaded/setup/Machine;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fluids/FluidRegistry;getFluid(Ljava/lang/String;)Lnet/minecraftforge/fluids/Fluid;"))
    private Fluid mfrtweaks$lockFluid(String name) {
        Fluid out = XpFluids.outputFluid();
        // only the Grinder itself; subclasses such as the Slaughterhouse keep their own fluid
        if (out != null && "mobessence".equals(name) && ((Object) this).getClass() == TileEntityGrinder.class) return out;
        return FluidRegistry.getFluid(name);
    }
}
