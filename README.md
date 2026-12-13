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
* **Ranching mod animals**: MFR's Rancher only recognises the exact vanilla class. Any mod animal that extends a cow, sheep, chicken, squid or mooshroom is now ranched the same way.
* **Boss blacklists**: every entity with a boss health bar is kept out of safari nets, the Auto-Spawner and the Grinder. You can add more entity names in the config.
* **Laser Drill**: each ore is swapped for the same ore-dictionary ore from a preferred mod (`gregtech` by default). GregTech ores that MFR does not list are added, but only if some mod provides them. Weights and focus colours are configurable.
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

MineFactory Reloaded is by PowerCrystals, skyboy and contributors. Some ideas come from Industrial Foregoing (MIT). This addon contains none of MFR's code.
