// https://raw.githubusercontent.com/IvanGeffner/Battlecode23/master/fortytwo/Explore.java
package splasherworse;

import battlecode.common.*;
import splasherworse.fast.FastMath;
import splasherworse.units.Attacker;

public class Explorer extends RobotPlayer {
    private static final int MAX_EXPLORE_ROUND = 100;
    private static MapLocation exploreLoc = null;
    private static int exploreLocSince = -1000;

    static void getEmergencyTarget(int tries) {
        int maxX = W;
        int maxY = H;
        while (tries-- > 0){
            if (exploreLoc != null) return;
            MapLocation newLoc = new MapLocation((int)(FastMath.fakefloat()*maxX), (int)(FastMath.fakefloat()*maxY));
            if (!rc.canSenseLocation(newLoc)){
                if (MapRecorder.getData(newLoc) == 0) {
                    exploreLoc = newLoc;
                    exploreLocSince = rc.getRoundNum();
                }
            }
        }
    }


    static final int CLOSE_DIST = 200;

    static void getEmergencyTargetClose(int tries){
        // this gets random target around home base
        int maxX = 12;
        int maxY = 12;
        MapLocation baseLoc = Attacker.mySpawnRuin;
        if (baseLoc == null) baseLoc = rc.getLocation();
        while (tries-- > 0){
            if (exploreLoc != null) return;
            int newX = baseLoc.x + (int)(2.0f*FastMath.fakefloat()*maxX - maxX);
            int newY = baseLoc.y + (int)(2.0f*FastMath.fakefloat()*maxY - maxY);
            MapLocation newLoc = new MapLocation(newX, newY);
            if (!rc.onTheMap(newLoc)) continue;
            if (!rc.canSenseLocation(newLoc)){
                if (MapRecorder.getData(newLoc) == 0) {
                    exploreLoc = newLoc;
                    exploreLocSince = rc.getRoundNum();
                }
            }
        }
    }

    public static MapLocation getExploreTarget() throws GameActionException {
        /* Pick a random target that is not recorded yet
         * */
        if (exploreLoc != null && rc.canSenseLocation(exploreLoc)) exploreLoc = null;
        checkExploreLoc();
//        if (exploreLoc == null){
//            getEmergencyTargetClose(5);
//        }
        if (exploreLoc == null){
            getEmergencyTarget(10);
        }
        if (exploreLoc == null){
            exploreLoc = getAnyExploreTarget(10);
            exploreLocSince = rc.getRoundNum();
        }
        return exploreLoc;
    }

    static void checkExploreLoc() throws GameActionException {
        if (exploreLoc == null) {
            return;
        }
        if (MapRecorder.getData(exploreLoc) > 0) {
            exploreLoc = null;
        }
        if (rc.getRoundNum() - exploreLocSince >= MAX_EXPLORE_ROUND) {
            exploreLoc = null;
        }
    }

    static MapLocation exploreTarget2 = null;

    static void checkExploreTarget2(){
        if (exploreTarget2 == null || rc.canSenseLocation(exploreTarget2)) exploreTarget2 = null;
    }

    public static MapLocation getAnyExploreTarget(int tries){
        /* Pick a not sensed location disregarding whether it has been recorded or not
         * */
        checkExploreTarget2();
        if (exploreTarget2 != null) return exploreTarget2;
        int maxX = rc.getMapWidth();
        int maxY = rc.getMapHeight();
        while (tries-- > 0){
            MapLocation newLoc = new MapLocation((int)(FastMath.fakefloat()*maxX), (int)(FastMath.fakefloat()*maxY));
            if (!rc.canSenseLocation(newLoc)){
                exploreTarget2 = newLoc;
                return exploreTarget2;
            }
        }
        return exploreTarget2;
    }

}