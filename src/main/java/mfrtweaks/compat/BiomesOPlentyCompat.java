package mfrtweaks.compat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableIGrowable;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableStandard;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableTreeLeaves;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableWood;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableSapling;

/**
 * Biomes O' Plenty (1.7.10, 2.1.0) has no MFR support of its own. Its logs and most leaves do not extend the vanilla
 * classes, so the generic pass would miss them. Blocks are looked up by registry name; nothing here needs BoP classes.
 */
public final class BiomesOPlentyCompat {

    private static final String MOD = "BiomesOPlenty";

    private BiomesOPlentyCompat() {}

    public static void register(Report report) {
        for (String n : new String[] { "logs1", "logs2", "logs3", "logs4" }) {
            Block b = block(n);
            if (b != null && !MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableWood(b));
                report.add("Biomes O' Plenty", "log " + Report.name(b));
            }
            // lets the Fruit Picker walk BoP trees looking for persimmons
            if (b != null && !MFRRegistry.getFruitLogBlocks().contains(b)) MFRRegistry.registerFruitLogBlock(b);
        }
        for (String n : new String[] { "leaves1", "leaves2", "leaves3", "leaves4", "colorizedLeaves1",
            "colorizedLeaves2", "petals", "appleLeaves", "persimmonLeaves" }) {
            Block b = block(n);
            if (b != null && !MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableTreeLeaves(b));
                report.add("Biomes O' Plenty", "leaves " + Report.name(b));
            }
        }
        for (String n : new String[] { "saplings", "colorizedSaplings" }) {
            Block b = block(n);
            if (b == null) continue;
            Item item = Item.getItemFromBlock(b);
            if (item != null && !MFRRegistry.getPlantables().containsKey(item)) {
                MFRRegistry.registerPlantable(new PlantableSapling(item, b));
                report.add("Biomes O' Plenty", "sapling " + Report.name(item));
            }
            if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
                MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
            }
        }
        Block bamboo = block("bamboo");
        if (bamboo != null && !MFRRegistry.getHarvestables().containsKey(bamboo)) {
            // like sugar cane: cut everything above the bottom block
            MFRRegistry.registerHarvestable(new HarvestableStandard(bamboo, HarvestType.LeaveBottom));
            report.add("Biomes O' Plenty", "bamboo " + Report.name(bamboo));
        }

        // Apple and persimmon leaves ripen in the low two metadata bits; at 3 the fruit is ready. Picking keeps the
        // leaf and its decay bits and only resets the ripeness.
        Block apple = block("appleLeaves");
        if (apple != null && !MFRRegistry.getFruits().containsKey(apple)) {
            MFRRegistry.registerFruit(new PickedPlant(apple, 3, 3, 0, true, (r, m) -> one(new ItemStack(Items.apple))));
            report.add("Biomes O' Plenty", "fruit " + Report.name(apple));
        }
        Block persimmon = block("persimmonLeaves");
        Item food = GameRegistry.findItem(MOD, "food");
        if (persimmon != null && food != null && !MFRRegistry.getFruits().containsKey(persimmon)) {
            MFRRegistry.registerFruit(new PickedPlant(persimmon, 3, 3, 0, true, (r, m) -> one(new ItemStack(food, 1, 8))));
            report.add("Biomes O' Plenty", "fruit " + Report.name(persimmon));
        }
    }

    static List<ItemStack> one(ItemStack s) {
        List<ItemStack> l = new ArrayList<>();
        l.add(s);
        return l;
    }

    private static Block block(String name) {
        Block b = GameRegistry.findBlock(MOD, name);
        return b == null || GenericFarmables.blacklisted(b) ? null : b;
    }
}
