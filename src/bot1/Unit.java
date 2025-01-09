package bot1;

import battlecode.common.RobotController;
import bot1.pathing.PathFinder;

public class Unit extends RobotPlayer {
    public void init() {
        PathFinder.init(rc);
    }
    public void initTurn() {
    }
    public void play() {
    }
    public void endTurn() {
    }
}
