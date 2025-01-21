package rushbot.units;

import battlecode.common.*;
import rushbot.Debug;

public class Attacker extends Unit {
    public static MapLocation mySpawnRuin = null;

    public static boolean init() throws GameActionException {
        Unit.init();

        for (MapInfo info: rc.senseNearbyMapInfos(GameConstants.BUILD_ROBOT_RADIUS_SQUARED)) {
            if(info.hasRuin())
                mySpawnRuin = info.getMapLocation();
        }
        Debug.betterAssert(mySpawnRuin != null, "spawn ruin not set");

        return false;
    }
}
