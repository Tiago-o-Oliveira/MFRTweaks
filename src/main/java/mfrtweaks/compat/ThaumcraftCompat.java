package mfrtweaks.compat;

import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.api.IFactoryHarvestable;

/**
 * MFR already covers Thaumcraft's trees, plants, mana beans, pech and golems, and its bosses carry boss bars (so the
 * boss blacklists catch them). The one gap: MFR harvests blockCustomPlant metadata above 1, which includes Ethereal
 * Blooms (metadata 4), the plant players place to clean taint.
 */
public final class ThaumcraftCompat {

    private static final int ETHEREAL_BLOOM = 4;

    private ThaumcraftCompat() {}

    public static void register(Report report) {
        if (!ModConfig.thaumcraftProtectEtherealBloom) return;
        Block plant = GameRegistry.findBlock("Thaumcraft", "blockCustomPlant");
        IFactoryHarvestable mfr = plant == null ? null : MFRRegistry.getHarvestables().get(plant);
        if (mfr == null) return;
        MFRRegistry.registerHarvestable(new SkipMeta(mfr, ETHEREAL_BLOOM));
        report.add("Thaumcraft", "Harvester leaves Ethereal Blooms alone");
    }

    /** Wraps MFR's handler and refuses one metadata value. */
    static final class SkipMeta implements IFactoryHarvestable {

        private final IFactoryHarvestable inner;
        private final int meta;

        SkipMeta(IFactoryHarvestable inner, int meta) {
            this.inner = inner;
            this.meta = meta;
        }

        @Override
        public Block getPlant() {
            return inner.getPlant();
        }

        @Override
        public HarvestType getHarvestType() {
            return inner.getHarvestType();
        }

        @Override
        public boolean breakBlock() {
            return inner.breakBlock();
        }

        @Override
        public boolean canBeHarvested(World world, Map<String, Boolean> settings, int x, int y, int z) {
            return world.getBlockMetadata(x, y, z) != meta && inner.canBeHarvested(world, settings, x, y, z);
        }

        @Override
        public List<ItemStack> getDrops(World world, Random rand, Map<String, Boolean> settings, int x, int y, int z) {
            return inner.getDrops(world, rand, settings, x, y, z);
        }

        @Override
        public void preHarvest(World world, int x, int y, int z) {
            inner.preHarvest(world, x, y, z);
        }

        @Override
        public void postHarvest(World world, int x, int y, int z) {
            inner.postHarvest(world, x, y, z);
        }
    }
}
