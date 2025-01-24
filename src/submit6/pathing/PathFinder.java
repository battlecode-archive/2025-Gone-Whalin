package submit6.pathing;

import battlecode.common.*;
import submit6.Cache;
import submit6.Constants;
import submit6.Debug;
import submit6.RobotPlayer;

/**
 * reference
 * https://github.com/jmerle/battlecode-2024/blob/master/src/camel_case/Navigator.java
 */
public class PathFinder extends RobotPlayer {
    private static MapLocation target = new MapLocation(-5, -5);
    private static int minDistanceToTarget = Integer.MAX_VALUE;
    private static int roundsSinceMovingCloserToTarget;

    private static boolean useBFS = true;
    private static int useBFSUnder = Integer.MAX_VALUE;

    public static void move(MapLocation loc) throws GameActionException {
        if (!rc.isMovementReady())
            return;
        Debug.addIndicatorString(Debug.INFO, "path" + loc.toString());

        if (rc.getLocation().equals(loc)) {
            return;
        }
        if (!loc.equals(target)) {
            reset();
        }
        target = loc;

        int distanceToTarget = rc.getLocation().distanceSquaredTo(target);
        if (distanceToTarget < minDistanceToTarget) {
            minDistanceToTarget = distanceToTarget;
            roundsSinceMovingCloserToTarget = 0;
        } else {
            roundsSinceMovingCloserToTarget++;
        }

        // have a latch for bugnav in case of big obstacle
        if (!useBFS && distanceToTarget < useBFSUnder && roundsSinceMovingCloserToTarget == 0) {
            useBFS = true;
        }
        if (useBFS && roundsSinceMovingCloserToTarget > 3) {
            useBFS = false;
            useBFSUnder = (int)Math.pow(Math.sqrt(distanceToTarget) - 5, 2.0);
        }

        if (useBFS) {
            Debug.addIndicatorString(Debug.PATHING, "BFS");
            Direction dir = BFS20.bestDir(loc);
            if (dir != null && rc.canMove(dir)) {
                rc.move(dir);
                return;
            }
        }

        BugNav.move(loc);
    }

    private static void reset() {
        Debug.addIndicatorString("reset");
        target = null;
        useBFS = true;
        useBFSUnder = Integer.MAX_VALUE;
        minDistanceToTarget = Integer.MAX_VALUE;
        roundsSinceMovingCloserToTarget = 0;
    }
}
