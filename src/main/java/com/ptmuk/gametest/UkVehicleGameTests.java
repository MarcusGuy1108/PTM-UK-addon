package com.ptmuk.gametest;

import com.ptmuk.PtmUk;
import com.ptmuk.bus.DoubleDeckerBus;
import com.ptmuk.bus.UkBuses;
import com.rinventor.ptm2.objects.entities.vehicle.Vehicle;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Every bus and car can be made, ticks, and seats its driver at the right height. The vehicles
 * extend PTM2's own classes, so a PTM2 update can break them without anything else noticing.
 */
@GameTestHolder(PtmUk.MOD_ID)
@PrefixGameTestTemplate(false)
public final class UkVehicleGameTests {
    private UkVehicleGameTests() {
    }

    @GameTest(template = "empty5x4x5")
    public static void vehiclesSpawnAndSeatADriver(GameTestHelper helper) {
        helper.assertTrue(UkBuses.TYPES.size() == 7, "expected 7 vehicles, had " + UkBuses.TYPES.size());
        UkBuses.TYPES.forEach((code, type) -> {
            Vehicle v = type.get().create(helper.getLevel());
            helper.assertTrue(v != null, code + " wasn't made");
            Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2)));
            v.moveTo(at.x, at.y, at.z, 0, 0);
            v.setNoGravity(true);
            helper.assertTrue(helper.getLevel().addFreshEntity(v), code + " didn't spawn");
            v.tick();
            Player player = helper.makeMockPlayer();
            player.moveTo(at.x, at.y, at.z);
            helper.assertTrue(player.startRiding(v, true), code + " can't be ridden");
            v.positionRider(player);
            double up = player.getY() - v.getY();
            // the driver's feet: near the cab floor in a bus, on the car's own floor in the car
            boolean ok = v instanceof DoubleDeckerBus ? up > 0.3 && up < 0.8 : Math.abs(up) < 0.1;
            PtmUk.LOGGER.info("{} seats its driver {} above the ground, {} seats", code, up, v.getSeats().size());
            helper.assertTrue(ok, code + " seats its driver " + up + " above the ground");
            player.stopRiding();
            v.discard();
        });
        helper.succeed();
    }
}
