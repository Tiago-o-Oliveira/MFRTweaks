# MFR Tweaks (1.7.10)

An addon for **MineFactory Reloaded 2.8.2B1-201** (CoFH Core 3.1.4). It adds compatibility for other mods and fixes MFR itself through mixins. It needs MFR, CoFH Core and UniMixins (or GTNHMixins). Every other mod is optional: support for a mod switches on only if that mod is installed.

All options are in `config/mfrtweaks.cfg`. After each launch, `config/mfrtweaks-report.txt` lists everything this addon registered with MFR.

## Compatibility

* **Automatic farm support**: at the end of loading, any of these that no mod has registered with MFR yet is added:
  * logs (`BlockLog` subclasses and `logWood` ore-dictionary blocks) and leaves (`BlockLeaves` subclasses and `treeLeaves` blocks), for the Harvester;
  * saplings (`BlockSapling` subclasses and `treeSapling` items), for the Planter and Fertilizer;
  * crops (`BlockCrops` subclasses), for the Harvester (once no longer growable) and the Fertilizer;
  * seed items, for the Planter.

  Blocks that mods already register with MFR keep their own handlers. This applies to Natura, Tinkers' Construct (oreberries), Witchery, Extra Utilities, Pam's HarvestCraft, Thaumcraft, IC2, Forestry and Twilight Forest. Leaf-like blocks that are also plantable, such as berry bushes, are never treated as leaves. Blocks that have a tile entity are skipped. To skip anything else, add its registry name to `autoBlacklist`.
* **Biomes O' Plenty** (it has no MFR support of its own):
  * logs, leaves, giant flower petals and saplings;
  * bamboo, harvested like sugar cane;
  * apples and persimmons, picked by the Fruit Picker without destroying the leaves.
* **Et Futurum Requiem** (it has no MFR support of its own). The automatic pass already covers EFR's logs, leaves, saplings (cherry, mangrove), beetroot and beetroot seeds. The explicit support adds:
  * sweet berry bushes: the Harvester and the Fruit Picker pick ripe berries and leave the bush at its first growth stage, the same as right-clicking. The Planter plants sweet berries.
  * glow berries on cave vines, for the Fruit Picker;
  * bamboo, harvested like sugar cane and planted from bamboo items;
  * crimson and warped fungi: the Planter places them, the Fertilizer grows them into huge fungi on matching nylium, and the Harvester cuts the stems, wart blocks and shroomlights;
  * the Fertilizer works on everything EFR lets you bone-meal (moss, nylium, pink petals, bamboo, berries, fungi);
  * brown mooshrooms are ranched like red ones;
  * mud is added as a Sludge Boiler drop, and ancient debris to the Laser Drill (black focus, small weight). Both weights are configurable, and 0 turns them off.
