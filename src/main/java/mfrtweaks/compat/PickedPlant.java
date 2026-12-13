package mfrtweaks.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.api.IFactoryFruit;
import powercrystals.minefactoryreloaded.api.IFactoryHarvestable;
import powercrystals.minefactoryreloaded.api.ReplacementBlock;

/**
 * A plant whose produce is picked rather than broken (sweet berry bushes, glow berry vines, fruiting leaves): ripe
 * at one metadata, picking drops the produce and resets the metadata. Usable by both the Fruit Picker and, where
 * {@code harvester} is set, the Harvester; the plant itself is never broken.
 */
public class PickedPlant implements IFactoryFruit, IFactoryHarvestable {

    public interface Produce {

        List<ItemStack> roll(Random rand, int meta);
    }

    private final Block block;
    private final int ripeMask, ripeValue, resetMeta;
    private final boolean keepOtherBits;
    private final Produce produce;

    /**
     * @param ripeMask      metadata bits that hold the ripeness
     * @param ripeValue     value of those bits when ripe
     * @param resetMeta     value of those bits after picking
     * @param keepOtherBits keep the metadata bits outside ripeMask (e.g. leaf decay flags)
     */
    public PickedPlant(Block block, int ripeMask, int ripeValue, int resetMeta, boolean keepOtherBits, Produce produce) {
        this.block = block;
        this.ripeMask = ripeMask;
        this.ripeValue = ripeValue;
        this.resetMeta = resetMeta;
        this.keepOtherBits = keepOtherBits;
        this.produce = produce;
    }

    private boolean ripe(World world, int x, int y, int z) {
        return world.getBlock(x, y, z) == block && (world.getBlockMetadata(x, y, z) & ripeMask) == ripeValue;
    }

    private int pickedMeta(int meta) {
        return keepOtherBits ? (meta & ~ripeMask) | resetMeta : resetMeta;
    }

    private List<ItemStack> roll(World world, Random rand, int x, int y, int z) {
        List<ItemStack> l = produce.roll(rand == null ? world.rand : rand, world.getBlockMetadata(x, y, z));
        return l == null ? new ArrayList<ItemStack>() : l;
    }

    @Override
    public Block getPlant() {
        return block;
    }

    // ---- Fruit Picker ----
    @Override
    public boolean canBePicked(World world, int x, int y, int z) {
        return ripe(world, x, y, z);
    }

    @Override
    public ReplacementBlock getReplacementBlock(World world, int x, int y, int z) {
        return new MetaReplacement(block, pickedMeta(world.getBlockMetadata(x, y, z)));
    }

    @Override
    public List<ItemStack> getDrops(World world, Random rand, int x, int y, int z) {
        return roll(world, rand, x, y, z);
    }

    @Override
    public void prePick(World world, int x, int y, int z) {}

    @Override
    public void postPick(World world, int x, int y, int z) {}

    // ---- Harvester ----
    @Override
    public HarvestType getHarvestType() {
        return HarvestType.Normal;
    }

    @Override
    public boolean breakBlock() {
        return false;
    }

    @Override
    public boolean canBeHarvested(World world, Map<String, Boolean> settings, int x, int y, int z) {
        return ripe(world, x, y, z);
    }

    @Override
    public List<ItemStack> getDrops(World world, Random rand, Map<String, Boolean> settings, int x, int y, int z) {
        return roll(world, rand, x, y, z);
    }

    @Override
    public void preHarvest(World world, int x, int y, int z) {}

    @Override
    public void postHarvest(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) == block)
            world.setBlockMetadataWithNotify(x, y, z, pickedMeta(world.getBlockMetadata(x, y, z)), 3);
    }
}
