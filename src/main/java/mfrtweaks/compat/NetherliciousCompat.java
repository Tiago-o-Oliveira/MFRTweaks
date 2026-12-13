package mfrtweaks.compat;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableIGrowable;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableStemPlants;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableCropPlant;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableGourd;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableStandard;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableStemPlant;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableTreeLeaves;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableStandard;

/**
 * Netherlicious (3.2.x) has no MFR support, and its seeds plant through their own right-click code, so the
 * automatic pass cannot find them. Everything is looked up by registry name; soils mirror each item's own rules.
 */
public final class NetherliciousCompat {

    private static final String MOD = "netherlicious";
    private static final String SECTION = "Netherlicious";

    private NetherliciousCompat() {}

    public static void register(Report report) {
        Block soulFarmland = block("SoulFarmland"), soulSoil = block("SoulSoil"), wartBlock = block("Wartblock");
        // every nylium extends Netherlicious' BlockNylium; the plants' own soil checks use that class too
        Set<Block> nylium = new HashSet<>();
        try {
            Class<?> nyl = Class.forName("DelirusCrux.Netherlicious.Common.Blocks.BlockNylium");
            for (Object o : Block.blockRegistry) if (nyl.isInstance(o)) nylium.add((Block) o);
        } catch (Throwable ignored) {}

        // --- warts: WartItem metadata 0/1/2 plants crimson/warped/soggy; ripe at 3 like vanilla nether wart
        Block[] warts = { block("CrimsonWartCrop"), block("WarpedWartCrop"), block("SoggyWartCrop") };
        for (Block w : warts) if (w != null && !MFRRegistry.getHarvestables().containsKey(w)) {
            MFRRegistry.registerHarvestable(new HarvestableCropPlant(w, 3));
            report.add(SECTION, "Harvester: " + Report.name(w));
        }
        Item wartItem = item("WartItem");
        if (wartItem != null && !MFRRegistry.getPlantables().containsKey(wartItem)) {
            Predicate<Block> wartSoil = g -> g == Blocks.soul_sand || (g != null && (g == soulSoil || g == soulFarmland
                || g == wartBlock || nylium.contains(g)));
            MFRRegistry.registerPlantable(new SoilPlantable(wartItem, m -> m >= 0 && m < 3 ? warts[m] : null, wartSoil));
            report.add(SECTION, "Planter: wart (crimson, warped, soggy)");
        }

        // --- crops on soul farmland
        Predicate<Block> farmland = g -> g != null && g == soulFarmland;
        seeds(report, "AbyssalOatSeeds", "AbyssalOat", farmland);
        seeds(report, "DevilishMaizeSeeds", "DevilishMaize", farmland);
        for (String n : new String[] { "AbyssalOat", "DevilishMaize" }) {
            Block b = block(n);
            if (b == null) continue;
            if (!MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableRipeCrop(b));
                report.add(SECTION, "Harvester: " + n);
            }
            if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
                MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
                report.add(SECTION, "Fertilizer: " + n);
            }
        }

        // --- ghastly gourds, like pumpkins
        Block stem = block("GhastlyGourdStem"), gourd = block("GhastlyGourd");
        if (stem != null && gourd != null) {
            if (!MFRRegistry.getHarvestables().containsKey(stem))
                MFRRegistry.registerHarvestable(new HarvestableStemPlant(stem, gourd));
            if (!MFRRegistry.getHarvestables().containsKey(gourd)) MFRRegistry.registerHarvestable(new HarvestableGourd(gourd));
            if (stem instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(stem))
                MFRRegistry.registerFertilizable(new FertilizableStemPlants((IGrowable) stem));
            report.add(SECTION, "Harvester/Fertilizer: ghastly gourd and stem");
            seeds(report, "GhastlyGourdSeeds", "GhastlyGourdStem", farmland);
        }

        // --- hellder berries: ripe at 3, picking gives 2-3 and leaves the bush at 1 (as right-clicking does)
        Block bush = block("HellderBerryBush");
        Item berry = item("HellderBerryItem");
        if (bush != null && berry != null) {
            PickedPlant p = new PickedPlant(bush, 3, 3, 1, false,
                (r, m) -> BiomesOPlentyCompat.one(new ItemStack(berry, 2 + r.nextInt(2))));
            if (!MFRRegistry.getHarvestables().containsKey(bush)) MFRRegistry.registerHarvestable(p);
            if (!MFRRegistry.getFruits().containsKey(bush)) MFRRegistry.registerFruit(p);
            report.add(SECTION, "Harvester/Fruit Picker: hellder berry bush (keeps the bush)");
            seeds(report, "HellderBerrySeeds", "HellderBerryBush", g -> g != null && (g == soulFarmland || g == soulSoil
                || g == Blocks.soul_sand || g == Blocks.netherrack || nylium.contains(g) || g instanceof BlockDirt
                || g instanceof BlockGrass));
        }

        // --- infernal reed, like sugar cane
        Block reed = block("InfernalReed");
        Item reedItem = item("InfernalReedItem");
        if (reed != null) {
            if (!MFRRegistry.getHarvestables().containsKey(reed)) {
                MFRRegistry.registerHarvestable(new HarvestableStandard(reed, HarvestType.LeaveBottom));
                report.add(SECTION, "Harvester: infernal reed");
            }
            if (reedItem != null && !MFRRegistry.getPlantables().containsKey(reedItem)) {
                MFRRegistry.registerPlantable(new PlantableStandard(reedItem, reed));
                report.add(SECTION, "Planter: infernal reed");
            }
        }

        // --- fungi: stems are logs (automatic pass); wart blocks and shroomlights are their leaves
        for (String n : new String[] { "Wartblock", "ShroomLight" }) {
            Block b = block(n);
            if (b != null && !MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableTreeLeaves(b));
                report.add(SECTION, "Harvester: huge fungus part " + n);
            }
        }
        Block fungus = block("Fungus");
        if (fungus != null) {
            Item item = Item.getItemFromBlock(fungus);
            if (item != null && !MFRRegistry.getPlantables().containsKey(item)) {
                MFRRegistry.registerPlantable(new SoilPlantable(item, m -> fungus, g -> g != null && (nylium.contains(g)
                    || g == Blocks.soul_sand || g == soulSoil || g == Blocks.mycelium || g instanceof BlockGrass
                    || g instanceof BlockDirt), true));
                report.add(SECTION, "Planter: fungi");
            }
        }
        for (Block b : nylium) if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
            MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
            report.add(SECTION, "Fertilizer: " + Report.name(b));
        }
    }

    private static void seeds(Report report, String itemName, String cropName, Predicate<Block> soil) {
        Item seed = item(itemName);
        Block crop = block(cropName);
        if (seed == null || crop == null || MFRRegistry.getPlantables().containsKey(seed)) return;
        MFRRegistry.registerPlantable(new SoilPlantable(seed, m -> crop, soil));
        report.add(SECTION, "Planter: " + itemName);
    }

    private static Block block(String name) {
        Block b = GameRegistry.findBlock(MOD, name);
        return b == null || GenericFarmables.blacklisted(b) ? null : b;
    }

    private static Item item(String name) {
        Item i = GameRegistry.findItem(MOD, name);
        return i == null || GenericFarmables.blacklisted(i) ? null : i;
    }
}
