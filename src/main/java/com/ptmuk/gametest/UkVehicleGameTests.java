package com.ptmuk.gametest;

import com.ptmuk.PtmUk;
import com.ptmuk.bus.DoubleDeckerBus;
import com.ptmuk.bus.UkBuses;
import com.rinventor.ptm2.dimension.physical.VehicleUtils;
import com.rinventor.ptm2.objects.entities.vehicle.Vehicle;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * PTM2 can make every bus and car, they tick, and riders sit at each seat's own height. The
 * vehicles extend PTM2's own classes, so a PTM2 update can break them without anything else
 * noticing.
 */
@GameTestHolder(PtmUk.MOD_ID)
@PrefixGameTestTemplate(false)
public final class UkVehicleGameTests {
    /** The heels and the top of the head of a sitting player, above the height of the seat they're in. */
    private static final double HEELS = 0.477, HEAD = 1.875;

    private UkVehicleGameTests() {
    }

    @GameTest(template = "empty5x4x5")
    public static void vehiclesSpawnAndSeatRiders(GameTestHelper helper) {
        helper.assertTrue(UkBuses.TYPES.size() == 7, "expected 7 vehicles, had " + UkBuses.TYPES.size());
        Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2)));
        UkBuses.TYPES.forEach((code, type) -> {
            // what PTM2 does when one's placed; scheduled services find and make theirs the same way
            List<Vehicle> made = VehicleUtils.spawnVehicleSections(helper.getLevel(), code, at.x, at.y, at.z, 0, false, false, "TEST");
            helper.assertTrue(made.size() == 1 && made.get(0).getType() == type.get(), code + ": PTM2 made " + made);
            Vehicle v = made.get(0);
            v.setNoGravity(true);
            v.tick();
            Player player = helper.makeMockPlayer();
            for (int seat = 0; seat < v.getSeats().size(); seat++) {
                v.startRiding(player, seat);
                helper.assertTrue(player.getVehicle() == v && v.passengerSeatIndex(player) == seat, code + ": can't sit in seat " + seat);
                v.positionRider(player);
                double up = player.getY() - v.getY(), wanted = v.getSeats().get(seat).getHeightOffset();
                helper.assertTrue(Math.abs(up - wanted) < 0.01, code + " seat " + seat + ": rider at " + up + ", seat at " + wanted);
                // no head through the roof, and no feet hanging out underneath
                double heels = up + HEELS, head = up + HEAD;
                helper.assertTrue(heels > 0.15 && head < v.height, code + " seat " + seat + ": rider from " + heels + " to " + head
                        + " in a vehicle " + v.height + " high");
                if (seat == 0) {
                    // a bus driver's feet are near the cab floor; a car's driver sits as low as its passengers
                    boolean ok = v instanceof DoubleDeckerBus ? up > 0.3 && up < 0.8 : up < 0;
                    helper.assertTrue(ok && v.driver() == player, code + ": driver at " + up + ", " + v.driver());
                    PtmUk.LOGGER.info("{}: driver {} above the ground, {} seats, {} high", code, up, v.getSeats().size(), v.height);
                }
                player.stopRiding();
            }
            v.discard();
        });
        helper.succeed();
    }
}
