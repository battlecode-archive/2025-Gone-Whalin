package splasherworse;

import battlecode.common.*;
import splasherworse.fast.*;
import splasherworse.units.*;

public class RobotPlayer {
    public static RobotController rc;
    public static UnitType myType;
    public static int H, W;
    public static Team myTeam, oppTeam;

    @SuppressWarnings("unused")
    public static void run(RobotController r) throws GameActionException {
        rc = r; //this should always go first
        myType = rc.getType();

        H = rc.getMapHeight();
        W = rc.getMapWidth();

        myTeam = rc.getTeam();
        oppTeam = myTeam.opponent();

        FastMath.initRand(rc);
        Debug.init();
        switch (rc.getType().getBaseType()) {
            case MOPPER: Mopper.init(); break;
            case SOLDIER: Soldier.init(); break;
            case SPLASHER: Splasher.init(); break;
            default: Tower.init();
        }

        while (true) {
            try {
                int round = rc.getRoundNum();
                switch (rc.getType().getBaseType()) {
                    case MOPPER: Mopper.initTurn(); break;
                    case SOLDIER: Soldier.initTurn(); break;
                    case SPLASHER: Splasher.initTurn(); break;
                    default: Tower.initTurn();
                }
                Debug.addBytecodeCheckpoint("init");
                switch (rc.getType().getBaseType()) {
                    case MOPPER: Mopper.play(); break;
                    case SOLDIER: Soldier.play(); break;
                    case SPLASHER: Splasher.play(); break;
                    default: Tower.play();
                }
                Debug.addBytecodeCheckpoint("play");
                switch (rc.getType().getBaseType()) {
                    case MOPPER: Mopper.endTurn(); break;
                    case SOLDIER: Soldier.endTurn(); break;
                    case SPLASHER: Splasher.endTurn(); break;
                    default: Tower.endTurn();
                }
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