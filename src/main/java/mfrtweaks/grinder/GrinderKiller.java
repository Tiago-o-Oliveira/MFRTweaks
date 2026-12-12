package mfrtweaks.grinder;

import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.mojang.authlib.GameProfile;

import mfrtweaks.ModConfig;
import powercrystals.minefactoryreloaded.core.GrindingDamage;
import powercrystals.minefactoryreloaded.tile.machine.TileEntityGrinder;

/**
 * Makes Grinder kills count as player kills. Mods often give their special drops (and vanilla gives full
 * experience) only when a player is the killer; MFR's own damage source has no attacker, so those drops were lost.
 */
public final class GrinderKiller {

    public static final GameProfile PROFILE = new GameProfile(
        UUID.fromString("5f1c0d4e-6d0c-4b7a-9e3f-6d66722d4d46"), "[MFR Grinder]");

    private static final WeakHashMap<WorldServer, PlayerDamage> SOURCES = new WeakHashMap<>();

    private GrinderKiller() {}

    public static boolean kill(TileEntityGrinder grinder, EntityLivingBase target, DamageSource mfrSource, float amount) {
        // Players are left to MFR: a player attacker would be blocked whenever PvP is off.
        if (target instanceof EntityPlayer || !(grinder.getWorldObj() instanceof WorldServer)) {
            return target.attackEntityFrom(mfrSource, amount);
        }
        WorldServer world = (WorldServer) grinder.getWorldObj();
        FakePlayer player = FakePlayerFactory.get(world, PROFILE);
        // Sit at the machine, so mobs that turn on their attacker (zombie pigmen, wolves) look there.
        player.setPosition(grinder.xCoord + 0.5, grinder.yCoord + 0.5, grinder.zCoord + 0.5);
        ItemStack weapon = null;
        if (ModConfig.grinderLooting > 0) {
            weapon = new ItemStack(Items.iron_sword);
            weapon.addEnchantment(Enchantment.looting, ModConfig.grinderLooting);
        }
        ItemStack previous = player.inventory.mainInventory[player.inventory.currentItem];
        player.inventory.mainInventory[player.inventory.currentItem] = weapon;
        try {
            PlayerDamage source = SOURCES.get(world);
            if (source == null || source.player != player) {
                source = new PlayerDamage(player);
                SOURCES.put(world, source);
            }
            return target.attackEntityFrom(source, amount);
        } finally {
            player.inventory.mainInventory[player.inventory.currentItem] = previous;
        }
    }

    /** MFR's grinder damage (unblockable, same death messages) with the fake player as the attacker. */
    static final class PlayerDamage extends GrindingDamage {

        final FakePlayer player;

        PlayerDamage(FakePlayer player) {
            super("mfr.grinder");
            this.player = player;
        }

        @Override
        public Entity getEntity() {
            return player;
        }

        @Override
        public Entity getSourceOfDamage() {
            return player;
        }
    }
}
