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

    @SuppressWarnings("unchecked")
    public static void register(Report report) {
        Map<Class<? extends EntityLivingBase>, IFactoryRanchable> ranchables = MFRRegistry.getRanchables();
        for (Object o : EntityList.classToStringMapping.keySet()) {
            if (!(o instanceof Class) || !EntityLivingBase.class.isAssignableFrom((Class<?>) o)) continue;
            Class<? extends EntityLivingBase> c = (Class<? extends EntityLivingBase>) o;
            if (ranchables.containsKey(c)) continue;
            for (Class<?> s = c.getSuperclass(); s != null && EntityLivingBase.class.isAssignableFrom(s); s = s.getSuperclass()) {
                IFactoryRanchable parent = ranchables.get(s);
                if (parent != null) {
                    MFRRegistry.registerRanchable(new RanchableSubclass(c, parent));
                    report.add("Rancher: subclasses", EntityList.classToStringMapping.get(c) + " ranched as " + s.getSimpleName());
                    break;
                }
            }
        }
    }
}
