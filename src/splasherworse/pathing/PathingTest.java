package splasherworse.pathing;

import battlecode.common.*;
import splasherworse.Constants;
import splasherworse.Debug;
import splasherworse.fast.FastMath;

public class PathingTest {
    private static int unitSpawned = 0;
    private static MapLocation target = null;
    private static int targetSinceRound = 0;
    private static boolean isReturnHome = false;
    private static MapLocation homeLoc = null;

    public static void run(RobotController rc) throws GameActionException {
        if (rc.getType().getBaseType() == UnitType.LEVEL_ONE_PAINT_TOWER) {
            if (unitSpawned < 4) {
                Direction dir = Constants.MOVEABLE_DIRECTIONS[rc.getRoundNum() % 8];
                UnitType robotToMake = UnitType.SOLDIER;
                if (rc.canBuildRobot(robotToMake, rc.getLocation().add(dir))) {
                    rc.buildRobot(robotToMake, rc.getLocation().add(dir));
                    unitSpawned++;
                }
            }
        } else if (rc.getType().isRobotType()) {
            if (homeLoc == null) {
                RobotInfo robots[] = rc.senseNearbyRobots();
                for (RobotInfo robot : robots) {
                    if (robot.getType().isTowerType())
                        homeLoc = robot.getLocation();
                }
            }

            if (rc.senseMapInfo(rc.getLocation()).getPaint() == PaintType.EMPTY) {
                if (rc.getPaint() > 100 && rc.canAttack(rc.getLocation())) {
                    rc.attack(rc.getLocation());
                }
            }

            if (rc.getPaint() < 100) {
                isReturnHome = true;
                target = homeLoc;
            }

            if (isReturnHome && rc.getLocation().isAdjacentTo(homeLoc)) {
                RobotInfo homeInfo = rc.senseRobotAtLocation(homeLoc);
                int paintToTransfer = Math.min(rc.getType().paintCapacity - rc.getPaint(), homeInfo.paintAmount);
                if (rc.canTransferPaint(homeLoc, -paintToTransfer)) {
                    rc.transferPaint(homeLoc, -paintToTransfer);
                }
            }

            if (isReturnHome && rc.getPaint() == rc.getType().paintCapacity)
                isReturnHome = false;

            if (isReturnHome && rc.getLocation().isAdjacentTo(homeLoc)) {
                // don't move around home for failfast purpose...
                return;
            }

            if ((target == null || rc.getLocation().isAdjacentTo(target) ||
                    (rc.canSenseLocation(target) && !rc.sensePassability(target)))
                    && !isReturnHome) {
                target = new MapLocation(FastMath.rand256() % rc.getMapWidth(), FastMath.rand256() % rc.getMapHeight());
                targetSinceRound = rc.getRoundNum();
            }
            Debug.setIndicatorLine(rc.getLocation(), target, rc.getID() % 255, (rc.getID() + 80) % 255, (rc.getID() + 160) % 255);
            PathFinder.move(target);
        }
    }
}
