package bot1;

import battlecode.common.GameActionException;
import battlecode.common.RobotController;
import bot1.pathing.PathFinder;
import bot1.pathing.PathingTest;

public class Unit extends RobotPlayer {
    public void init() {
        PathFinder.init(rc);
    }
    public void initTurn() {
    }
    public void play() throws GameActionException {
        if (Constants.PATHING_TEST) {
            PathingTest.run(rc);
        }
    }
    public void endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
    }
}
