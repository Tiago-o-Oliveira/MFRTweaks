package mfrtweaks.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableStandard;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableStandard;

/**
 * Botania has no MFR support. Mystical flowers (16 colours) and glimmering mushrooms are picked by the Harvester and
 * replanted by the Planter, colour kept. Functional (generating/functional) flowers are tile entities and are never
 * touched, and mystical flowers are not registered with the Fertilizer: bone meal turns them into tall flowers,
 * which drop nothing when broken.
 */
public final class BotaniaCompat {

    private static final String MOD = "Botania";

    private BotaniaCompat() {}

    public static void register(Report report) {
        for (String n : new String[] { "flower", "mushroom" }) {
            Block b = GameRegistry.findBlock(MOD, n);
            if (b == null || GenericFarmables.blacklisted(b)) continue;
            if (!MFRRegistry.getHarvestables().containsKey(b)) {
                MFRRegistry.registerHarvestable(new HarvestableStandard(b, HarvestType.Normal));
                report.add("Botania", "Harvester: " + Report.name(b));
            }
            Item item = Item.getItemFromBlock(b);
            if (item != null && !MFRRegistry.getPlantables().containsKey(item)) {
                MFRRegistry.registerPlantable(new PlantableStandard(item, b, PlantableStandard.WILDCARD, true));
                report.add("Botania", "Planter: " + Report.name(item));
            }
        }
    }
}
