package mfrtweaks.compat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;

import mfrtweaks.MFRTweaks;
import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.MFRRegistry;

/** Boss mobs and configured entities kept out of safari nets, the Auto-Spawner and the Grinder. */
public final class Blacklists {

    private Blacklists() {}

    @SuppressWarnings("unchecked")
    public static void register(Report report) {
        Map<String, Class<?>> byName = (Map<String, Class<?>>) (Map<?, ?>) EntityList.stringToClassMapping;
        Set<String> extra = new HashSet<>(Arrays.asList(ModConfig.extraBosses));
        for (Map.Entry<String, Class<?>> e : byName.entrySet()) {
            Class<?> c = e.getValue();
            if (c == null || !EntityLivingBase.class.isAssignableFrom(c)) continue;
            if (!IBossDisplayData.class.isAssignableFrom(c) && !extra.contains(c.getName())) continue;
            String what = "";
            if (ModConfig.bossesSafariNet && !MFRRegistry.getSafariNetBlacklist().contains(c)) {
                MFRRegistry.registerSafariNetBlacklist(c);
                what += " safari-net";
            }
            if (ModConfig.bossesAutoSpawner && !MFRRegistry.getAutoSpawnerClassBlacklist().contains(c)) {
                MFRRegistry.registerAutoSpawnerBlacklistClass((Class<? extends EntityLivingBase>) c);
                what += " auto-spawner";
            }
            if (ModConfig.bossesGrinder && !MFRRegistry.getGrinderBlacklist().contains(c)) {
                MFRRegistry.registerGrinderBlacklist(c);
                what += " grinder";
            }
            if (!what.isEmpty()) report.add("Blacklisted bosses", e.getKey() + ":" + what);
        }
        for (String n : ModConfig.safariNetBlacklist) {
            Class<?> c = find(byName, n);
            if (c != null) {
                MFRRegistry.registerSafariNetBlacklist(c);
                report.add("Blacklist: safari nets", n);
            }
        }
        for (String n : ModConfig.autoSpawnerBlacklist) {
            Class<?> c = find(byName, n);
            if (c != null && EntityLivingBase.class.isAssignableFrom(c)) {
                MFRRegistry.registerAutoSpawnerBlacklistClass((Class<? extends EntityLivingBase>) c);
                report.add("Blacklist: auto-spawner", n);
            }
        }
        for (String n : ModConfig.grinderBlacklist) {
            Class<?> c = find(byName, n);
            if (c != null) {
                MFRRegistry.registerGrinderBlacklist(c);
                report.add("Blacklist: grinder", n);
            }
        }
    }

    private static Class<?> find(Map<String, Class<?>> byName, String name) {
        Class<?> c = byName.get(name.trim());
        if (c == null) MFRTweaks.LOG.warn("Blacklist entry '{}' is not a known entity name", name);
        return c;
    }
}
