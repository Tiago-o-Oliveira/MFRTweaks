package mfrtweaks.mixins.late;

import java.util.Map;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cofh.lib.util.position.BlockPosition;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.api.IFactoryHarvestable;
import powercrystals.minefactoryreloaded.core.IHarvestManager;
import powercrystals.minefactoryreloaded.core.SideOffset;
import powercrystals.minefactoryreloaded.setup.MFRConfig;
import powercrystals.minefactoryreloaded.tile.machine.TileEntityHarvester;

/**
 * Harvester fixes:
 * <ul>
 * <li>gourd search used the X offset for Z, so melons and pumpkins north/south of a stem were missed or the wrong
 * block was checked;</li>
 * <li>a tree cut may spread up to Tree.MaxHorizontal (512 by default) from the trunk, which in a forest walks the
 * whole connected canopy; it is capped per cut;</li>
 * <li>the per-tick search through the queued tree blocks has a budget, so one Harvester cannot stall a tick.</li>
 * </ul>
 */
@Mixin(value = TileEntityHarvester.class, remap = false)
public abstract class MixinTileEntityHarvester {

    @Shadow
    private Map<String, Boolean> _immutableSettings;

    @Unique
    private int mfrtweaks$nodesLeft;
    @Unique
    private boolean mfrtweaks$outOfBudget;

    @Inject(method = "getNextAdjacent", at = @At("HEAD"), cancellable = true)
    private void mfrtweaks$fixGourds(int x, int y, int z, IFactoryHarvestable harvestable,
        CallbackInfoReturnable<BlockPosition> cir) {
        if (!ModConfig.harvesterFixGourds) return;
        World world = ((TileEntity) (Object) this).getWorldObj();
        for (SideOffset side : SideOffset.SIDES) {
            int X = x + side.offsetX, Y = y + side.offsetY, Z = z + side.offsetZ;
            if (world.blockExists(X, Y, Z) && harvestable.canBeHarvested(world, _immutableSettings, X, Y, Z)) {
                cir.setReturnValue(new BlockPosition(X, Y, Z));
                return;
            }
        }
        cir.setReturnValue(null);
    }

    @Redirect(
        method = "getNextTreeSegment",
        at = @At(
            value = "FIELD",
            target = "Lpowercrystals/minefactoryreloaded/setup/MFRConfig;treeSearchMaxHorizontal:Lnet/minecraftforge/common/config/Property;"))
    private Property mfrtweaks$capTreeRadius() {
        Property mfrValue = MFRConfig.treeSearchMaxHorizontal;
        if (!ModConfig.harvesterCapTreeRadius || mfrValue.getInt() <= ModConfig.harvesterTreeRadius) return mfrValue;
        return new Property(mfrValue.getName(), String.valueOf(ModConfig.harvesterTreeRadius), Property.Type.INTEGER);
    }

    @Inject(method = "getNextTreeSegment", at = @At("HEAD"))
    private void mfrtweaks$resetBudget(BlockPosition pos, boolean flipped, CallbackInfoReturnable<BlockPosition> cir) {
        mfrtweaks$nodesLeft = ModConfig.harvesterNodesPerTick;
    }

    /** The loop condition: report "done" once this tick's budget is spent; the search resumes next time. */
    @Redirect(
        method = "getNextTreeSegment",
        at = @At(
            value = "INVOKE",
            target = "Lpowercrystals/minefactoryreloaded/core/IHarvestManager;getIsDone()Z",
            ordinal = 1))
    private boolean mfrtweaks$budget(IHarvestManager manager) {
        if (manager.getIsDone()) return true;
        if (ModConfig.harvesterNodeBudget && --mfrtweaks$nodesLeft < 0) {
            mfrtweaks$outOfBudget = true;
            return true;
        }
        return false;
    }

    /** After a budget stop, try again next tick rather than idling as if nothing was found. */
    @Redirect(
        method = "activateMachine",
        at = @At(value = "INVOKE", target = "Lpowercrystals/minefactoryreloaded/tile/machine/TileEntityHarvester;getIdleTicksMax()I"))
    private int mfrtweaks$shortIdle(TileEntityHarvester self) {
        if (mfrtweaks$outOfBudget) {
            mfrtweaks$outOfBudget = false;
            return 1;
        }
        return self.getIdleTicksMax();
    }
}
