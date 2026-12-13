package mfrtweaks;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Settings. Read once in preInit, and also read early (before mods load) by the late mixin
 * loader so that disabled fixes are never applied.
 */
public final class ModConfig {

    public static final String CAT_COMPAT = "compat";
    public static final String CAT_BLACKLIST = "blacklists";
    public static final String CAT_LASER = "laserdrill";
    public static final String CAT_XP = "xpfluids";
    public static final String CAT_HARVESTER = "harvester";
    public static final String CAT_GRINDER = "grinder";

    // compat
    public static boolean autoLogs = true;
    public static boolean autoLeaves = true;
    public static boolean autoSaplings = true;
    public static boolean autoCrops = true;
    public static boolean autoSeeds = true;
    public static boolean biomesOPlenty = true;
    public static boolean etFuturum = true;
    public static int etFuturumDebrisWeight = 4;
    public static int etFuturumMudSludgeWeight = 15;
    public static boolean inheritRanchables = true;
    public static boolean thaumcraft = true;
    public static boolean thaumcraftProtectEtherealBloom = true;
    public static boolean botania = true;
    public static boolean netherlicious = true;
    public static String[] autoBlacklist = new String[0];
    public static boolean writeReport = true;

    // blacklists
    public static boolean bossesSafariNet = true;
    public static boolean bossesAutoSpawner = true;
    public static boolean bossesGrinder = true;
    public static String[] extraBosses = {
        "twilightforest.entity.boss.EntityTFMinoshroom", "twilightforest.entity.boss.EntityTFKnightPhantom",
        "twilightforest.entity.boss.EntityTFYetiAlpha", "twilightforest.entity.boss.EntityTFHydraPart",
        "twilightforest.entity.boss.EntityTFHydraHead", "twilightforest.entity.boss.EntityTFHydraNeck",
        "twilightforest.entity.boss.EntityTFNagaSegment", "twilightforest.entity.EntityTFKingSpider",
        "twilightforest.entity.passive.EntityTFQuestRam" };
    public static String[] safariNetBlacklist = new String[0];
    public static String[] autoSpawnerBlacklist = new String[0];
    public static String[] grinderBlacklist = new String[0];

    // laser drill
    public static boolean laserPreferMods = true;
    /** Defaults before 0.4.0, used to update configs that still hold them. */
    private static final String[] OLD_PREFERRED_MODS = { "gregtech" };
    private static final String[] OLD_EXTRA_ORES = {
        "oreBauxite=40", "oreIlmenite=20", "oreGalena=40", "oreSphalerite=40", "orePyrite=40",
        "oreChalcopyrite=40", "oreTetrahedrite=40", "oreMagnetite=60", "oreCassiterite=40",
        "oreGarnierite=30", "orePentlandite=30", "oreCobaltite=20", "oreScheelite=10", "oreTungstate=10",
        "oreMolybdenite=20", "oreBastnasite=20", "oreMonazite=20", "oreGraphite=30", "oreSalt=40",
        "oreRockSalt=40", "oreLepidolite=20", "oreSpodumene=20", "oreStibnite=20", "oreSaltpeter=30",
        "oreSoapstone=20", "oreTalc=20", "oreGlauconite=20", "oreBeryllium=10", "oreThorium=10",
        "oreUraninite=10", "orePitchblende=10", "oreChromite=10", "oreVanadiumMagnetite=10" };

