// shamelessly copied from 4 musketeer https://github.com/maxwelljones14/BattleCode2023/blob/main/src/MPWorking/Debug.java
package splasherworse;

import battlecode.common.*;

public class Debug extends RobotPlayer {
    static final boolean VERBOSE = true;
    public static final boolean INFO = true;
    public static final boolean INDICATORS = true;
    public static final boolean PATHING = true;
    public static final boolean MICRO = true;

    public static StringBuilder bytecodeDebug;
    private static StringBuilder sb;

    static void init() {
        sb = new StringBuilder();
        bytecodeDebug = new StringBuilder();
    }

    static void flush() {
        rc.setIndicatorString(sb.toString());
        sb = new StringBuilder();
        bytecodeDebug = new StringBuilder();
    }

    public static void addBytecodeCheckpoint(String s) {
        bytecodeDebug.append(s);
        bytecodeDebug.append("=");
        bytecodeDebug.append(Clock.getBytecodeNum());
    }

    public static void addIndicatorString(boolean cond, String s) {
        if (VERBOSE && cond) {
            sb.append(s);
            sb.append(", ");
        }
    }

    public static void addIndicatorString(String s) {
        Debug.addIndicatorString(Debug.INFO, s);
    }

    public static void failFast(GameActionException ex) {
        if (Constants.DEBUG_FAIL_FAST) {
            throw new IllegalStateException(ex);
        }
    }

    public static void failFast(String message) {
        if (Constants.DEBUG_FAIL_FAST) {
            throw new IllegalStateException(message);
        }
    }

    public static void betterAssert(boolean cond, String msg) {
        if (!cond) {
            failFast(msg);
        }
    }

    public static void println(boolean cond, String s) {
        if (VERBOSE && cond) {
            System.out.println(s);
        }
    }

    public static void println(boolean cond, String s, int id) {
        if (VERBOSE && cond && (id < 0 || rc.getID() == id)) {
            System.out.println(s);
        }
    }

    public static void println(String s) {
        Debug.println(Debug.INFO, s);
    }

    public static void println(String s, int id) {
        Debug.println(Debug.INFO, s, id);
    }

    public static void print(boolean cond, String s) {
        if (VERBOSE && cond) {
            System.out.print(s);
        }
    }

    public static void setIndicatorDot(boolean cond, MapLocation loc, int r, int g, int b) throws GameActionException {
        if (VERBOSE && INDICATORS && cond && loc != null) {
            rc.setIndicatorDot(loc, r, g, b);
        }
    }

    public static void setIndicatorLine(boolean cond, MapLocation startLoc, MapLocation endLoc, int r, int g, int b) throws GameActionException {
        if (VERBOSE && INDICATORS && cond && startLoc != null && endLoc != null) {
            rc.setIndicatorLine(startLoc, endLoc, r, g, b);
        }
    }

    public static void setIndicatorDot(MapLocation loc, int r, int g, int b) throws GameActionException {
        setIndicatorDot(INDICATORS, loc, r, g, b);
    }

    public static void setIndicatorLine(MapLocation startLoc, MapLocation endLoc, int r, int g, int b) throws GameActionException {
        setIndicatorLine(INDICATORS, startLoc, endLoc, r, g, b);
    }
}
