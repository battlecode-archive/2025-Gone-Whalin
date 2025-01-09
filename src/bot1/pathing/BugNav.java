package bot1.pathing;

import battlecode.common.*;
import bot1.fast.FastLocSet;
import bot1.Debug;
import bot1.fast.FastMath;

public class BugNav {
    private static DirectionStack dirStack = new DirectionStack();
    private static MapLocation prevTarget = null; // previous target
    private static FastLocSet visistedLocs = new FastLocSet();
    private static int stuckCnt = 0;
    private static int currentTurnDir = 0;
    private static int stackDepthCutoff = 8;
    private static int lastMoveRound = -1;
    private static RobotController rc;
    private static MapLocation target;

    public static void init(RobotController rc_) {
        rc = rc_;
    }

    public static void move(MapLocation target_) throws GameActionException {
        target = target_;
        Direction dir = getMoveDir();
        if (dir != null && rc.canMove(dir))
            rc.move(dir);
    }

    static Direction turn(Direction dir) {
        return currentTurnDir == 0 ? dir.rotateLeft() : dir.rotateRight();
    }

    private static Direction turn(Direction dir, int turnDir) {
        return turnDir == 0 ? dir.rotateLeft() : dir.rotateRight();
    }

    private static Direction getSimpleAvoidance(Direction dir) throws GameActionException {
        Direction dirL = dir.rotateLeft();
        MapLocation locL = rc.getLocation().add(dirL);
        Direction dirR = dir.rotateRight();
        MapLocation locR = rc.getLocation().add(dirR);
        if (target.distanceSquaredTo(locL) < target.distanceSquaredTo(locR)) {
            if (canMove(dirL)) {
                return dirL;
            }
            if (canMove(dirR)) {
                return dirR;
            }
        } else {
            if (canMove(dirL)) {
                return dirL;
            }
            if (canMove(dirR)) {
                return dirR;
            }
        }
        return null;
    }

    private static Direction getMoveDir() throws GameActionException {
        if (rc.getRoundNum() == lastMoveRound) {
            return null;
        } else {
            lastMoveRound = rc.getRoundNum();
        }

        // different target? ==> previous data does not help!
        if (prevTarget == null || target.distanceSquaredTo(prevTarget) > 2) {
            resetPathfinding();
        }
        Debug.addIndicatorString(Debug.INFO, String.format("move%sst%dcnt%d", target, stuckCnt, dirStack.size));
        if (dirStack.size > 0) {
        }
        prevTarget = target;
        if (visistedLocs.contains(rc.getLocation())) {
            stuckCnt++;
        } else {
            stuckCnt = 0;
            visistedLocs.add(rc.getLocation());
        }
        if (dirStack.size == 0) {
            stackDepthCutoff = 8;
            Direction dir = rc.getLocation().directionTo(target);
            if (canMove(dir)) {
                return dir;
            }
            // go around simple obstacle if possible
            Direction simpleAvoidance = getSimpleAvoidance(dir);
            if (simpleAvoidance != null) {
                return simpleAvoidance;
            }
            currentTurnDir = getTurnDir(dir);
            // obstacle encountered, rotate and add new dirs to stack
            while (!canMove(dir) && dirStack.size < 8) {
                if (!rc.onTheMap(rc.getLocation().add(dir))) {
                    currentTurnDir ^= 1;
                    dirStack.clear();
                    return null; // do not move
                }
                dirStack.push(dir);
                dir = turn(dir);
            }
            if (dirStack.size != 8) {
                return dir;
            }
        }
        else {
            // dxx
            // xo
            // x
            // suppose you are at o, x is wall, and d is another duck, you are pathing left and bugging up rn
            // and the duck moves away, you wanna take its spot
            if (dirStack.size > 1 && canMove(dirStack.top(2))) {
                dirStack.pop(2);
            } else if (dirStack.size == 1 && canMove(turn(dirStack.top(), 1 - currentTurnDir))) {
                    /*
                    consider bugging down around x and turning left to the location above y,
                    the stack will contain a single direction that is down,
                    which is blocked by y, without this special case it will turn left above y and go up
                    w00w
                    wx0w
                    w0yw
                    w00w
                     */
                Direction d = turn(dirStack.top(), 1 - currentTurnDir);
                dirStack.pop();
                return d;
            }
            while (dirStack.size > 0 && canMove(dirStack.top())) {
               dirStack.pop();
            }
            if (dirStack.size == 0) {
                Direction dir = rc.getLocation().directionTo(target);
                Direction simpleAvoidance = getSimpleAvoidance(dir);
                if (simpleAvoidance != null) {
                    return simpleAvoidance;
                }
                dirStack.push(dir);
            }
            // keep rotating and adding things to the stack
            Direction curDir;
            int stackSizeLimit = Math.min(DirectionStack.STACK_SIZE, dirStack.size + 8);
            while (dirStack.size > 0 && !canMove(curDir = turn(dirStack.top()))) {
                if (!rc.onTheMap(rc.getLocation().add(curDir))) {
                    currentTurnDir ^= 1;
                    dirStack.clear();
                    return null; // do not move
                }
                dirStack.push(curDir);
                if (dirStack.size == stackSizeLimit) {
                    dirStack.clear();
                    return null;
                }
            }
            if (dirStack.size >= stackDepthCutoff) {
                int cutoff = stackDepthCutoff + 8;
                Debug.addIndicatorString(Debug.PATHING, "preset");
                dirStack.clear();
                stackDepthCutoff = cutoff;
            }
            Direction moveDir = dirStack.size == 0 ? dirStack.dirs[0] : turn(dirStack.top());
            if (canMove(moveDir)) {
                return moveDir;
            }
        }
        return null;
    }

    static int getTurnDir(Direction dir) throws GameActionException {
        // TODO find better turn direction
        return 0;
    }

    // clear some of the previous data
    private static void resetPathfinding() {
        stackDepthCutoff = 8;
        dirStack.clear();
        stuckCnt = 0;
        visistedLocs.clear();
    }

    private static boolean canMove(Direction dir) throws GameActionException {
        if (rc.canMove(dir))
            return true;
        MapLocation loc = rc.getLocation().add(dir);
        if (rc.canSenseLocation(loc) && rc.canSenseRobotAtLocation(loc)) {
            RobotInfo robot = rc.senseRobotAtLocation(loc);
            // for teammates, treat as wall with probability to avoid loop
            // TODO: think about opponent and teammate priority
            if (robot.team == rc.getTeam() && robot.getPaintAmount() > 0)
                return FastMath.rand256() / 256.0 < 0.2;
        }
        return false;
    }
}

class DirectionStack {
    static int STACK_SIZE = 60;
    int size = 0;
    Direction[] dirs = new Direction[STACK_SIZE];

    final void clear() {
        size = 0;
    }

    final void push(Direction d) {
        dirs[size++] = d;
    }

    final Direction top() {
        return dirs[size - 1];
    }

    /**
     * Returns the top n element of the stack
     * @param n
     * @return
     */
    final Direction top(int n) {
        return dirs[size - n];
    }

    final void pop() {
        size--;
    }

    final void pop(int n) {
        size -= n;
    }
}
