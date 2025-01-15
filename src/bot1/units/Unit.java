package bot1.units;

import battlecode.common.GameActionException;
import bot1.MapRecorder;
import bot1.RobotPlayer;
import bot1.RushStrategy;
import bot1.pathing.PathFinder;

public class Unit extends RobotPlayer {
    public static void init() throws GameActionException {
        PathFinder.init(rc);
    }
    public static void initTurn() throws GameActionException {
    }
    public static void play() throws GameActionException {
        RushStrategy.play();
    }
    public static void endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
    }
}