    public static final String[] DEFAULT_PREFERRED_MODS = { "gregtech", "ThermalFoundation", "Metallurgy", "IC2",
        "Mekanism" };
    public static final String[] DEFAULT_EXTRA_ORES = {
        // GregTech (skipped when GregTech is not installed)
        "oreBauxite=40", "oreIlmenite=20", "oreGalena=40", "oreSphalerite=40", "orePyrite=40",
        "oreChalcopyrite=40", "oreTetrahedrite=40", "oreMagnetite=60", "oreCassiterite=40",
        "oreGarnierite=30", "orePentlandite=30", "oreCobaltite=20", "oreScheelite=10", "oreTungstate=10",
        "oreMolybdenite=20", "oreBastnasite=20", "oreMonazite=20", "oreGraphite=30", "oreSalt=40",
        "oreRockSalt=40", "oreLepidolite=20", "oreSpodumene=20", "oreStibnite=20", "oreSaltpeter=30",
        "oreSoapstone=20", "oreTalc=20", "oreGlauconite=20", "oreBeryllium=10", "oreThorium=10",
        "oreUraninite=10", "orePitchblende=10", "oreChromite=10", "oreVanadiumMagnetite=10",
        // Metallurgy 4, overworld (weight by mining level: 1=40, 2=30, 3=20, 4=12, 5=8)
        "oreManganese=30=7", "orePrometheum=40=13", "oreDeepIron=40=11", "oreInfuscolium=40=2",
        "oreOureclase=30=1", "oreAstralSilver=20=3", "oreCarmot=20=4", "oreRubracium=20=14",
        "oreOrichalcum=12=5", "oreAtlarus=8=4",
        // Metallurgy 4, nether and end
        "oreIgnatius=40=1", "oreShadowIron=40=12", "oreLemurite=40=0", "oreMidasium=30=4", "oreVyroxeres=30=5",
        "oreCeruclase=30=9", "oreAlduorite=30=3", "oreKalendrite=20=10", "oreVulcanite=12=14",
        "oreSanguinite=8=14", "oreEximite=20=10", "oreMeutoite=20=10",
        // Metallurgy 4, utility
        "orePhosphorite=40=0", "oreBitumen=40=15", "orePotash=40=12",
        // Applied Energistics 2, Draconic Evolution
        "oreChargedCertusQuartz=15=9", "oreDraconium=5=10" };

    public static String[] laserPreferredMods = DEFAULT_PREFERRED_MODS;
    public static String[] laserExtraOres = DEFAULT_EXTRA_ORES;

    // xp fluids
    public static boolean xpAcceptForeign = true;
    public static String[] xpFluids = { "xpjuice=20" };
    public static String xpOutputFluid = "mobessence";

    // harvester
    public static boolean harvesterFixGourds = true;
    public static boolean harvesterCapTreeRadius = true;
    public static int harvesterTreeRadius = 24;
    public static boolean harvesterNodeBudget = true;
    public static int harvesterNodesPerTick = 1024;

    // auto-spawner
    public static boolean autoSpawnerSoulVials = true;

    // grinder
    public static boolean grinderFakePlayer = true;
    public static int grinderLooting = 0;

    private static Configuration config;

    /** Replace a laser drill list that still equals an old default (i.e. the player never edited it). */
    private static void migrate(Configuration c, String key, String[] oldDefault, String[] newDefault) {
        if (!c.getCategory(CAT_LASER).containsKey(key)) return;
        net.minecraftforge.common.config.Property p = c.getCategory(CAT_LASER).get(key);
        if (java.util.Arrays.equals(p.getStringList(), oldDefault)) p.set(newDefault);
    }

    private ModConfig() {}

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        Configuration c = config;

