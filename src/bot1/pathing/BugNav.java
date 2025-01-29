package bot1.pathing;

import battlecode.common.*;
import bot1.*;
import bot1.fast.*;

public class BugNav extends RobotPlayer {
    static final int MAX_DEPTH = 20;
    static final int BYTECODE_CUTOFF = 6000;

    private static DirectionStack dirStack = new DirectionStack();
    private static MapLocation prevTarget = null; // previous target
    private static FastLocSet visistedLocs = new FastLocSet();
    private static FastLocIntMap loc2turn = new FastLocIntMap();
    private static int stuckCnt = 0;
    private static int currentTurnDir = 0;
    private static int stackDepthCutoff = 8;
    private static int lastMoveRound = -1;
    private static MapLocation target;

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

    private static Direction cmpDir(Direction d1,  Direction d2) throws GameActionException {
        /*
        Assume both dir are movable
         */
        if (d1 == null)
            return d2;
        if (d2 == null)
            return d1;
        int cost1 = Cache.directionPaintCost[d1.ordinal()];
        int cost2 = Cache.directionPaintCost[d2.ordinal()];
        if (cost1 != cost2)
            return cost1 < cost2? d1 : d2;
        return FastMath.rand256() % 2 == 0 ? d1 : d2;
    }

    private static Direction getSimpleMove(Direction dir) throws GameActionException {
        Direction bestDir = null;
        if (canMove(dir))
            bestDir = dir;
        if (!rc.getLocation().isWithinDistanceSquared(target, 8)) {
            // no path around when close for paint problems
            Direction dirL = dir.rotateLeft();
            Direction dirR = dir.rotateRight();
            // do not simple path to somewhere we have been before, which will get us stuck
            if (canMove(dirL) && !visistedLocs.contains(rc.adjacentLocation(dirL)))
                bestDir = cmpDir(bestDir, dirL);
            if (canMove(dirR) && !visistedLocs.contains(rc.adjacentLocation(dirR)))
                bestDir = cmpDir(bestDir, dirR);
        }
        return bestDir;
    }

    private static Direction getMoveDir() throws GameActionException {
        Direction dir = _getMoveDir();
        if (dirStack.size > 0) {
            Debug.setIndicatorDot(Debug.PATHING, rc.adjacentLocation(dirStack.top()), 255, 0, 0);
        }
        if (stuckCnt > 100) {
            Debug.failFast("pathing stuck");
        }
        return dir;
    }

