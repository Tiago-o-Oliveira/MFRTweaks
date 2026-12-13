package mfrtweaks.compat;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import powercrystals.minefactoryreloaded.api.ReplacementBlock;

/**
 * "Replaces" a picked fruit by only changing the metadata, the way the plant's own right-click harvest does. Keeps
 * the block (and any tile entity) in place instead of setting it again.
 */
public class MetaReplacement extends ReplacementBlock {

    private final Block block;
    private final int meta;

    public MetaReplacement(Block block, int meta) {
        super(block);
        this.block = block;
        this.meta = meta;
        setMeta(meta);
    }

    @Override
    public boolean replaceBlock(World world, int x, int y, int z, ItemStack stack) {
        if (world.getBlock(x, y, z) != block) return false;
        world.setBlockMetadataWithNotify(x, y, z, meta, 3);
        return true;
    }
}
