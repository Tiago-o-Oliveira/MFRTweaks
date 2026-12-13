package mfrtweaks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import mfrtweaks.compat.Blacklists;
import mfrtweaks.compat.BiomesOPlentyCompat;
import mfrtweaks.compat.BotaniaCompat;
import mfrtweaks.compat.NetherliciousCompat;
import mfrtweaks.compat.ThaumcraftCompat;
import mfrtweaks.compat.ThaumicTinkererCompat;
import mfrtweaks.compat.EtFuturumCompat;
import mfrtweaks.compat.Ranchables;
import mfrtweaks.compat.GenericFarmables;
import mfrtweaks.compat.LaserOres;
import mfrtweaks.compat.Report;
import mfrtweaks.compat.XpFluids;

@Mod(
    modid = MFRTweaks.MODID,
    name = "MFR Tweaks",
    version = Tags.VERSION,
    acceptableRemoteVersions = "*",
    dependencies = "required-after:MineFactoryReloaded;required-after:CoFHCore;after:*")
public class MFRTweaks {

    public static final String MODID = "mfrtweaks";
    public static final Logger LOG = LogManager.getLogger("MFRTweaks");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        XpFluids.init();
    }

    /** Runs after every mod's postInit and after MFR has handled IMC, so the registries are complete. */
    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        Report report = new Report();
        if (ModConfig.biomesOPlenty && Loader.isModLoaded("BiomesOPlenty")) safely("Biomes O' Plenty", () -> BiomesOPlentyCompat.register(report));
        if (ModConfig.etFuturum && Loader.isModLoaded("etfuturum")) safely("Et Futurum Requiem", () -> EtFuturumCompat.register(report));
        if (ModConfig.thaumcraft && Loader.isModLoaded("Thaumcraft")) safely("Thaumcraft", () -> ThaumcraftCompat.register(report));
        if (ModConfig.thaumcraft && Loader.isModLoaded("ThaumicTinkerer")) safely("Thaumic Tinkerer", () -> ThaumicTinkererCompat.register(report));
        if (ModConfig.botania && Loader.isModLoaded("Botania")) safely("Botania", () -> BotaniaCompat.register(report));
        if (ModConfig.netherlicious && Loader.isModLoaded("netherlicious")) safely("Netherlicious", () -> NetherliciousCompat.register(report));
        safely("automatic farmables", () -> GenericFarmables.register(report));
        if (ModConfig.inheritRanchables) safely("ranchable subclasses", () -> Ranchables.register(report));
        safely("blacklists", () -> Blacklists.register(report));
        safely("laser drill ores", () -> LaserOres.register(report));
        report.write();
    }

    private static void safely(String what, Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            LOG.error("Failed to set up " + what + "; continuing without it", t);
        }
    }
}