        c.setCategoryComment(
            CAT_COMPAT,
            "Registers blocks from other mods with MFR's Harvester, Planter and Fertilizer. Only blocks that no mod has"
                + " registered yet are touched, so mods with their own MFR support keep their handlers.");
        autoLogs = c.getBoolean("autoLogs", CAT_COMPAT, autoLogs,
            "Register unhandled logs (BlockLog subclasses and 'logWood' ore dictionary blocks) for the Harvester.");
        autoLeaves = c.getBoolean("autoLeaves", CAT_COMPAT, autoLeaves,
            "Register unhandled leaves (BlockLeaves subclasses and 'treeLeaves' ore dictionary blocks) for the Harvester.");
        autoSaplings = c.getBoolean("autoSaplings", CAT_COMPAT, autoSaplings,
            "Register unhandled saplings (BlockSapling subclasses and 'treeSapling' ore dictionary items) for the Planter and Fertilizer.");
        autoCrops = c.getBoolean("autoCrops", CAT_COMPAT, autoCrops,
            "Register unhandled BlockCrops subclasses for the Harvester (when no longer growable) and the Fertilizer.");
        autoSeeds = c.getBoolean("autoSeeds", CAT_COMPAT, autoSeeds,
            "Register unhandled seed items (IPlantable items that plant a crop) for the Planter.");
        biomesOPlenty = c.getBoolean("biomesOPlenty", CAT_COMPAT, biomesOPlenty,
            "Biomes O' Plenty support: logs, leaves, petals, saplings, bamboo, and apple/persimmon picking with the Fruit Picker.");
        etFuturum = c.getBoolean("etFuturum", CAT_COMPAT, etFuturum,
            "Et Futurum Requiem support: sweet berries (Harvester and Fruit Picker), glow berries (Fruit Picker), bamboo,"
                + " crimson/warped fungi and huge fungi, brown mooshrooms (Rancher), bone-mealable blocks (Fertilizer).");
        etFuturumDebrisWeight = c.getInt("etFuturumDebrisWeight", CAT_COMPAT, etFuturumDebrisWeight, 0, 1000,
            "Laser Drill weight for Et Futurum ancient debris ('oreDebris'). 0 = never. Vanilla diamond ore is 50 for comparison.");
        etFuturumMudSludgeWeight = c.getInt("etFuturumMudSludgeWeight", CAT_COMPAT, etFuturumMudSludgeWeight, 0, 1000,
            "Sludge Boiler weight for Et Futurum mud. 0 = never. MFR's clay is 30.");
        inheritRanchables = c.getBoolean("inheritRanchables", CAT_COMPAT, inheritRanchables,
            "Mod animals that extend a ranchable vanilla animal (cow, mooshroom, sheep, chicken, squid) can be ranched like it."
                + " MFR only matches the exact class.");
        thaumcraft = c.getBoolean("thaumcraft", CAT_COMPAT, thaumcraft, "Thaumcraft tweaks (see thaumcraftProtectEtherealBloom).");
        thaumcraftProtectEtherealBloom = c.getBoolean("thaumcraftProtectEtherealBloom", CAT_COMPAT, thaumcraftProtectEtherealBloom,
            "MFR's Harvester cuts every Thaumcraft plant past the saplings, including Ethereal Blooms planted to clean taint."
                + " When on, it leaves Ethereal Blooms alone and still harvests shimmerleaf, cinderpearl and vishroom.");
        botania = c.getBoolean("botania", CAT_COMPAT, botania,
            "Botania: the Harvester picks mystical flowers and glimmering mushrooms; the Planter plants them."
                + " Mystical flowers are deliberately not given to the Fertilizer, which would turn them into tall flowers.");
        netherlicious = c.getBoolean("netherlicious", CAT_COMPAT, netherlicious,
            "Netherlicious: crimson/warped/soggy wart, hellder berries, abyssal oat, devilish maize, ghastly gourds,"
                + " infernal reed, fungi and huge fungi, nylium for the Fertilizer.");
        autoBlacklist = c.getStringList("autoBlacklist", CAT_COMPAT, autoBlacklist,
            "Block or item registry names (modid:name) the automatic registration must skip.");
        writeReport = c.getBoolean("writeReport", CAT_COMPAT, writeReport,
            "Write config/mfrtweaks-report.txt listing everything this mod registered.");

        c.setCategoryComment(CAT_BLACKLIST, "Extra MFR blacklists. Entity names are EntityList names, e.g. 'Thaumcraft.Golem'.");
        bossesSafariNet = c.getBoolean("bossesSafariNet", CAT_BLACKLIST, bossesSafariNet,
            "Safari nets cannot capture boss mobs (any entity with a boss health bar).");
        bossesAutoSpawner = c.getBoolean("bossesAutoSpawner", CAT_BLACKLIST, bossesAutoSpawner,
            "The Auto-Spawner cannot spawn boss mobs.");
        bossesGrinder = c.getBoolean("bossesGrinder", CAT_BLACKLIST, bossesGrinder,
            "The Grinder ignores boss mobs.");
        extraBosses = c.getStringList("extraBosses", CAT_BLACKLIST, extraBosses,
            "Entity classes treated as bosses by the boss options above even though they show no boss health bar"
                + " (mini-bosses, boss body parts). Missing classes are skipped.");
        safariNetBlacklist = c.getStringList("safariNet", CAT_BLACKLIST, safariNetBlacklist, "Extra entities safari nets cannot capture.");
        autoSpawnerBlacklist = c.getStringList("autoSpawner", CAT_BLACKLIST, autoSpawnerBlacklist, "Extra entities the Auto-Spawner cannot spawn.");
        grinderBlacklist = c.getStringList("grinder", CAT_BLACKLIST, grinderBlacklist, "Extra entities the Grinder ignores.");

