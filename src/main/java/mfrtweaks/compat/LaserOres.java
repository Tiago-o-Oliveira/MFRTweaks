package mfrtweaks.compat;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;
import net.minecraftforge.oredict.OreDictionary;

import cofh.lib.util.WeightedRandomItemStack;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.MFRRegistry;

/**
 * Laser Drill ore list: MFR takes the first ore dictionary entry for each ore, which may come from any mod. This
 * swaps each entry for the preferred mod's ore (GregTech by default) and adds ores MFR does not list.
 */
public final class LaserOres {

    private LaserOres() {}

    public static void register(Report report) {
        if (ModConfig.laserPreferMods) preferMods(report);
        addExtras(report);
    }

    private static void preferMods(Report report) {
        List<WeightedRandom.Item> ores = MFRRegistry.getLaserOres();
        for (int i = 0; i < ores.size(); i++) {
            if (!(ores.get(i) instanceof WeightedRandomItemStack)) continue;
            WeightedRandomItemStack entry = (WeightedRandomItemStack) ores.get(i);
            ItemStack current = entry.getStack();
            if (current == null || current.getItem() == null) continue;
            ItemStack better = preferred(current);
            if (better == null) continue;
            ores.set(i, new WeightedRandomItemStack(better, entry.itemWeight));
            for (int color = 0; color < 16; color++) {
                List<ItemStack> focus = MFRRegistry.getLaserPreferredOres(color);
                if (focus == null) continue;
                for (int j = 0; j < focus.size(); j++)
                    if (same(focus.get(j), current)) focus.set(j, better.copy());
            }
            report.add("Laser Drill: swapped", Report.name(current.getItem()) + "@" + current.getItemDamage() + " -> "
                + Report.name(better.getItem()) + "@" + better.getItemDamage());
        }
    }

    /** The same ore from the most preferred mod, or null to keep the current stack. */
    private static ItemStack preferred(ItemStack current) {
        String currentMod = modOf(current.getItem());
        for (int id : OreDictionary.getOreIDs(current)) {
            String name = OreDictionary.getOreName(id);
            if (!name.startsWith("ore")) continue;
            for (String mod : ModConfig.laserPreferredMods) {
                if (mod.equalsIgnoreCase(currentMod)) return null; // already from the best mod available
                for (ItemStack s : OreDictionary.getOres(name)) {
                    if (s != null && s.getItem() != null && mod.equalsIgnoreCase(modOf(s.getItem()))) {
                        ItemStack c = s.copy();
                        c.stackSize = 1;
                        if (c.getItemDamage() == OreDictionary.WILDCARD_VALUE) c.setItemDamage(0);
                        return c;
                    }
                }
            }
        }
        return null;
    }

    private static void addExtras(Report report) {
        for (String line : ModConfig.laserExtraOres) {
            String[] p = line.trim().split("=");
            if (p.length < 2) continue;
            int weight, color = -1;
            try {
                weight = Integer.parseInt(p[1].trim());
                if (p.length > 2) color = Integer.parseInt(p[2].trim());
            } catch (NumberFormatException e) {
                continue;
            }
            ItemStack pick = null;
            List<ItemStack> list = OreDictionary.getOres(p[0].trim());
            for (String mod : ModConfig.laserPreferredMods) {
                for (ItemStack s : list) if (s != null && s.getItem() != null && mod.equalsIgnoreCase(modOf(s.getItem()))) {
                    pick = s;
                    break;
                }
                if (pick != null) break;
            }
            if (pick == null) for (ItemStack s : list) if (s != null && s.getItem() != null) {
                pick = s;
                break;
            }
            if (pick == null || weight <= 0) continue;
            pick = pick.copy();
            pick.stackSize = 1;
            if (pick.getItemDamage() == OreDictionary.WILDCARD_VALUE) pick.setItemDamage(0);
            if (contains(pick)) continue;
            MFRRegistry.registerLaserOre(weight, pick);
            if (color >= 0 && color < 16) MFRRegistry.addLaserPreferredOre(color, pick);
            report.add("Laser Drill: added", p[0].trim() + " (" + Report.name(pick.getItem()) + "@" + pick.getItemDamage()
                + ") weight " + weight);
        }
    }

    private static boolean contains(ItemStack s) {
        for (WeightedRandom.Item i : MFRRegistry.getLaserOres())
            if (i instanceof WeightedRandomItemStack && same(((WeightedRandomItemStack) i).getStack(), s)) return true;
        return false;
    }

    private static boolean same(ItemStack a, ItemStack b) {
        return a != null && b != null && a.getItem() == b.getItem() && a.getItemDamage() == b.getItemDamage();
    }

    private static String modOf(Item item) {
        String n = Report.name(item);
        int c = n.indexOf(':');
        return c < 0 ? "minecraft" : n.substring(0, c);
    }
}
