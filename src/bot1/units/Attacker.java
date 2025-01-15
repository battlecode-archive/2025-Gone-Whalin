package bot1.units;

import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.RobotInfo;

public class Attacker extends Unit {
    public static RobotInfo startingTower = null;

    public static void init() throws GameActionException {
        Unit.init();

        RobotInfo robots[] = rc.senseNearbyRobots(GameConstants.BUILD_ROBOT_RADIUS_SQUARED, myTeam);
        for (int i = robots.length; --i >= 0;) {
            if (robots[i].getType().isTowerType())
                startingTower = robots[i];
        }
    }
}
