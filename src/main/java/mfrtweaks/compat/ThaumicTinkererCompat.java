package mfrtweaks.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import powercrystals.minefactoryreloaded.MFRRegistry;

/**
 * Thaumic Tinkerer's infused seeds extend ItemSeeds, so the automatic pass would plant them as a plain crop: no
 * aspect, no infused farmland. Plant them through the seed's own right-click code instead. Harvesting needs nothing
 * special (the grain is a BlockCrops and drops aspect seeds itself); bone meal on it follows Thaumic Tinkerer's own
 * rule because the Fertilizer now posts the bone meal event.
 */
public final class ThaumicTinkererCompat {

    private static final String SEEDS = "thaumic.tinkerer.common.item.ItemInfusedSeeds";
    private static final String GRAIN = "thaumic.tinkerer.common.block.BlockInfusedGrain";

    private ThaumicTinkererCompat() {}

    public static void register(Report report) {
        Item seeds = null;
        Block grain = null;
        for (Object o : Item.itemRegistry) if (o != null && o.getClass().getName().equals(SEEDS)) seeds = (Item) o;
        for (Object o : Block.blockRegistry) if (o != null && o.getClass().getName().equals(GRAIN)) grain = (Block) o;
        if (seeds == null || grain == null || GenericFarmables.blacklisted(seeds)) return;
        // replaces the plain-crop handler an earlier version (or another mod) may have registered
        MFRRegistry.registerPlantable(new PlantableByItemUse(seeds, grain));
        report.add("Thaumic Tinkerer", "Planter: infused seeds keep their aspect and make infused farmland");
    }
}
