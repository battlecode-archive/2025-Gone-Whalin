package bot1.units;

import battlecode.common.GameActionException;
import battlecode.common.UnitType;
import bot1.Constants;
import bot1.MapRecorder;
import bot1.RobotPlayer;
import bot1.pathing.PathFinder;
import bot1.pathing.PathingTest;

public class Unit extends RobotPlayer {
    // all returns mean to exit immediately

    public static boolean init() throws GameActionException {
        PathFinder.init(rc);
        return false;
    }

    public static boolean initTurn() throws GameActionException {
        return false;
    }

    public static boolean play() throws GameActionException {
        if (Constants.PATHING_TEST) {
            PathingTest.run(rc);
            return true;
        }
        return false;
    }
    public static boolean endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
        return false;
    }

    public static int getNumDefenseTower() {
        return rc.getType().getBaseType() == UnitType.LEVEL_ONE_DEFENSE_TOWER? 1 : 0;
    }
}
