package mfrtweaks.compat;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.mojang.authlib.GameProfile;

import powercrystals.minefactoryreloaded.api.IFactoryPlantable;
import powercrystals.minefactoryreloaded.api.ReplacementBlock;

/**
 * Plants a seed by using it on the farmland below, as a player would, for seeds whose own right-click code sets up
 * more than a block (a tile entity, NBT carried over from the item, a converted soil). The Planter still removes the
 * seed from its inventory; the item is used on a copy, so it is consumed once.
 */
public class PlantableByItemUse implements IFactoryPlantable {

    private static final GameProfile PROFILE = new GameProfile(
        UUID.fromString("2c6b7e91-4f3a-4d0e-a8c5-91b7d2e4f60a"), "[MFR Planter]");

    private final Item seed;
    private final Block crop;

    public PlantableByItemUse(Item seed, Block crop) {
        this.seed = seed;
        this.crop = crop;
    }

    @Override
    public Item getSeed() {
        return seed;
    }

    @Override
    public boolean canBePlanted(ItemStack stack, boolean forFermenting) {
        return stack != null && stack.getItem() == seed;
    }

    @Override
    public boolean canBePlantedHere(World world, int x, int y, int z, ItemStack stack) {
        return world.isAirBlock(x, y, z) && world.getBlock(x, y - 1, z) instanceof BlockFarmland;
    }

    @Override
    public ReplacementBlock getPlantedBlock(World world, int x, int y, int z, ItemStack stack) {
        return new ReplacementBlock(crop) {

            @Override
            public boolean replaceBlock(World w, int px, int py, int pz, ItemStack s) {
                if (!(w instanceof WorldServer) || s == null) return false;
                FakePlayer player = FakePlayerFactory.get((WorldServer) w, PROFILE);
                ItemStack one = s.copy();
                one.stackSize = 1;
                return one.getItem().onItemUse(one, player, w, px, py - 1, pz, 1, 0.5F, 1F, 0.5F)
                    && w.getBlock(px, py, pz) == crop;
            }
        };
    }

    @Override
    public void prePlant(World world, int x, int y, int z, ItemStack stack) {}

    @Override
    public void postPlant(World world, int x, int y, int z, ItemStack stack) {}
}
