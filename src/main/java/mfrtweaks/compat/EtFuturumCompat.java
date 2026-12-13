package mfrtweaks.compat;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.HarvestType;
import powercrystals.minefactoryreloaded.api.IFactoryRanchable;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableIGrowable;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableStandard;
import powercrystals.minefactoryreloaded.farmables.harvestables.HarvestableTreeLeaves;
import powercrystals.minefactoryreloaded.farmables.plantables.PlantableStandard;

/**
 * Et Futurum Requiem (GTNH) has no MFR support. Its logs, leaves, saplings, beetroot and beetroot seeds extend vanilla
 * classes and are picked up by {@link GenericFarmables}; this covers the rest. Lookups are by registry name
 * ("etfuturum:" + lower-case enum name); anything EFR has disabled in its config simply is not found.
 */
public final class EtFuturumCompat {

    private static final String MOD = "etfuturum";
    private static final String SECTION = "Et Futurum Requiem";

    private EtFuturumCompat() {}

    public static void register(Report report) {
        sweetBerries(report);
        glowBerries(report);
        bamboo(report);
        netherFungi(report);
        fertilizables(report);
        mooshroom(report);
        extras(report);
    }

    /** Ripe at age 3; picking gives 1-3 berries and leaves the bush at age 1, as right-clicking does. */
    private static void sweetBerries(Report report) {
        Block bush = block("sweet_berry_bush");
        Item berries = item("sweet_berries");
        if (bush == null || berries == null) return;
        PickedPlant p = new PickedPlant(bush, 3, 3, 1, false,
            (r, meta) -> BiomesOPlentyCompat.one(new ItemStack(berries, 1 + r.nextInt(3))));
        if (!MFRRegistry.getHarvestables().containsKey(bush)) {
            MFRRegistry.registerHarvestable(p);
            report.add(SECTION, "Harvester: sweet berry bush (picks berries, keeps the bush)");
        }
        if (!MFRRegistry.getFruits().containsKey(bush)) {
            MFRRegistry.registerFruit(p);
            report.add(SECTION, "Fruit Picker: sweet berry bush");
        }
        if (!MFRRegistry.getPlantables().containsKey(berries)) {
            MFRRegistry.registerPlantable(new PlantableStandard(berries, bush));
            report.add(SECTION, "Planter: sweet berries");
        }
    }

    /** Cave vines with glow berries have metadata 1; picking drops one berry and sets 0. */
    private static void glowBerries(Report report) {
        Item berries = item("glow_berries_item");
        if (berries == null) return;
        for (String n : new String[] { "cave_vine", "cave_vine_plant" }) {
            Block vine = block(n);
            if (vine == null || MFRRegistry.getFruits().containsKey(vine)) continue;
            MFRRegistry.registerFruit(new PickedPlant(vine, 1, 1, 0, false,
                (r, meta) -> BiomesOPlentyCompat.one(new ItemStack(berries))));
            report.add(SECTION, "Fruit Picker: " + n);
        }
    }

    private static void bamboo(Report report) {
        Block bamboo = block("bamboo"), shoot = block("bamboo_sapling");
        Item item = item("bamboo");
        if (bamboo != null && !MFRRegistry.getHarvestables().containsKey(bamboo)) {
            // like sugar cane: everything above the bottom stalk
            MFRRegistry.registerHarvestable(new HarvestableStandard(bamboo, HarvestType.LeaveBottom));
            report.add(SECTION, "Harvester: bamboo");
        }
        if (item != null && shoot != null && !MFRRegistry.getPlantables().containsKey(item)) {
            MFRRegistry.registerPlantable(new PlantableStandard(item, shoot));
            report.add(SECTION, "Planter: bamboo");
        }
    }

    /**
     * Crimson and warped fungi: planted from the item (metadata kept), grown with the Fertilizer on matching
     * nylium, and the huge fungi cut by the Harvester. Stems are logs (generic pass); wart blocks and shroomlights
     * are their "leaves".
     */
    private static void netherFungi(Report report) {
        Block fungus = block("nether_fungus");
        if (fungus != null) {
            Item item = Item.getItemFromBlock(fungus);
            if (item != null && !MFRRegistry.getPlantables().containsKey(item)) {
                MFRRegistry.registerPlantable(new PlantableStandard(item, fungus, PlantableStandard.WILDCARD, true));
                report.add(SECTION, "Planter: crimson/warped fungus");
            }
        }
        for (String n : new String[] { "nether_wart", "shroomlight" }) {
            Block b = block(n);
            if (b == null || MFRRegistry.getHarvestables().containsKey(b)) continue;
            MFRRegistry.registerHarvestable(new HarvestableTreeLeaves(b));
            report.add(SECTION, "Harvester: huge fungus part " + n);
        }
    }

    /** Everything EFR lets you bone-meal, for the Fertilizer. */
    private static void fertilizables(Report report) {
        for (String n : new String[] { "sweet_berry_bush", "bamboo", "bamboo_sapling", "nether_fungus", "nylium",
            "moss_block", "pink_petals", "cave_vine", "cave_vine_plant" }) {
            Block b = block(n);
            if (b instanceof IGrowable && !MFRRegistry.getFertilizables().containsKey(b)) {
                MFRRegistry.registerFertilizable(new FertilizableIGrowable(b));
                report.add(SECTION, "Fertilizer: " + n);
            }
        }
    }

    /** Brown mooshrooms extend vanilla mooshrooms; MFR's Rancher only matches the exact class. */
    @SuppressWarnings("unchecked")
    private static void mooshroom(Report report) {
        Class<? extends EntityLivingBase> brown;
        try {
            Class<?> c = Class.forName("ganymedes01.etfuturum.entities.EntityBrownMooshroom");
            if (!EntityMooshroom.class.isAssignableFrom(c)) return;
            brown = (Class<? extends EntityLivingBase>) c;
        } catch (Throwable t) {
            return;
        }
        IFactoryRanchable parent = MFRRegistry.getRanchables().get(EntityMooshroom.class);
        if (parent != null && !MFRRegistry.getRanchables().containsKey(brown)) {
            MFRRegistry.registerRanchable(new RanchableSubclass(brown, parent));
            report.add(SECTION, "Rancher: brown mooshroom");
        }
    }

    private static void extras(Report report) {
        if (ModConfig.etFuturumMudSludgeWeight > 0) {
            Block mud = block("mud");
            if (mud != null) {
                MFRRegistry.registerSludgeDrop(ModConfig.etFuturumMudSludgeWeight, new ItemStack(mud));
                report.add(SECTION, "Sludge Boiler: mud, weight " + ModConfig.etFuturumMudSludgeWeight);
            }
        }
        if (ModConfig.etFuturumDebrisWeight > 0) {
            Block debris = block("ancient_debris");
            if (debris != null) {
                ItemStack s = new ItemStack(debris);
                MFRRegistry.registerLaserOre(ModConfig.etFuturumDebrisWeight, s);
                MFRRegistry.addLaserPreferredOre(15, s); // focused by a black laser focus
                report.add(SECTION, "Laser Drill: ancient debris, weight " + ModConfig.etFuturumDebrisWeight);
            }
        }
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
