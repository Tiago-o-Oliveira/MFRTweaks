package mfrtweaks.compat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.oredict.OreDictionary;

import mfrtweaks.MFRTweaks;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableIGrowable;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableTreeLeaves;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableWood;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableCropPlant;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableSapling;

/**
 * Fills the gaps MFR and other mods leave: any log, leaf, sapling, crop or seed from any mod that nothing has
 * registered with MFR yet. Detection is by vanilla base class or ore dictionary name, so no target mod is needed at
 * compile time or at run time.
 */
public final class GenericFarmables {

    private static Set<String> blacklist;

    private GenericFarmables() {}

    public static void register(Report report) {
        blacklist = new HashSet<>(Arrays.asList(ModConfig.autoBlacklist));

        Set<Block> logs = new LinkedHashSet<>(), leaves = new LinkedHashSet<>(), saplings = new LinkedHashSet<>(),
            crops = new LinkedHashSet<>();
        for (Object o : Block.blockRegistry) {
            Block b = (Block) o;
            if (b == null || b == Blocks.air) continue;
            if (b instanceof BlockLog) logs.add(b);
            else if (b instanceof BlockLeaves) leaves.add(b);
            else if (b instanceof BlockSapling) saplings.add(b);
            else if (b instanceof BlockCrops) crops.add(b);
        }
        addOreBlocks("logWood", logs);
        addOreBlocks("treeLeaves", leaves);
        addOreBlocks("treeSapling", saplings);

        if (ModConfig.autoLogs) for (Block b : logs) {
            if (skip(b) || hasTile(b)) continue;
            MFRRegistry.registerHarvestable(new HarvestableWood(b));
            report.add("Harvester: logs", Report.name(b));
        }
        if (ModConfig.autoLeaves) for (Block b : leaves) {
            // berry bushes are often leaf-like; they must never be cut as tree leaves
            if (skip(b) || hasTile(b) || b instanceof IPlantable) continue;
            MFRRegistry.registerHarvestable(new HarvestableTreeLeaves(b));
            report.add("Harvester: leaves", Report.name(b));
        }
        if (ModConfig.autoSaplings) for (Block b : saplings) {
            if (blacklisted(b)) continue;
            Item item = Item.getItemFromBlock(b);
            if (item != null && !MFRRegistry.getPlantables().containsKey(item) && !blacklisted(item)) {
                MFRRegistry.registerPlantable(new PlantableSapling(item, b));
                report.add("Planter: saplings", Report.name(item));
            }
            if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
                MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
                report.add("Fertilizer: saplings", Report.name(b));
            }
        }
        if (ModConfig.autoCrops) for (Block b : crops) {
            if (blacklisted(b)) continue;
            if (!MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableRipeCrop(b));
                report.add("Harvester: crops", Report.name(b));
            }
            if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
                MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
                report.add("Fertilizer: crops", Report.name(b));
            }
        }
        if (ModConfig.autoSeeds) registerSeeds(report);
    }

    private static void registerSeeds(Report report) {
        for (Object o : Item.itemRegistry) {
            Item item = (Item) o;
            if (!(item instanceof IPlantable) || item instanceof ItemBlock) continue;
            if (MFRRegistry.getPlantables().containsKey(item) || blacklisted(item)) continue;
            Block plant;
            try {
                plant = ((IPlantable) item).getPlant(null, 0, 0, 0);
            } catch (Throwable t) {
                continue; // needs a real world; leave it alone
            }
            if (!(plant instanceof BlockCrops) || blacklisted(plant)) continue;
            MFRRegistry.registerPlantable(new PlantableCropPlant(item, plant));
            report.add("Planter: seeds", Report.name(item) + " -> " + Report.name(plant));
        }
    }

    private static void addOreBlocks(String ore, Set<Block> into) {
        for (ItemStack s : OreDictionary.getOres(ore)) {
            if (s == null || s.getItem() == null) continue;
            Block b = Block.getBlockFromItem(s.getItem());
            if (b != null && b != Blocks.air) into.add(b);
        }
    }

    /** Already handled by MFR or another mod, or blacklisted. */
    private static boolean skip(Block b) {
        return MFRRegistry.getHarvestables().containsKey(b) || blacklisted(b);
    }

    private static boolean hasTile(Block b) {
        try {
            return b.hasTileEntity(0);
        } catch (Throwable t) {
            return true;
        }
    }

    static boolean blacklisted(Block b) {
        return blacklist != null && blacklist.contains(Report.name(b));
    }

    static boolean blacklisted(Item i) {
        return blacklist != null && blacklist.contains(Report.name(i));
    }

    static void log(String msg) {
        MFRTweaks.LOG.debug(msg);
    }
}
