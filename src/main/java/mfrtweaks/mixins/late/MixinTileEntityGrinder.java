package mfrtweaks.mixins.late;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import mfrtweaks.grinder.GrinderKiller;
import powercrystals.minefactoryreloaded.tile.machine.TileEntityGrinder;

/** Grinder kills count as player kills (player-only drops, experience, optional looting). */
@Mixin(value = TileEntityGrinder.class, remap = false)
public abstract class MixinTileEntityGrinder {

    @Redirect(
        method = "damageEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            remap = true))
    private boolean mfrtweaks$killAsPlayer(EntityLivingBase target, DamageSource source, float amount) {
        // The Slaughterhouse overrides damageEntity, so this only runs for the Grinder.
        return GrinderKiller.kill((TileEntityGrinder) (Object) this, target, source, amount);
    }
}
