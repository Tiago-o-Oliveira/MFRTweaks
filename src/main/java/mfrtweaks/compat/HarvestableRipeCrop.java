package mfrtweaks.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.api.IFactoryHarvestable;

/**
 * A crop that is ripe once it can no longer be grown (IGrowable says no bone meal applies). Stage 0 is never
 * harvested, so a crop that refuses bone meal entirely is not torn out the moment it is planted.
 */
public class HarvestableRipeCrop implements IFactoryHarvestable {

    private final Block block;

    public HarvestableRipeCrop(Block block) {
        this.block = block;
    }

    @Override
    public Block getPlant() {
        return block;
    }

    @Override
    public HarvestType getHarvestType() {
        return HarvestType.Normal;
    }

    @Override
    public boolean breakBlock() {
        return true;
    }

    @Override
    public boolean canBeHarvested(World world, Map<String, Boolean> settings, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta <= 0) return false;
        if (block instanceof IGrowable) return !((IGrowable) block).func_149851_a(world, x, y, z, world.isRemote);
        return meta >= 7;
    }

    @Override
    public List<ItemStack> getDrops(World world, Random rand, Map<String, Boolean> settings, int x, int y, int z) {
        List<ItemStack> drops = block.getDrops(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        return drops == null ? new ArrayList<ItemStack>() : drops;
    }

    @Override
    public void preHarvest(World world, int x, int y, int z) {}

    @Override
    public void postHarvest(World world, int x, int y, int z) {}
}
