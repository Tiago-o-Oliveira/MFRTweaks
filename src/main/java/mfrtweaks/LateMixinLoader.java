package mfrtweaks;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.launchwrapper.Launch;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

/** Mixins into MFR classes; only applied when MFR is installed and the matching option is on. */
@LateMixin
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.mfrtweaks.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (!loadedMods.contains("MineFactoryReloaded")) return mixins;
        ModConfig.load(new File(new File(Launch.minecraftHome, "config"), MFRTweaks.MODID + ".cfg"));
        if (ModConfig.harvesterFixGourds || ModConfig.harvesterCapTreeRadius || ModConfig.harvesterNodeBudget)
            mixins.add("MixinTileEntityHarvester");
        if (ModConfig.grinderFakePlayer) mixins.add("MixinTileEntityGrinder");
        mixins.add("MixinTileEntityGrinderFluid");
        mixins.add("MixinTileEntityFactoryInventory");
        mixins.add("MixinMFRLiquidMover");
        if (ModConfig.autoSpawnerSoulVials) {
            mixins.add("MixinAutoSpawnerSoulVials");
            mixins.add("MixinSlotReusableSafariNet");
        }
        return mixins;
    }
}
