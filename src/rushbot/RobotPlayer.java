package rushbot;

import battlecode.common.*;
import rushbot.fast.*;
import rushbot.pathing.PathingTest;

/*
1. mopper double penalty not implemented
*/
public class RobotPlayer {
    static RobotController rc;
    static Unit unit;
    static int H, W;
    static Team myTeam, oppTeam;

    @SuppressWarnings("unused")
    public static void run(RobotController r) throws GameActionException {
        rc = r; //this should always go first
        unit = new Unit();

        H = rc.getMapHeight();
        W = rc.getMapWidth();

        myTeam = rc.getTeam();
        oppTeam = myTeam.opponent();

        FastMath.initRand(rc);
        Debug.init();
        unit.init();

        while (true) {
            try {
                int round = rc.getRoundNum();
                unit.initTurn();
                Debug.addBytecodeCheckpoint("init");
                unit.play();
                Debug.addBytecodeCheckpoint("play");
                unit.endTurn();
                Debug.addBytecodeCheckpoint("end");

                int roundEnd = rc.getRoundNum();
                if (round < roundEnd){
                    Debug.addBytecodeCheckpoint("now");
                    System.out.println("overrun " + round + " to " + roundEnd + rc.getLocation().toString() + Debug.bytecodeDebug);
                    if (Constants.DEBUG_FAIL_FAST) {
                        rc.resign();
                    }
                }
                Debug.flush();
            }  catch (Exception e) {
                System.out.println("Exception");
                e.printStackTrace();
                if (Constants.DEBUG_FAIL_FAST) {
                    rc.resign();
                }
            } finally {
                Clock.yield();
            }
        }
    }

}