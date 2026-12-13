package mfrtweaks.compat;

import java.util.Random;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.player.BonemealEvent;

import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.eventhandler.Event;
import powercrystals.minefactoryreloaded.api.FertilizerType;
import powercrystals.minefactoryreloaded.farmables.fertilizables.FertilizableIGrowable;

/**
 * MFR's IGrowable fertilizer grows the plant directly, skipping Forge's bone meal event, so mods that forbid or
 * handle bone meal themselves (e.g. Thaumic Tinkerer's infused crops) are bypassed. This posts the event first, as
 * a fake player using bone meal would: cancelled means no growth, ALLOW means the mod already handled it.
 */
public class RespectfulFertilizable extends FertilizableIGrowable {

    private static final GameProfile PROFILE = new GameProfile(
        UUID.fromString("9a1f3c52-0d7e-4c61-8b0e-5e2d4f6a7b13"), "[MFR Fertilizer]");

    public RespectfulFertilizable(Block block) {
        super(block);
    }

    @Override
    public boolean fertilize(World world, Random rand, int x, int y, int z, FertilizerType type) {
        if (world instanceof WorldServer) {
            BonemealEvent event = new BonemealEvent(FakePlayerFactory.get((WorldServer) world, PROFILE), world,
                world.getBlock(x, y, z), x, y, z);
            if (MinecraftForge.EVENT_BUS.post(event)) return false;
            if (event.getResult() == Event.Result.ALLOW) return true;
        }
        return super.fertilize(world, rand, x, y, z, type);
    }
}