* **Netherlicious** (no MFR support of its own; its seeds plant through their own code, so the automatic pass can't see them):
  * crimson, warped and soggy wart: harvested when ripe, planted from wart items on soul sand, soul soil, soul farmland, nylium or wart blocks;
  * abyssal oat and devilish maize: harvested, planted on soul farmland, fertilized;
  * ghastly gourds: harvested like pumpkins, with stems that can be fertilized;
  * hellder berries: picked by the Harvester and the Fruit Picker without breaking the bush;
  * infernal reed: harvested like sugar cane;
  * fungi: the Planter places them; the Harvester cuts huge fungi, including stems, wart blocks and shroomlights; the Fertilizer works on nylium.
* **Botania**: the Harvester picks mystical flowers and glimmering mushrooms, and the Planter replants them in the same colour. Functional flowers are never touched. Mystical flowers are deliberately kept away from the Fertilizer, because bone meal turns them into tall flowers, and those drop nothing.
* **Thaumcraft**: MFR already supports its trees, plants, mana beans, pechs and golems. The one fix is that the Harvester no longer cuts Ethereal Blooms, which players plant to clean taint. Shimmerleaf, cinderpearl and vishroom are still harvested.
* **Twilight Forest**: MFR already supports its trees, plants and bighorn sheep. The fix: mini-bosses and boss parts that have no boss health bar now get the boss blacklists through `extraBosses`. Among these are the Minoshroom, Knight Phantom, Alpha Yeti, King Spider and Hydra/Naga parts. Previously the Minoshroom could be caught in a safari net, and the Auto-Spawner had no TF boss blacklist at all.
* **Thaumic Tinkerer**: the Planter plants infused seeds through the seed's own code, so the crop keeps its aspect and the soil becomes infused farmland, the same as planting by hand. Without this, the automatic pass would plant them as plain crops.
* **Bone meal rules**: every Fertilizer handler this addon registers fires Forge's bone meal event first, the same as a player using bone meal. Mods that forbid bone meal on their plants (Thaumic Tinkerer's infused crops by default), or handle it themselves, are respected. MFR's own handler skips that event.
* **Ranching mod animals**: MFR's Rancher only recognises the exact vanilla class. Any mod animal that extends a cow, sheep, chicken, squid or mooshroom is now ranched the same way. Animals whose mod changes what right-clicking them does are skipped; for example, Twilight Forest deer refuse buckets, so the Rancher won't milk them.
* **Ender IO soul vials in the Auto-Spawner**: a filled soul vial stores a mob the same way a reusable safari net does, so the Auto-Spawner accepts one in its slot, both by hand and through pipes. Its blacklists still apply. The option is `autoSpawnerSoulVials`.
* **Boss blacklists**: every entity with a boss health bar is kept out of safari nets, the Auto-Spawner and the Grinder. You can add more entity names in the config.
* **Laser Drill**:
  * each ore is swapped for the same ore-dictionary ore from the most preferred installed mod (GregTech, then Thermal Foundation, Metallurgy, IC2, Mekanism);
  * ores MFR doesn't list are added when some mod provides them: GregTech's, all of Metallurgy 4's (overworld, nether, end and utility; rarer metals get lower weights and each has a focus colour), Applied Energistics' charged certus quartz and Draconic Evolution's draconium;
  * weights and focus colours are configurable. Configs from 0.3.0 that were never edited are updated to the new lists automatically; edited ones are left alone.
* **Experience fluids**: the Auto-Enchanter, Auto-Spawner, Auto-Anvil, Auto-Disenchanter and Block Smasher accept EnderIO/OpenBlocks `xpjuice`, converted by experience value (20 mB of xpjuice = 66.67 mB of essence). The conversion rounds down, so it never creates experience. You can also make the Grinder and Sewer output `xpjuice` instead of mob essence.

## Fixes (mixins)

* **Harvester**:
  * Pumpkins and melons south of a stem are found again. MFR used the X offset for Z, so north–south gourds were missed.
  * One tree cut no longer spreads up to 512 blocks through a connected forest canopy. It is capped at `treeRadius` (24 by default) around the trunk.
  * The tree search is limited to `nodesPerTick` queued blocks per tick. When the limit is hit, the Harvester continues on the next tick instead of idling.
* **Grinder**: mobs are killed by a fake player (`[MFR Grinder]`) instead of an anonymous damage source. Drops and experience that need a player kill now work, and an optional looting level is available. Players caught in a Grinder are still damaged the MFR way, so PvP settings are respected.

Every fix can be turned off in the config.

## Not included

* **RF→EU power**: the pack powers MFR with RF.
* **RedNet ↔ OpenComputers**: OpenComputers already supports MFR RedNet as bundled redstone.

## Building

Uses the GTNH RetroFuturaGradle template: run `./gradlew build`. MFR and CoFH Core are fetched from Curse Maven and deobfuscated at build time. `stubs/compile-stubs.jar` contains two empty interfaces (AE2 `ICrankable`, BuildCraft `IPipeConnection`). MFR's classes declare these interfaces, so javac needs them; they are used at compile time only.

## Credits

Written by Claude (Anthropic) for Tiago Oliveira's modpack.


MineFactory Reloaded is by PowerCrystals, skyboy and contributors. Some ideas come from Industrial Foregoing (MIT). This addon contains none of MFR's code.

## License

MIT (see LICENSE). MineFactory Reloaded, CoFH Core and the mods it supports keep their own licenses; none of their code is included.
