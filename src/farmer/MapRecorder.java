package farmer;

import battlecode.common.*;

public class MapRecorder extends RobotPlayer {
    public static final char SEEN_BIT = 1;
    public static final char WALL_BIT = 1 << 1;
    public static final char RUIN_BIT = 1 << 2;

    private static char[] vals = Constants.STRING_LEN_4200.toCharArray();
    private static boolean symConfirmed = false;
    // bit 0b100 means rotational eliminated, 0b010 vertical, 0b001 horizontal
    private static int symmetry;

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

            if (!symConfirmed) {
                for (int sym = 0b100; sym > 0; sym >>= 1) {
                    if ((sym & symmetry) > 0)
                        continue;
                    MapLocation symloc = getSymmetricLoc(loc, 0b111 - sym);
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

    public static MapLocation getSymmetricLoc(MapLocation loc, int sym) {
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

    public static MapLocation getSymmetricLoc(MapLocation loc) {
        return getSymmetricLoc(loc, symmetry);
    }

    private static void eliminateSym(int sym, MapLocation loc) throws GameActionException {
        symmetry |= sym;
        switch (symmetry) {
            case 0b011: case 0b101: case 0b110:
                symConfirmed = true;
        }
        Debug.println(Debug.INFO, String.format("eliminate sym %d at %d %d now sym=%d", sym, loc.x, loc.y, symmetry));
    }

    public static MapLocation getExtremeLoc(MapLocation loc, Direction dir) {
        int edgeDist = -1;
        switch (dir) {
            case Direction.NORTH: return new MapLocation(loc.x, H - 1);
            case Direction.EAST: return new MapLocation(W - 1, loc.y);
            case Direction.SOUTH: return new MapLocation(loc.x, 0);
            case Direction.WEST: return new MapLocation(0, loc.y);
            case Direction.NORTHEAST:
                edgeDist = Math.min(W - loc.x - 1, H - loc.y - 1);
                return new MapLocation(loc.x + edgeDist, loc.y + edgeDist);
            case Direction.SOUTHEAST:
                edgeDist = Math.min(W - loc.x - 1, loc.y);
                return new MapLocation(loc.x + edgeDist, loc.y - edgeDist);
            case Direction.SOUTHWEST:
                edgeDist = Math.min(loc.x, loc.y);
                return new MapLocation(loc.x - edgeDist, loc.y - edgeDist);
            case Direction.NORTHWEST:
                edgeDist = Math.min(loc.x, H - loc.y - 1);
                return new MapLocation(loc.x - edgeDist, loc.y + edgeDist);
        }
        Debug.failFast("bad (center) dir");
        return null;
    }
}