        c.setCategoryComment(CAT_LASER, "Laser Drill ore list.");
        laserPreferMods = c.getBoolean("preferMods", CAT_LASER, laserPreferMods,
            "Swap each Laser Drill ore for the same ore dictionary ore from the first mod in 'preferredMods' that has it.");
        // 0.4.0: configs still holding the GregTech-only defaults get the new ones
        migrate(c, "preferredMods", OLD_PREFERRED_MODS, DEFAULT_PREFERRED_MODS);
        migrate(c, "extraOres", OLD_EXTRA_ORES, DEFAULT_EXTRA_ORES);
        laserPreferredMods = c.getStringList("preferredMods", CAT_LASER, DEFAULT_PREFERRED_MODS,
            "Mod ids, most preferred first. Mods that aren't installed are skipped.");
        laserExtraOres = c.getStringList("extraOres", CAT_LASER, DEFAULT_EXTRA_ORES,
            "Extra ores, as oreDictName=weight or oreDictName=weight=focusColor (0-15). Skipped if no mod adds the ore.");

        c.setCategoryComment(CAT_XP, "Experience fluid interoperability. MFR mob essence is 66.67 mB per experience point.");
        xpAcceptForeign = c.getBoolean("acceptForeign", CAT_XP, xpAcceptForeign,
            "MFR machines that use mob essence also accept the fluids in 'fluids', converted by experience value.");
        xpFluids = c.getStringList("fluids", CAT_XP, xpFluids,
            "Other experience fluids as fluidName=mBPerExperiencePoint. EnderIO and OpenBlocks liquid XP is xpjuice=20.");
        xpOutputFluid = c.getString("outputFluid", CAT_XP, xpOutputFluid,
            "Fluid the Grinder and Sewer make from experience. 'mobessence' keeps MFR's behaviour; any fluid in 'fluids' works (e.g. xpjuice).");

        c.setCategoryComment(CAT_HARVESTER, "Harvester fixes and performance limits. Changes need a restart.");
        harvesterFixGourds = c.getBoolean("fixGourdSearch", CAT_HARVESTER, harvesterFixGourds,
            "Fix MFR checking the wrong Z position when looking for pumpkins and melons next to their stems.");
        harvesterCapTreeRadius = c.getBoolean("capTreeRadius", CAT_HARVESTER, harvesterCapTreeRadius,
            "Limit how far a single tree cut may spread sideways from the trunk the Harvester found. MFR's default"
                + " (512) lets it walk through a whole forest canopy at once.");
        harvesterTreeRadius = c.getInt("treeRadius", CAT_HARVESTER, harvesterTreeRadius, 4, 512,
            "Sideways tree search radius when capTreeRadius is on. MFR's own Tree.MaxHorizontal still applies if smaller.");
        harvesterNodeBudget = c.getBoolean("nodeBudget", CAT_HARVESTER, harvesterNodeBudget,
            "Limit how many queued tree blocks one Harvester may examine in a single tick.");
        harvesterNodesPerTick = c.getInt("nodesPerTick", CAT_HARVESTER, harvesterNodesPerTick, 16, 65536,
            "Queued tree blocks examined per tick when nodeBudget is on.");

        autoSpawnerSoulVials = c.getBoolean("autoSpawnerSoulVials", CAT_BLACKLIST, autoSpawnerSoulVials,
            "The Auto-Spawner also accepts filled Ender IO soul vials (same data as a reusable safari net). Its"
                + " blacklists still apply. Needs a restart.");

        c.setCategoryComment(CAT_GRINDER, "Grinder kill handling.");
        grinderFakePlayer = c.getBoolean("fakePlayerKills", CAT_GRINDER, grinderFakePlayer,
            "Kill mobs as a fake player, so mod drops that need a player kill (and player-kill experience) work. Players"
                + " caught in a Grinder are still hurt the MFR way.");
        grinderLooting = c.getInt("looting", CAT_GRINDER, grinderLooting, 0, 10,
            "Looting level of the fake player's weapon when fakePlayerKills is on. 0 = no looting.");

        if (c.hasChanged()) c.save();
    }
}
