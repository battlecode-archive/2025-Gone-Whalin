package splasherworse;

import battlecode.common.*;

public class MapRecorder extends RobotPlayer {
    public static final char SEEN_BIT = 1;
    public static final char WALL_BIT = 1 << 1;
    public static final char RUIN_BIT = 1 << 2;

    private static char[] vals = Constants.STRING_LEN_4200.toCharArray();
    private static boolean symConfimred = false;
    // bit 0b100 means rotational eliminated, 0b010 vertical, 0b001 horizontal
    public static int symmetry;

    public static int getData(MapLocation loc) {
        return vals[Util.loc2int(loc)];
    }
    // record what we can sense on the map, perform sym check if needed
    // always called at the end of a turn and will run until all bytecode consumed
    public static void recordSym(int leaveBytecodeCnt) throws GameActionException {
        Debug.addIndicatorString(Debug.INFO, String.format("sym%d", symmetry));

        MapInfo[] infos = rc.senseNearbyMapInfos();
        for (int i = infos.length; --i >= 0; ) {
            if (Clock.getBytecodesLeft() <= leaveBytecodeCnt) {
                return;
            }
            MapInfo info = infos[i];
            MapLocation loc = info.getMapLocation();
            int locID = Util.loc2int(loc);
            if (vals[locID] != 0)
                continue;

            if (info.isWall()) {
                vals[locID] = WALL_BIT;
            } else if (info.hasRuin()){
                vals[locID] = RUIN_BIT;
            } else {
                vals[locID] = SEEN_BIT;
            }

            if (!symConfimred) {
                for (int sym = 0b100; sym > 0; sym >>= 1) {
                    if ((sym & symmetry) > 0)
                        continue;
                    MapLocation symloc = getCertainSymmetricLoc(loc, 0b111 - sym);
                    int symVal = vals[Util.loc2int(symloc)];
                    if (symVal == 0) {
                        continue;
                    }

                    if (vals[locID] != symVal) {
                        // wall/ruin at one place but not the other
                        eliminateSym(sym, loc);
                    }
                }
            }
        }
    }

    public static boolean getPassible(MapLocation loc) {
        int val = vals[Util.loc2int(loc)];
        switch (val) {
            case 0: return true;
            case SEEN_BIT: return true;
            default: return false;
        }
    }

    private static MapLocation getCertainSymmetricLoc(MapLocation loc, int sym) {
        switch (sym) {
            case 0b000: case 0b001: case 0b010: case 0b011: // rotational
                return new MapLocation(W - loc.x - 1, H - loc.y - 1);
            case 0b100: case 0b101: // vertical
                return new MapLocation(loc.x, H - loc.y - 1);
            case 0b110:  // horizontal
                return new MapLocation(W - loc.x - 1, loc.y);
        }
        Debug.failFast("impossible sym");
        return null;
    }

    public static MapLocation getSymmetricLoc(MapLocation loc, int sym) {
        // this method deduces the closest symmetric location
        if (symConfimred) {
            return getCertainSymmetricLoc(loc, sym);
        }
        MapLocation rv = null;
        if ((sym & 0b100) == 0) rv = new MapLocation(W - loc.x - 1, H - loc.y - 1);
        if ((sym & 0b010) == 0) {
            MapLocation symloc = new MapLocation(loc.x, H - loc.y - 1);
            if (rv == null) {
                rv = symloc;
            } else {
                double originalDis = Math.sqrt(rc.getLocation().distanceSquaredTo(rv));
                double newDis = Math.sqrt(rc.getLocation().distanceSquaredTo(symloc));
                if (newDis < originalDis - 3) {
                    rv = symloc;
                }
            }
        }
        if ((sym & 0b001) == 0) {
            MapLocation symloc = new MapLocation(W - loc.x - 1, loc.y);
            if (rv == null) {
                rv = symloc;
            } else {
                double originalDis = Math.sqrt(rc.getLocation().distanceSquaredTo(rv));
                double newDis = Math.sqrt(rc.getLocation().distanceSquaredTo(symloc));
                if (newDis < originalDis - 3) {
                    rv = symloc;
                }
            }
        }
        Debug.betterAssert(rv != null, "impossible sym");
        return rv;
    }

    public static MapLocation getSymmetricLoc(MapLocation loc) {
        // this method deduces the closest symmetric location
        return getSymmetricLoc(loc, symmetry);
    }

    public static void eliminateSym(int sym, MapLocation loc) throws GameActionException {
        // also called from comm with loc = null
        symmetry |= sym;
        switch (symmetry) {
            case 0b011: case 0b101: case 0b110:
                symConfimred = true;
        }
//        Debug.println(Debug.INFO, String.format("eliminate sym %d from %s now sym=%d", sym, loc.x, loc.y, symmetry));
    }
}
