package mfrtweaks.compat;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;

import powercrystals.minefactoryreloaded.api.IFactoryRanchable;
import powercrystals.minefactoryreloaded.api.RanchedItem;

/** Ranches a mod animal with the handler of the vanilla animal it extends (MFR looks up the exact class only). */
public class RanchableSubclass implements IFactoryRanchable {

    private final Class<? extends EntityLivingBase> entity;
    private final IFactoryRanchable parent;

    public RanchableSubclass(Class<? extends EntityLivingBase> entity, IFactoryRanchable parent) {
        this.entity = entity;
        this.parent = parent;
    }

    @Override
    public Class<? extends EntityLivingBase> getRanchableEntity() {
        return entity;
    }

    @Override
    public List<RanchedItem> ranch(World world, EntityLivingBase e, IInventory rancher) {
        return parent.ranch(world, e, rancher);
    }
}
