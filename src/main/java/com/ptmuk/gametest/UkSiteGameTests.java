package com.ptmuk.gametest;

import com.ptmuk.PtmUk;
import com.ptmuk.road.layout.Layout;
import com.ptmuk.road.layout.SiteLayout;
import com.ptmuk.road.layout.Terrain;
import com.ptmuk.road.plan.RoadPlan;
import com.ptmuk.road.plan.RoadStyle;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * The Road Planner's sites, laid out on flat ground with a road coming up to the south edge:
 * the road becomes the way in, the car park gets its bays and wide bays, the retail park its
 * shop units and canopy, and the drive-thru its restaurant, order point and lane arrows.
 */
@GameTestHolder(PtmUk.MOD_ID)
@PrefixGameTestTemplate(false)
public final class UkSiteGameTests {
    private UkSiteGameTests() {
    }

    private static SiteLayout lay(RoadPlan.SiteType type, int w, int d) {
        RoadPlan plan = new RoadPlan();
        plan.addSite(type, 0, 0, w - 1, d - 1);
        RoadPlan.Node a = plan.addNode(w / 2, d + 30), b = plan.addNode(w / 2, d - 2);
        plan.addSegment(a.id, b.id, RoadStyle.mainRoad());
        Layout l = Layout.of(plan, Terrain.flat(64));
        return l.sites.get(0);
    }

    private static int count(SiteLayout sl, SiteLayout.ItemType t) {
        return (int) sl.items.stream().filter(i -> i.type() == t).count();
    }

    @GameTest(template = "empty5x4x5")
    public static void flatsAdaptToFrontageAndParkingSpace(GameTestHelper helper) {
        for (int front = 0; front < 4; front++) {
            for (int w : new int[]{18, 24, 25, 27, 33, 50, 52, 58, 75, 99}) {
                for (int d : new int[]{17, 18, 19, 32, 44, 45, 64, 99}) {
                    RoadPlan plan = new RoadPlan();
                    var site = plan.addSite(RoadPlan.SiteType.FLATS, 0, 0,
                            (front % 2 == 0 ? w : d) - 1, (front % 2 == 0 ? d : w) - 1);
                    site.front = front;
                    Layout layout = Layout.of(plan.copy(), Terrain.flat(64));
                    boolean fits = w >= 25 && d >= 19 || w >= 27 && d >= 18;
                    helper.assertTrue(fits == !layout.buildings.isEmpty(), "Incorrect fit at " + w + " x " + d);
                    for (var building : layout.buildings) {
                        var f = building.frame();
                        var entry = com.ptmuk.building.PrefabCatalog.get(SiteLayout.UNITS.get(building.brand()));
                        helper.assertTrue(f.width() == entry.width() && f.depth() == entry.depth()
                                && f.x0() >= 0 && f.z0() >= 0 && f.x1() <= site.x1 && f.z1() <= site.z1,
                                "Out of bounds " + building);
                    }
                }
            }
        }
        SiteLayout large = lay(RoadPlan.SiteType.FLATS, 50, 55);
        helper.assertTrue(large.bayCount() > 0 && count(large, SiteLayout.ItemType.BENCH) == 2, "parking and benches");
        helper.succeed();
    }

    @GameTest(template = "empty5x4x5")
    public static void carParkLaysOutBaysAndAWayIn(GameTestHelper helper) {
        SiteLayout sl = lay(RoadPlan.SiteType.CAR_PARK, 60, 48);
        helper.assertTrue(sl.warning == null, "unexpected warning: " + sl.warning);
        helper.assertTrue(sl.frame.front() == 0, "the road side should be south, was " + sl.frame.front());
        helper.assertTrue(sl.entrances.size() == 1 && sl.entrances.get(0).side() == 0, "one way in, on the road side");
        helper.assertTrue(sl.bayCount() >= 30, "too few bays: " + sl.bayCount());
        helper.assertTrue(count(sl, SiteLayout.ItemType.DISABLED_BAY) == 2, "two disabled bays");
        helper.assertTrue(count(sl, SiteLayout.ItemType.EV_BAY) == count(sl, SiteLayout.ItemType.EV_CHARGER), "a charger per EV bay");
        // the way in is open tarmac right through the verge
        int mid = sl.entrances.get(0).at();
        for (int v = 0; v < 3; v++) {
            helper.assertTrue(sl.kind[sl.at(mid, v)] == Layout.ROAD, "the way in is blocked at v=" + v);
        }
        helper.succeed();
    }

