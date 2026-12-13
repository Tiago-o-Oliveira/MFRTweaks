package mfrtweaks.compat;

import java.util.Map;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;

import powercrystals.minefactoryreloaded.MFRRegistry;
import powercrystals.minefactoryreloaded.api.IFactoryRanchable;

/**
 * MFR's Rancher looks handlers up by the entity's exact class, so a mod animal that extends EntityCow (or a sheep,
 * chicken, squid or mooshroom) is ignored. Give each such subclass its nearest registered ancestor's handler.
 */
public final class Ranchables {

    private Ranchables() {}

    /** Does this class itself change what right-clicking the animal does (milking, shearing, bowls)? */
    private static boolean overridesInteract(Class<?> c) {
        for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
            String n = m.getName();
            if ((n.equals("interact") || n.equals("func_70085_c")) && m.getParameterTypes().length == 1
                && net.minecraft.entity.player.EntityPlayer.class.isAssignableFrom(m.getParameterTypes()[0])) return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static void register(Report report) {
        Map<Class<? extends EntityLivingBase>, IFactoryRanchable> ranchables = MFRRegistry.getRanchables();
        for (Object o : EntityList.classToStringMapping.keySet()) {
            if (!(o instanceof Class) || !EntityLivingBase.class.isAssignableFrom((Class<?>) o)) continue;
            Class<? extends EntityLivingBase> c = (Class<? extends EntityLivingBase>) o;
            if (ranchables.containsKey(c)) continue;
            boolean customInteract = overridesInteract(c);
            for (Class<?> s = c.getSuperclass(); s != null && EntityLivingBase.class.isAssignableFrom(s); s = s.getSuperclass()) {
                IFactoryRanchable parent = ranchables.get(s);
                if (parent == null) {
                    customInteract |= overridesInteract(s);
                    continue;
                }
                if (customInteract) {
                    // e.g. Twilight Forest deer extend cows but refuse buckets; respect the mod's own rules
                    report.add("Rancher: subclasses skipped (own right-click behaviour)", EntityList.classToStringMapping.get(c) + "");
                    break;
                }
                MFRRegistry.registerRanchable(new RanchableSubclass(c, parent));
                report.add("Rancher: subclasses", EntityList.classToStringMapping.get(c) + " ranched as " + s.getSimpleName());
                break;
            }
        }
    }
}
