package mfrtweaks.compat;

import java.util.function.IntFunction;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import powercrystals.minefactoryreloaded.api.IFactoryPlantable;
import powercrystals.minefactoryreloaded.api.ReplacementBlock;

/**
 * For seeds that place their crop with their own right-click code instead of IPlantable: the Planter puts the crop
 * (chosen by the item's metadata) on the same soils the item itself accepts.
 */
public class SoilPlantable implements IFactoryPlantable {

    private final Item seed;
    private final IntFunction<Block> cropForMeta;
    private final Predicate<Block> soil;
    private final boolean keepItemMeta;

    public SoilPlantable(Item seed, IntFunction<Block> cropForMeta, Predicate<Block> soil) {
        this(seed, cropForMeta, soil, false);
    }

    /** @param keepItemMeta place the block with the item's metadata (sub-typed plants) instead of 0 */
    public SoilPlantable(Item seed, IntFunction<Block> cropForMeta, Predicate<Block> soil, boolean keepItemMeta) {
        this.seed = seed;
        this.cropForMeta = cropForMeta;
        this.soil = soil;
        this.keepItemMeta = keepItemMeta;
    }

    @Override
    public Item getSeed() {
        return seed;
    }

    @Override
    public boolean canBePlanted(ItemStack stack, boolean forFermenting) {
        return stack != null && cropForMeta.apply(stack.getItemDamage()) != null;
    }

    @Override
    public ReplacementBlock getPlantedBlock(World world, int x, int y, int z, ItemStack stack) {
        Block crop = cropForMeta.apply(stack.getItemDamage());
        return crop == null ? null : new ReplacementBlock(crop).setMeta(keepItemMeta ? stack.getItemDamage() : 0);
    }

    @Override
    public boolean canBePlantedHere(World world, int x, int y, int z, ItemStack stack) {
        return world.isAirBlock(x, y, z) && canBePlanted(stack, false) && soil.test(world.getBlock(x, y - 1, z));
    }

    @Override
    public void prePlant(World world, int x, int y, int z, ItemStack stack) {}

    @Override
    public void postPlant(World world, int x, int y, int z, ItemStack stack) {}
}