    @GameTest(template = "empty5x4x5")
    public static void retailParkHasShopsAndACanopy(GameTestHelper helper) {
        SiteLayout sl = lay(RoadPlan.SiteType.RETAIL_PARK, 72, 70);
        helper.assertTrue(sl.warning == null, "unexpected warning: " + sl.warning);
        long units = sl.buildings.stream().filter(b -> b.kind().equals("unit")).count();
        helper.assertTrue(units == 3, "expected 3 shop units, got " + units);
        helper.assertTrue(sl.buildings.stream().anyMatch(b -> b.kind().equals("canopy")), "no canopy");
        helper.assertTrue(sl.bayCount() >= 20, "too few bays: " + sl.bayCount());
        helper.assertTrue(count(sl, SiteLayout.ItemType.TROLLEYS) == 3, "trolleys by each door");
        helper.succeed();
    }

    @GameTest(template = "empty5x4x5")
    public static void driveThruHasALaneRoundTheRestaurant(GameTestHelper helper) {
        SiteLayout sl = lay(RoadPlan.SiteType.DRIVE_THRU, 36, 44);
        helper.assertTrue(sl.warning == null, "unexpected warning: " + sl.warning);
        helper.assertTrue(sl.buildings.size() == 1 && sl.buildings.get(0).kind().equals("drive_thru"), "no restaurant");
        helper.assertTrue(count(sl, SiteLayout.ItemType.ORDER_POINT) == 1 && count(sl, SiteLayout.ItemType.MENU_BOARD) == 1,
                "no order point and menu board");
        int arrows = 0;
        for (byte m : sl.mark) {
            arrows += m == Layout.M_ARROW ? 1 : 0;
        }
        helper.assertTrue(arrows >= 4, "too few arrows round the lane: " + arrows);
        // too small: a car park instead, with a warning
        SiteLayout small = lay(RoadPlan.SiteType.DRIVE_THRU, 20, 20);
        helper.assertTrue(small.warning != null && small.buildings.isEmpty(), "a tiny drive-thru should fall back to a car park");
        helper.succeed();
    }

    @GameTest(template = "empty5x4x5")
    public static void paradeFillsTheFrontageWithShops(GameTestHelper helper) {
        SiteLayout sl = lay(RoadPlan.SiteType.PARADE, 64, 30);
        helper.assertTrue(sl.buildings.size() >= 5, "a 64-wide parade should have at least 5 shops, had " + sl.buildings.size());
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, total = 0;
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (SiteLayout.Building b : sl.buildings) {
            helper.assertTrue(b.kind().equals("prefab") && b.v0() == 0, "shops stand at the front of the site");
            for (int u = b.u0(); u <= b.u1(); u++) {
                helper.assertTrue(seen.add(u), "two shops overlap at " + u);
            }
            var e = com.ptmuk.building.PrefabCatalog.get(SiteLayout.UNITS.get(b.brand()));
            helper.assertTrue(e != null && b.u1() - b.u0() + 1 == e.width() && b.v1() - b.v0() + 1 == e.depth(), "a shop's plot isn't its size");
            lo = Math.min(lo, b.u0());
            hi = Math.max(hi, b.u1());
            total += e.width();
        }
        helper.assertTrue(lo >= 0 && hi < 64 && hi - lo + 1 == total, "the shops should be side by side within the site");
        helper.assertTrue(64 - total < 9, "room for another shop was left over: " + (64 - total));
        RoadPlan other = new RoadPlan();
        RoadPlan.Site st = other.addSite(RoadPlan.SiteType.PARADE, 0, 0, 63, 29);
        st.brand = 3;
        RoadPlan.Node a = other.addNode(32, 60), b = other.addNode(32, 28);
        other.addSegment(a.id, b.id, RoadStyle.mainRoad());
        SiteLayout mix = Layout.of(other, Terrain.flat(64)).sites.get(0);
        helper.assertTrue(mix.buildings.get(0).brand() != sl.buildings.get(0).brand(), "shuffling should change the shops");
        helper.succeed();
    }

