package mfrtweaks.compat;

import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import mfrtweaks.MFRTweaks;
import mfrtweaks.ModConfig;

/** Converts between MFR mob essence and other mods' experience fluids by experience value. */
public final class XpFluids {

    /** MFR's fixed rate (MFRLiquidMover.fillTankWithXP). */
    public static final float ESSENCE_PER_XP = 66.66666667f;

    private static final Map<Fluid, Float> RATES = new HashMap<>();
    private static Fluid essence;
    private static Fluid output;
    private static float outputRate;
    private static boolean ready;

    private XpFluids() {}

    public static void init() {
        RATES.clear();
        essence = FluidRegistry.getFluid("mobessence");
        for (String line : ModConfig.xpFluids) {
            String[] p = line.trim().split("=");
            if (p.length != 2) continue;
            Fluid f = FluidRegistry.getFluid(p[0].trim());
            if (f == null) continue;
            try {
                float r = Float.parseFloat(p[1].trim());
                if (r > 0 && f != essence) RATES.put(f, r);
            } catch (NumberFormatException ignored) {}
        }
        output = null;
        String out = ModConfig.xpOutputFluid.trim();
        if (!out.isEmpty() && !out.equals("mobessence")) {
            Fluid f = FluidRegistry.getFluid(out);
            if (f != null && RATES.containsKey(f)) {
                output = f;
                outputRate = RATES.get(f);
            } else {
                MFRTweaks.LOG.warn("xpfluids.outputFluid '{}' is not an installed fluid listed in xpfluids.fluids; using mob essence", out);
            }
        }
        ready = true;
        MFRTweaks.LOG.info("Experience fluids accepted as mob essence: {}", RATES.keySet().size());
    }

    public static Fluid essence() {
        return essence;
    }

    /** Fluid that experience should become, or null for MFR's mob essence. */
    public static Fluid outputFluid() {
        return ready ? output : null;
    }

    public static float outputRate() {
        return outputRate;
    }

    /**
     * Fills an essence tank with a foreign experience fluid. Rounds down so experience is never created, only a
     * fraction of a point lost at most.
     *
     * @return mB of the foreign fluid used, or -1 if this fluid is not an experience fluid
     */
    public static int fillConverted(IFluidTank tank, FluidStack resource, boolean doFill) {
        if (!ready || !ModConfig.xpAcceptForeign || essence == null || resource == null || resource.amount <= 0) return -1;
        Float rate = RATES.get(resource.getFluid());
        if (rate == null) return -1;
        FluidStack held = tank.getFluid();
        if (held == null || held.getFluid() != essence) return 0;
        int offered = (int) (resource.amount * ESSENCE_PER_XP / rate);
        int room = tank.fill(new FluidStack(essence, offered), false);
        int used = (int) (room * rate / ESSENCE_PER_XP);
        int made = (int) (used * ESSENCE_PER_XP / rate);
        if (used <= 0 || made <= 0) return 0;
        if (doFill) tank.fill(new FluidStack(essence, made), true);
        return used;
    }
}
