package mfrtweaks.compat;

import net.minecraft.item.ItemStack;

/**
 * Ender IO soul vials store a captured mob the same way MFR safari nets do (an "id" string plus the entity's NBT),
 * so the Auto-Spawner can read one exactly like a reusable safari net. Recognised by class name; Ender IO is not
 * needed at compile time.
 */
public final class SoulVials {

    private static final String VIAL = "crazypants.enderio.item.ItemSoulVessel";

    private SoulVials() {}

    public static boolean isFilledVial(ItemStack s) {
        return s != null && s.getItem() != null && s.getItem().getClass().getName().equals(VIAL)
            && s.getTagCompound() != null && s.getTagCompound().hasKey("id");
    }
}
