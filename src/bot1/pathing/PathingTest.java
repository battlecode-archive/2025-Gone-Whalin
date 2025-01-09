package bot1.pathing;

import battlecode.common.*;
import bot1.Constants;
import bot1.Debug;
import bot1.fast.FastMath;

public class PathingTest {
    private static int unitSpawned = 0;
    private static MapLocation target = null;
    private static int targetSinceRound = 0;

    public static void run(RobotController rc) throws GameActionException {
        if (rc.getType() == UnitType.LEVEL_ONE_PAINT_TOWER) {
            if (unitSpawned <= 10000) {
                Direction dir = Constants.MOVEABLE_DIRECTIONS[rc.getRoundNum() % 8];
                UnitType robotToMake = UnitType.SPLASHER;
                if (rc.canBuildRobot(robotToMake, rc.getLocation().add(dir))) {
                    rc.buildRobot(robotToMake, rc.getLocation().add(dir));
                    unitSpawned++;
                }
            }
        } else if (rc.getType().isRobotType()) {
            if (target == null
//                    || rc.getRoundNum() - targetSinceRound >= 200
                    || rc.getLocation().isWithinDistanceSquared(target, 2)) {
                target = new MapLocation(FastMath.rand256() % rc.getMapWidth(), FastMath.rand256() % rc.getMapHeight());
                targetSinceRound = rc.getRoundNum();
            }
            Debug.setIndicatorLine(rc.getLocation(), target, rc.getID() % 255, (rc.getID() + 80) % 255, (rc.getID() + 160) % 255);
            PathFinder.move(target);
        }
    }
}