    private static Direction _getMoveDir() throws GameActionException {
        lastMoveRound = rc.getRoundNum();

        // different target or another call after a while? ==> previous data does not help!
        if (prevTarget == null || target.distanceSquaredTo(prevTarget) > 2 || rc.getRoundNum() - lastMoveRound > 5) {
            resetPathfinding();
        }
        Debug.addIndicatorString(Debug.INFO, String.format("Bugcnt%dst%d", dirStack.size, stuckCnt));
        prevTarget = target;
        if (visistedLocs.contains(rc.getLocation())) {
            stuckCnt++;
        } else {
            stuckCnt = 0;
            visistedLocs.add(rc.getLocation());
        }

//        if (stuckCnt > 20) {
//            System.out.println("Stuck count: " + stuckCnt);
//        }

        if (dirStack.size == 0) {
            Direction dir = rc.getLocation().directionTo(target);
            Direction simpleMove = getSimpleMove(dir);
            if (simpleMove != null) {
                return simpleMove;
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
            //  d
            //wow
            //wwwwww
            //   t
            // in this case the duck will be stuck between d and o when pathing to t,
            // so we have stuckCnt disable simple move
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
                Direction simpleMove = getSimpleMove(dir);
                if (simpleMove != null) {
                    return simpleMove;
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

    static int simulate(int turnDir, Direction dir) throws GameActionException {
        int originalTurnDir = turnDir;
        MapLocation now = rc.getLocation();
        DirectionStack dirStack = new DirectionStack();
        while (!canPass(now, dir) && dirStack.size < 8) {
            dirStack.push(dir);
            dir = turn(dir, turnDir);
        }
        now = now.add(dir);
        int ans = 1;

        while (!now.isAdjacentTo(target)) {
            if (ans > MAX_DEPTH || Clock.getBytecodesLeft() < BYTECODE_CUTOFF) {
                break;
            }
            Debug.setIndicatorDot(Debug.PATHING, now, 0, originalTurnDir == 0? 255 : 0, originalTurnDir == 0? 0 : 255);
            Direction moveDir = now.directionTo(target);
            if (dirStack.size == 0) {
                if (!canPass(now, moveDir)) {
                    Direction dirL = moveDir.rotateLeft();
                    MapLocation locL = now.add(dirL);
                    Direction dirR = moveDir.rotateRight();
                    MapLocation locR = now.add(dirR);
                    if (target.distanceSquaredTo(locL) <= target.distanceSquaredTo(locR)) {
                        if (canPass(now, dirL)) {
                            moveDir = dirL;
                        }  else {
                            while (!canPass(now, moveDir) && dirStack.size < 8) {
                                dirStack.push(moveDir);
                                moveDir = turn(moveDir, 0);
                            }
                            turnDir = 0;
                        }
                    } else {
                        if (canPass(now, dirR)) {
                            moveDir = dirR;
                        }  else {
                            while (!canPass(now, moveDir) && dirStack.size < 8) {
                                dirStack.push(moveDir);
                                moveDir = turn(moveDir, 1);
                            }
                            turnDir = 1;
                        }
                    }
                }
            } else {
                if (dirStack.size > 1 && canPass(now, dirStack.top(2))) {
                    dirStack.pop(2);
                } else if (dirStack.size == 1 && canPass(now, turn(dirStack.top(), 1 - turnDir))) {
                    moveDir = turn(dirStack.top(), 1 - turnDir);
                    dirStack.pop();
                }
                while (dirStack.size > 0 && canPass(now, dirStack.top())) {
                    dirStack.pop();
                }

                if (dirStack.size == 0) {
                    if (!canPass(now, moveDir)) {
                        Direction dirL = moveDir.rotateLeft();
                        MapLocation locL = now.add(dirL);
                        Direction dirR = moveDir.rotateRight();
                        MapLocation locR = now.add(dirR);
                        if (target.distanceSquaredTo(locL) <= target.distanceSquaredTo(locR)) {
                            if (canPass(now, dirL)) {
                                moveDir = dirL;
                            } else if (canPass(now, dirR)) {
                                moveDir = dirR;
                            }
                        } else {
                            if (canPass(now, dirR)) {
                                moveDir = dirR;
                            }  else if (canPass(now, dirL)) {
                                moveDir = dirL;
                            }
                        }
                    }
                    if (!canPass(now, moveDir)) {
                        dirStack.push(moveDir);
                    }
                }
                while (dirStack.size > 0 && !canPass(now, turn(dirStack.top(), turnDir))) {
                    if (!rc.onTheMap(now.add(dirStack.top()))) {
                        return -1;
                    }
                    dirStack.push(turn(dirStack.top(), turnDir));
                    if (dirStack.size > 8) {
                        return -1;
                    }
                }
                moveDir = dirStack.size == 0 ? dirStack.dirs[0] : turn(dirStack.top(), turnDir);
            }
            now = now.add(moveDir);
            ans++;
        }
        return ans + Util.distance(now, target);
    }

    static int getTurnDir(Direction dir) throws GameActionException {
        // TODO find better turn direction
//        // never turn to the same direction twice in a row at the same location for same target
        int pastTurn = loc2turn.getVal(rc.getLocation());
        if (pastTurn != -1) {
            loc2turn.remove(rc.getLocation());
            loc2turn.set(rc.getLocation(), pastTurn ^ 1);
            Debug.addIndicatorString(Debug.PATHING, String.format("turn%d->%d", pastTurn, pastTurn^1));
            return pastTurn ^ 1;
        }
        int ansL = simulate(0, dir);
        int ansR = simulate(1, dir);
        int turnDir;
        Debug.addIndicatorString(Debug.PATHING, String.format("t%d|%d", ansL, ansR));
        if (ansL == ansR)
            turnDir = currentTurnDir;
        else if ((ansL <= ansR && ansL != -1) || ansR == -1)
            turnDir = 0;
        else
            turnDir = 1;
        loc2turn.set(rc.getLocation(), turnDir);
        if (turnDir != currentTurnDir)
            dirStack.clear();
        return turnDir;
    }

    // clear some of the previous data
    private static void resetPathfinding() {
        stackDepthCutoff = 8;
        dirStack.clear();
        stuckCnt = 0;
        visistedLocs.clear();
        loc2turn.clear();
    }

    private static boolean canMove(Direction dir) throws GameActionException {
        if (rc.canMove(dir) && Cache.canMove[dir.ordinal()])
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

    private static boolean canPass(MapLocation loc, Direction dir) throws GameActionException {
        MapLocation newLoc = loc.add(dir);
        if (!rc.onTheMap(newLoc))
            return false;
        if (rc.canSenseLocation(newLoc))
            return rc.sensePassability(newLoc);
        return MapRecorder.getPassible(newLoc);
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

    DirectionStack copy() {
        DirectionStack rv = new DirectionStack();
        rv.size = size;
        rv.dirs = dirs.clone();
        return rv;
    }
}
