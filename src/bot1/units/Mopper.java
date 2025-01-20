package bot1.units;

import battlecode.common.*;
import bot1.*;
import bot1.pathing.PathFinder;

public class Mopper extends Attacker {
    MicroDirection micros[];
    static class MicroDirection {
        // xsquare micro: evaluate/update each direction separately
        // reference https://github.com/IvanGeffner/Battlecode23/blob/master/fortytwo/MicroAttacker.java
        Direction dir;
        MapLocation loc;
        int canMove;
        int paintCost;
        Direction bestMopSwingDir;
        int[] mopSwingScore;

        public MicroDirection(Direction dir) throws GameActionException {
            this.dir = dir;
            this.loc = rc.getLocation().add(dir);
            paintCost = Cache.directionPaintCost[dir.ordinal()];
            bestMopSwingDir = null;
            if (dir == Direction.CENTER || rc.canMove(dir)) {
                canMove = 1;
            }
        }

        void updateEnemy(RobotInfo enemy) throws GameActionException {
            if (canMove == 0) return;
            switch (enemy.type.getBaseType()) {
                case MOPPER:
                    break;
                case SOLDIER:
                    break;
                case SPLASHER:
                    break;
                default:
                    break;
            }
        }

        void updateAlly(RobotInfo ally) throws GameActionException {
            if (canMove == 0) return;
            switch (ally.type.getBaseType()) {
                case MOPPER:
                    break;
                case SOLDIER:
                    break;
                case SPLASHER:
                    break;
                default:
                    break;
            }
        }

        boolean isBetterThan(MicroDirection other) {
            if (canMove != other.canMove) return canMove > other.canMove;
            if (paintCost != other.paintCost) return paintCost < other.paintCost;
            return false;
        }
    }

    void get() {

    }
}
