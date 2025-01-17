package towerattackbot.pathing;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class PathFinder {
    private static MapLocation target = null;
    private static RobotController rc;


    public static void init(RobotController rc_) {
        rc = rc_;
        BugNav.init(rc_);
    }

    public static void move(MapLocation loc) throws GameActionException {
        if (!rc.isMovementReady())
            return;
        BugNav.move(loc);
    }
}
