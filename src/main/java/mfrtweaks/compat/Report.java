package mfrtweaks.compat;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import cpw.mods.fml.common.Loader;
import mfrtweaks.MFRTweaks;
import mfrtweaks.ModConfig;

/** Collects what was registered and writes it to config/mfrtweaks-report.txt. */
public class Report {

    private final Map<String, List<String>> sections = new LinkedHashMap<>();

    public void add(String section, String line) {
        sections.computeIfAbsent(section, k -> new ArrayList<>()).add(line);
    }

    public static String name(Block b) {
        Object n = Block.blockRegistry.getNameForObject(b);
        return n == null ? b.getClass().getName() : n.toString();
    }

    public static String name(Item i) {
        Object n = Item.itemRegistry.getNameForObject(i);
        return n == null ? i.getClass().getName() : n.toString();
    }

    public void write() {
        int total = 0;
        for (List<String> l : sections.values()) total += l.size();
        MFRTweaks.LOG.info("Registered {} entries with MFR", total);
        if (!ModConfig.writeReport) return;
        File f = new File(Loader.instance().getConfigDir(), MFRTweaks.MODID + "-report.txt");
        try (PrintWriter w = new PrintWriter(f, "UTF-8")) {
            w.println("# MFR Tweaks: what was registered with MineFactory Reloaded this launch.");
            w.println("# Add a registry name to 'autoBlacklist' in mfrtweaks.cfg to skip it.");
            for (Map.Entry<String, List<String>> e : sections.entrySet()) {
                w.println();
                w.println("[" + e.getKey() + "] (" + e.getValue().size() + ")");
                for (String s : e.getValue()) w.println("  " + s);
            }
        } catch (Exception ex) {
            MFRTweaks.LOG.warn("Could not write " + f, ex);
        }
    }
}