    /**
     * A grid town over 400 x 260: a High Street with shop parades in the middle, named side
     * streets, rows of houses everywhere else, a church, pub and surgery, all as checked below.
     */
    @GameTest(template = "empty5x4x5")
    public static void laysOutAGridTown(GameTestHelper helper) {
        checkTown(helper, false, 400, 260);
    }

    /** The same of winding streets, on a bigger site (side streets need room to wind). */
    @GameTest(template = "empty5x4x5")
    public static void laysOutAWindingTown(GameTestHelper helper) {
        checkTown(helper, true, 520, 420);
    }

    /**
     * A big winding town: traffic lights at several junctions, trees in its green spaces, and
     * streets out into every part of it (nowhere much more than a street's gardens away from one).
     */
    @GameTest(template = "empty5x4x5")
    public static void bigTownHasLightsTreesAndFillsOut(GameTestHelper helper) {
        int w = 900, d = 700;
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, w - 1, d - 1);
        com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(1));
        long lights = plan.nodes.stream().filter(n -> n.junction == RoadPlan.Junction.SIGNALS).count();
        helper.assertTrue(lights >= 3, "only " + lights + " traffic light junctions in a big town");
        Layout l = Layout.of(plan, Terrain.flat(64));
        long trees = l.fixtures.stream().filter(f -> f.type() == Layout.FixtureType.PARK_TREE).count();
        helper.assertTrue(trees >= 50, "only " + trees + " trees in the green spaces");
        boolean[] road = new boolean[w * d];
        for (int z = 0; z < d; z++) {
            for (int x = 0; x < w; x++) {
                int idx = l.index(x, z);
                road[z * w + x] = idx >= 0 && l.kind[idx] == Layout.ROAD;
            }
        }
        int near = 0, all = 0;
        for (int z = 0; z < d; z += 8) {
            for (int x = 0; x < w; x += 8) {
                all++;
                search:
                for (int dz = -60; dz <= 60; dz += 4) {
                    for (int dx = -60; dx <= 60; dx += 4) {
                        int xx = x + dx, zz = z + dz;
                        if (xx >= 0 && zz >= 0 && xx < w && zz < d && dx * dx + dz * dz <= 3600 && road[zz * w + xx]) {
                            near++;
                            break search;
                        }
                    }
                }
            }
        }
        helper.assertTrue(near >= all * 0.9, "only " + near + " of " + all + " places in the town are near a street");
        helper.succeed();
    }

    /**
     * Districts drawn over a town before it's laid out: shops only along the high street's streets,
     * only detached houses in a district of them, nothing in the park, a retail park with a way in
     * in the shopping district, and a dual carriageway with a roundabout (joined to the town's
     * streets) in the motorway junction; and the main road through a main road district drawn off
     * to one side of a town.
     */
    @GameTest(template = "empty5x4x5")
    public static void districtsSayWhatGoesWhere(GameTestHelper helper) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, 759, 519);
        RoadPlan.Site high = district(plan, RoadPlan.District.HIGH_STREET, 250, 170, 470, 330);
        RoadPlan.Site park = district(plan, RoadPlan.District.PARK, 500, 20, 640, 140);
        RoadPlan.Site shops = district(plan, RoadPlan.District.SHOPPING, 520, 380, 690, 500);
        RoadPlan.Site junction = district(plan, RoadPlan.District.JUNCTION, 0, 380, 200, 519);
        RoadPlan.Site houses = district(plan, RoadPlan.District.HOUSES, 0, 0, 200, 200);
        houses.houses = 2;
        String said = com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(1));
        helper.assertTrue(said.startsWith("Laid out"), said);
        long inHigh = 0;
        for (RoadPlan.Site st : plan.sites) {
            double cx = (st.x0 + st.x1 + 1) / 2.0, cz = (st.z0 + st.z1 + 1) / 2.0;
            if (!st.type.ground()) {
                continue;
            }
            if (high.contains(st.x0, st.z0) && high.contains(st.x1, st.z1)) {         // (one across its edge can be either)
                helper.assertTrue(st.type == RoadPlan.SiteType.PARADE || st.type == RoadPlan.SiteType.CIVIC, "a " + st.type + " in the high street at " + st.x0 + "," + st.z0 + "-" + st.x1 + "," + st.z1 + " front " + st.front);
                inHigh += st.type == RoadPlan.SiteType.PARADE ? 1 : 0;
            }
            helper.assertTrue(!(houses.contains(st.x0, st.z0) && houses.contains(st.x1, st.z1)) || st.type == RoadPlan.SiteType.DETACHED,
                    "a " + st.type + " among the detached houses");
            helper.assertTrue(st.x1 < park.x0 || st.x0 > park.x1 || st.z1 < park.z0 || st.z0 > park.z1, "a " + st.type + " in the park");
        }
        helper.assertTrue(inHigh >= 4, "only " + inHigh + " shop parades in the high street");
        RoadPlan.Site retail = plan.sites.stream().filter(st -> st.type == RoadPlan.SiteType.RETAIL_PARK).findFirst().orElse(null);
        helper.assertTrue(retail != null && shops.contains(retail.x0, retail.z0), "no retail park in the shopping district");
        Layout l = Layout.of(plan, Terrain.flat(64));
        SiteLayout rp = l.sites.stream().filter(sl -> sl.site == retail).findFirst().orElse(null);
        helper.assertTrue(rp != null && rp.bayCount() > 20 && rp.warning == null, "the retail park has no way in: " + (rp == null ? "-" : rp.warning));
        RoadPlan.Node ring = plan.nodes.stream().filter(n -> n.junction == RoadPlan.Junction.ROUNDABOUT && junction.contains(n.x, n.z)).findFirst().orElse(null);
        helper.assertTrue(ring != null && plan.segmentsAt(ring.id).size() >= 2, "no roundabout in the motorway junction");
        helper.assertTrue(plan.segmentsAt(ring.id).stream().anyMatch(sg -> sg.style.dual), "no dual carriageway at the roundabout");
        helper.assertTrue(plan.segmentsAt(ring.id).stream().anyMatch(sg -> !sg.style.dual), "the roundabout isn't joined to the town");
        // a main road district along the top of a town: the main road runs through it
        RoadPlan plan2 = new RoadPlan();
        RoadPlan.Site town2 = plan2.addSite(RoadPlan.SiteType.TOWN, 0, 0, 599, 399);
        RoadPlan.Site main = district(plan2, RoadPlan.District.MAIN_ROAD, 0, 40, 599, 110);
        com.ptmuk.road.layout.TownLayout.layOut(plan2, town2, net.minecraft.util.RandomSource.create(2));
        long through = plan2.segments.stream().filter(sg -> "High Street".equals(sg.name)).filter(sg -> {
            RoadPlan.Node a = plan2.node(sg.a);
            return main.contains(a.x, a.z);
        }).count();
        long all = plan2.segments.stream().filter(sg -> "High Street".equals(sg.name)).count();
        helper.assertTrue(all > 0 && through >= all * 0.6, "the main road should run through its district: " + through + " of " + all);
        helper.succeed();
    }

    /**
     * Districts drawn without a town round them, side by side with gaps between (one drawn round,
     * one an L of two boxes): laid out together as one town shaped to them, shops in the high
     * street, houses in the houses, a retail park in the shopping, nothing left to lay out, and
     * nothing outside them and the gaps between.
     */
    @GameTest(template = "empty5x4x5")
    public static void districtsMakeTheirOwnTown(GameTestHelper helper) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site high = district(plan, RoadPlan.District.HIGH_STREET, 0, 0, 399, 159);
        RoadPlan.Site houses = district(plan, RoadPlan.District.HOUSES, 0, 175, 399, 399);
        RoadPlan.Site houses2 = district(plan, RoadPlan.District.HOUSES, 410, 175, 639, 399);
        RoadPlan.Site shops = district(plan, RoadPlan.District.SHOPPING, 410, 0, 639, 165);
        shops.outline = new int[]{410, 0, 640, 0, 640, 166, 410, 166};
        RoadPlan.Site far = district(plan, RoadPlan.District.HOUSES, 2000, 0, 2299, 199);
        houses.houses = 0;
        String said = com.ptmuk.road.layout.TownLayout.layOutAll(plan, net.minecraft.util.RandomSource.create(3));
        helper.assertTrue(said != null && said.startsWith("Laid out"), "laying out: " + said);
        helper.assertTrue(plan.sites.stream().noneMatch(st -> st.type == RoadPlan.SiteType.DISTRICT || st.type == RoadPlan.SiteType.TOWN),
                "districts left to lay out");
        java.util.List<RoadPlan.Site> greens = plan.sites.stream().filter(st -> st.type == RoadPlan.SiteType.GREEN).toList();
        helper.assertTrue(greens.size() == 2, greens.size() + " towns from two lots of districts");
        RoadPlan.Site town = greens.stream().filter(g -> g.x0 < 1000).findFirst().orElseThrow();
        helper.assertTrue(town.x0 <= 0 && town.z0 <= 0 && town.x1 >= 639 && town.z1 >= 399 && town.x1 < 660 && town.z1 < 420,
                "the town isn't round its districts: " + town.x0 + "," + town.z0 + "-" + town.x1 + "," + town.z1);
        int parades = 0, homes = 0;
        for (RoadPlan.Site st : plan.sites) {
            if (!st.type.ground() || st.x0 >= 1000) {
                continue;
            }
            helper.assertTrue(town.inOutline(st.x0 + 0.5, st.z0 + 0.5) && town.inOutline(st.x1 + 0.5, st.z1 + 0.5),
                    "a " + st.type + " outside the districts at " + st.x0 + "," + st.z0);
            boolean inHigh = high.contains(st.x0, st.z0) && high.contains(st.x1, st.z1);
            boolean inHouses = houses.contains(st.x0, st.z0) && houses.contains(st.x1, st.z1);
            parades += inHigh && st.type == RoadPlan.SiteType.PARADE ? 1 : 0;
            homes += inHouses && st.type == RoadPlan.SiteType.TERRACES ? 1 : 0;
            helper.assertTrue(!inHouses || st.type == RoadPlan.SiteType.TERRACES, "a " + st.type + " among the terraces");
        }
        helper.assertTrue(parades >= 3 && homes >= 6, parades + " parades in the high street, " + homes + " terraces in the houses");
        helper.assertTrue(plan.sites.stream().anyMatch(st -> st.type == RoadPlan.SiteType.RETAIL_PARK && shops.contains(st.x0, st.z0)),
                "no retail park in the shopping district");
        helper.assertTrue(plan.sites.stream().anyMatch(st -> st.type.ground() && far.contains(st.x0, st.z0)), "nothing in the district on its own");
        // too small on its own: it stays, and says so
        RoadPlan small = new RoadPlan();
        district(small, RoadPlan.District.HOUSES, 0, 0, 60, 60);
        said = com.ptmuk.road.layout.TownLayout.layOutAll(small, net.minecraft.util.RandomSource.create(3));
        helper.assertTrue(said.startsWith("Districts together need") && small.sites.size() == 1, "a small district: " + said);
        helper.succeed();
    }

    /** A bypass district along the bottom of a town: a dual carriageway its length, roundabouts on it, a road from each into town. */
    @GameTest(template = "empty5x4x5")
    public static void bypassRunsAlongItsDistrict(GameTestHelper helper) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, 799, 499);
        RoadPlan.Site bypass = district(plan, RoadPlan.District.BYPASS, 0, 430, 799, 499);
        String said = com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(4));
        helper.assertTrue(said.startsWith("Laid out"), said);
        java.util.List<RoadPlan.Node> rings = plan.nodes.stream().filter(n -> n.junction == RoadPlan.Junction.ROUNDABOUT && bypass.contains(n.x, n.z)).toList();
        helper.assertTrue(rings.size() >= 2, rings.size() + " roundabouts on the bypass");
        for (RoadPlan.Node r : rings) {
            helper.assertTrue(plan.segmentsAt(r.id).stream().filter(sg -> sg.style.dual).count() == 2
                    && plan.segmentsAt(r.id).stream().anyMatch(sg -> !sg.style.dual), "a roundabout on the bypass without the bypass through it and a road into town");
        }
        helper.assertTrue(plan.sites.stream().noneMatch(st -> st.type.ground() && bypass.contains(st.x0, st.z0) && bypass.contains(st.x1, st.z1)),
                "buildings in the bypass");
        helper.succeed();
    }

    private static RoadPlan.Site district(RoadPlan plan, RoadPlan.District kind, int x0, int z0, int x1, int z1) {
        RoadPlan.Site d = plan.addSite(RoadPlan.SiteType.DISTRICT, x0, z0, x1, z1);
        d.district = kind;
        return d;
    }

    /**
     * A town drawn as an L: everything in it inside the L (no building, street or pavement out in
     * the corner it leaves, only the usual slope of ground at the edge), streets out into both arms,
     * and a shape too thin for a town says so and is left as it was.
     */
    @GameTest(template = "empty5x4x5")
    public static void fillsADrawnOutline(GameTestHelper helper) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, 599, 599);
        town.outline = new int[]{0, 0, 600, 0, 600, 200, 220, 200, 220, 600, 0, 600};
        String said = com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(1));
        helper.assertTrue(said.startsWith("Laid out") && town.type == RoadPlan.SiteType.GREEN, said);
        long houses = plan.sites.stream().filter(st -> st.type == RoadPlan.SiteType.TERRACES || st.type == RoadPlan.SiteType.SEMIS
                || st.type == RoadPlan.SiteType.DETACHED).count();
        helper.assertTrue(houses >= 20, "only " + houses + " lots of houses");
        boolean[] in = town.mask();
        int w = town.width();
        for (RoadPlan.Site a : plan.sites) {
            for (int z = a.z0; a != town && z <= a.z1; z++) {
                for (int x = a.x0; x <= a.x1; x++) {
                    helper.assertTrue(x >= 0 && z >= 0 && x < w && z < town.depth() && in[z * w + x], "a " + a.type + " outside the outline at " + x + "," + z);
                }
            }
        }
        Layout l = Layout.of(plan, Terrain.flat(64));
        int near = 0, all = 0;
        for (int z = 0; z < town.depth(); z++) {
            for (int x = 0; x < w; x++) {
                int idx = l.index(x, z);
                byte k = idx < 0 ? Layout.NONE : l.kind[idx];
                helper.assertTrue(in[z * w + x] || k == Layout.NONE || k == Layout.BLEND, "kind " + k + " outside the outline at " + x + "," + z);
                if (in[z * w + x] && x % 8 == 0 && z % 8 == 0) {
                    all++;
                    search:
                    for (int dz = -60; dz <= 60; dz += 4) {
                        for (int dx = -60; dx <= 60; dx += 4) {
                            int j = l.index(x + dx, z + dz);
                            if (dx * dx + dz * dz <= 3600 && j >= 0 && l.kind[j] == Layout.ROAD) {
                                near++;
                                break search;
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(near >= all * 0.9, "only " + near + " of " + all + " places in the outline are near a street");
        RoadPlan.Site thin = plan.addSite(RoadPlan.SiteType.TOWN, 1000, 0, 1399, 399);
        thin.outline = new int[]{1000, 0, 1400, 400, 1390, 400, 1000, 10};
        said = com.ptmuk.road.layout.TownLayout.layOut(plan, thin, net.minecraft.util.RandomSource.create(1));
        helper.assertTrue(said.contains("too narrow") && thin.type == RoadPlan.SiteType.TOWN, "a thin shape: " + said);
        helper.succeed();
    }

    /**
     * Shops, houses and a church, pub and surgery, on named streets with a High Street; every
     * building inside the town, clear of the roads and of each other, each with its building; and
     * the town turned to a green space, so no ground inside it is left as it was.
     */
    private static void checkTown(GameTestHelper helper, boolean winding, int w, int d) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, w - 1, d - 1);
        town.winding = winding;
        String said = com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(1));
        helper.assertTrue(said.startsWith("Laid out"), said);
        helper.assertTrue(plan.sites.stream().noneMatch(st -> st.type == RoadPlan.SiteType.TOWN), "the town site should give way to the town");
        helper.assertTrue(town.type == RoadPlan.SiteType.GREEN, "the town site should be left as its green");
        helper.assertTrue(plan.segments.stream().anyMatch(sg -> "High Street".equals(sg.name)), "no High Street");
        long streetNames = plan.segments.stream().map(sg -> sg.name).distinct().count();
        helper.assertTrue(streetNames >= 4 && plan.segments.stream().allMatch(sg -> sg.name != null && !sg.name.isBlank()),
                "every street should have a name, " + streetNames + " names");
        long parades = plan.sites.stream().filter(st -> st.type == RoadPlan.SiteType.PARADE).count();
        long houses = plan.sites.stream().filter(st -> st.type == RoadPlan.SiteType.TERRACES || st.type == RoadPlan.SiteType.SEMIS
                || st.type == RoadPlan.SiteType.DETACHED).count();
        helper.assertTrue(parades >= 2 && houses >= 8, parades + " parades and " + houses + " lots of houses");
        helper.assertTrue(plan.sites.stream().anyMatch(st -> st.type == RoadPlan.SiteType.CIVIC), "no church, pub and surgery");
        RoadPlan roads = plan.copy();
        roads.sites.clear();
        Layout bare = Layout.of(roads, Terrain.flat(64));
        for (RoadPlan.Site a : plan.sites) {
            if (a == town) {
                continue;
            }
            helper.assertTrue(a.x0 >= 0 && a.z0 >= 0 && a.x1 < w && a.z1 < d, "a " + a.type + " outside the town: " + a.x0 + "," + a.z0 + " " + a.x1 + "," + a.z1);
            for (RoadPlan.Site b : plan.sites) {
                helper.assertTrue(a == b || b == town || a.x1 < b.x0 || b.x1 < a.x0 || a.z1 < b.z0 || b.z1 < a.z0,
                        a.type + " at " + a.x0 + "," + a.z0 + " overlaps " + b.type + " at " + b.x0 + "," + b.z0);
            }
            for (int z = a.z0; z <= a.z1; z++) {
                for (int x = a.x0; x <= a.x1; x++) {
                    int idx = bare.index(x, z);
                    byte k = idx < 0 ? Layout.NONE : bare.kind[idx];
                    helper.assertTrue(k == Layout.NONE || k == Layout.BLEND, "a " + a.type + " at " + a.x0 + "," + a.z0 + " is on a road (" + x + "," + z + ")");
                }
            }
        }
        Layout l = Layout.of(plan, Terrain.flat(64));
        for (SiteLayout sl : l.sites) {
            helper.assertTrue(sl.site == town || !sl.buildings.isEmpty(), "an empty " + sl.site.type + " at " + sl.site.x0 + "," + sl.site.z0 + ": " + sl.warning);
        }
        for (int z = 0; z < d; z++) {
            for (int x = 0; x < w; x++) {
                int idx = l.index(x, z);
                helper.assertTrue(idx >= 0 && l.kind[idx] != Layout.NONE && l.kind[idx] != Layout.BLEND, "ground left untouched in the town at " + x + "," + z);
            }
        }
        helper.succeed();
    }

    /**
     * Ground kept clear inside a town gets no buildings, no side streets and isn't touched (no
     * grass laid over it, no slope cut into it), in either kind of town; a town without kerbs has
     * none on any of its roads.
     */
    @GameTest(template = "empty5x4x5")
    public static void keepsGroundClearAndLeavesOutKerbs(GameTestHelper helper) {
        for (boolean winding : new boolean[]{false, true}) {
            RoadPlan plan = new RoadPlan();
            RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, 519, 419);
            town.winding = winding;
            town.kerbs = false;
            // off the main road (which runs through the middle the long way)
            RoadPlan.Site keep = plan.addSite(RoadPlan.SiteType.KEEP_CLEAR, 300, 20, 420, 120);
            com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(2));
            String kind = winding ? "winding" : "grid";
            helper.assertTrue(plan.segments.stream().noneMatch(sg -> sg.style.kerbs), "a " + kind + " town without kerbs has a road with them");
            for (RoadPlan.Site a : plan.sites) {
                helper.assertTrue(a == town || a == keep || a.x1 < keep.x0 || keep.x1 < a.x0 || a.z1 < keep.z0 || keep.z1 < a.z0,
                        "a " + a.type + " on the kept ground in the " + kind + " town at " + a.x0 + "," + a.z0);
            }
            Layout l = Layout.of(plan, Terrain.flat(64));
            for (int z = keep.z0; z <= keep.z1; z++) {
                for (int x = keep.x0; x <= keep.x1; x++) {
                    int idx = l.index(x, z);
                    helper.assertTrue(winding ? l.kind[idx] == Layout.NONE : l.kind[idx] == Layout.NONE || l.kind[idx] != Layout.BLEND && l.kind[idx] != Layout.ISLAND,
                            "the kept ground in the " + kind + " town is touched at " + x + "," + z);
                }
            }
        }
        helper.succeed();
    }

    /** Street nameplates face their road (with houses behind them, facing away they'd look at a front wall). */
    @GameTest(template = "empty5x4x5")
    public static void nameplatesFaceTheirRoad(GameTestHelper helper) {
        RoadPlan plan = new RoadPlan();
        RoadPlan.Site town = plan.addSite(RoadPlan.SiteType.TOWN, 0, 0, 519, 419);
        com.ptmuk.road.layout.TownLayout.layOut(plan, town, net.minecraft.util.RandomSource.create(3));
        Layout l = Layout.of(plan, Terrain.flat(64));
        helper.assertTrue(l.nameplates.size() >= 8, "only " + l.nameplates.size() + " nameplates");
        for (Layout.Nameplate n : l.nameplates) {
            double a = Math.toRadians(n.rot8() * 45);
            boolean road = false;
            for (int k = 1; k <= 12 && !road; k++) {
                int idx = l.index(n.x() + (int) Math.round(-Math.sin(a) * k), n.z() + (int) Math.round(Math.cos(a) * k));
                road = idx >= 0 && l.kind[idx] == Layout.ROAD;
            }
            helper.assertTrue(road, "the " + n.name() + " nameplate at " + n.x() + "," + n.z() + " faces away from the road");
        }
        helper.succeed();
    }
}
