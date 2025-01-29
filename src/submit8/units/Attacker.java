package submit8.units;

import battlecode.common.*;
import submit8.*;
import submit8.fast.*;
import submit8.pathing.PathFinder;

public class Attacker extends Unit {
    public static MapLocation mySpawnRuin = null;
    public static MapLocation contestRuinTarget;
    public static FastIterableLocSet contestedRuins = new FastIterableLocSet(5);

    public static boolean init() throws GameActionException {
        if (Unit.init())
            return true;
        for (MapInfo info: rc.senseNearbyMapInfos(GameConstants.BUILD_ROBOT_RADIUS_SQUARED)) {
            if (info.hasRuin())
                mySpawnRuin = info.getMapLocation();
        }
        if (rc.canSenseRobotAtLocation(mySpawnRuin)) {
            RobotInfo tower = rc.senseRobotAtLocation(mySpawnRuin);
            if (tower.type == UnitType.LEVEL_ONE_MONEY_TOWER || tower.type.getBaseType() == UnitType.LEVEL_ONE_PAINT_TOWER) {
                paintLocations.add(mySpawnRuin);
            }
        }
        Debug.betterAssert(mySpawnRuin != null, "spawn ruin not set");
        return false;
    }

    public static MapLocation rebuildLocation = null;
    public static boolean play() throws GameActionException {
        if (Unit.play())
            return true;

        if (rebuildLocation == null)
            return false;
        Debug.addIndicatorString(Debug.INFO, "rebuild"+rebuildLocation);
        if (!rc.canSenseLocation(rebuildLocation) || rc.canSenseRobotAtLocation(rebuildLocation) || rc.getNumberTowers() == 25) {
            rebuildLocation = null;
            return false;
        }
        if (!rc.getLocation().isAdjacentTo(rebuildLocation)) {
            PathFinder.move(rebuildLocation);
        }
        if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_MONEY_TOWER, rebuildLocation)) {
            rc.completeTowerPattern(UnitType.LEVEL_ONE_MONEY_TOWER, rebuildLocation);
            rebuildLocation = null;
            return false;
        } else if (rc.getLocation().isAdjacentTo(rebuildLocation)) {
            if (myType == UnitType.SOLDIER) {
                Soldier.ruinToProcessedRoundDivTen.remove(rebuildLocation);
            }
            rebuildLocation = null;
            return false;
        }
        return true;
    }

    public static void explore() throws GameActionException {
        if (contestRuinTarget != null) {
            if (rc.canSenseRobotAtLocation(contestRuinTarget) || rc.getLocation().isAdjacentTo(contestRuinTarget)) {
                contestRuinTarget = null;
            } else {
                PathFinder.move(contestRuinTarget);
            }
        }
//        if (contestRuinTarget == null) {
//            contestedRuins.updateIterable();
//            for (int i = contestedRuins.size; --i >= 0;) {
//                MapLocation loc = contestedRuins.locs[i];
//                if (contestRuinTarget == null || rc.getLocation().distanceSquaredTo(contestRuinTarget) > rc.getLocation().distanceSquaredTo(loc)) {
//                    contestRuinTarget = loc;
//                }
//            }
//        }
        Debug.addIndicatorString(Debug.INFO, "ruint" + contestRuinTarget);
        MapLocation target = Explorer.getExploreTarget();
        PathFinder.move(target);
    }

    public static FastIterableLocSet paintLocations = new FastIterableLocSet(5);
    public static MapLocation homeTarget = null;
    public static boolean needReturnHome = false;
    public static boolean returnHome() throws GameActionException {
        if (homeTarget != null && rc.getPaint() > myType.paintCapacity * 3 / 4) {
            needReturnHome = false;
            homeTarget = null;
            return false;
        }
        if (homeTarget == null && (rc.getPaint() < myType.paintCapacity / 3 || needReturnHome)) {
            if (paintLocations.size > 0) {
                paintLocations.updateIterable();
                int bestDis = Integer.MAX_VALUE;
                for (int i = paintLocations.size; --i >= 0;) {
                    int dis = rc.getLocation().distanceSquaredTo(paintLocations.locs[i]);
                    if (dis < bestDis) {
                        bestDis = dis;
                        homeTarget = paintLocations.locs[i];
                    }
                }
                needReturnHome = false;
            } else {
                Debug.addIndicatorString(Debug.INFO, "nohome");
                PathFinder.move(Explorer.getAnyExploreTarget(10));
                return false;
            }
        }
        if (homeTarget == null) {
            return false;
        }
        Debug.addIndicatorString(Debug.INFO, "home"+homeTarget);
        if (rc.canSenseLocation(homeTarget)) {
            RobotInfo tower = null;
            if (rc.canSenseRobotAtLocation(homeTarget)) {
                tower = rc.senseRobotAtLocation(homeTarget);
            }
            if (tower == null || !paintLocations.contains(homeTarget)) {
                removePaintTower(homeTarget);
                homeTarget = null;
                return false;
            }
            if (rc.getLocation().isWithinDistanceSquared(homeTarget, 8)) {
                int paintToGet = myType.paintCapacity - rc.getPaint();
                boolean shouldGetPaint = tower.getPaintAmount() >= paintToGet;
                if (tower.type.getBaseType() == UnitType.LEVEL_ONE_MONEY_TOWER && tower.paintAmount > 0) {
                    shouldGetPaint = true;
                    paintToGet = Math.min(paintToGet, tower.paintAmount);
//                    if (rc.getType() != UnitType.MOPPER && tower.paintAmount - paintToGet > 50 && tower.paintAmount - paintToGet < 100) {
//                        paintToGet -= 100 - tower.paintAmount + paintToGet;
//                    }
                }
                if (shouldGetPaint) {
                    if (!rc.getLocation().isAdjacentTo(homeTarget)) {
                        PathFinder.move(homeTarget);
                    }
                    if (rc.canTransferPaint(homeTarget, -paintToGet)) {
                        rc.transferPaint(homeTarget, -paintToGet);
                    }
                }
            } else {
                PathFinder.move(homeTarget);
                return true;
            }
        } else {
            PathFinder.move(homeTarget);
            return true;
        }
        return false;
    }

    public static void addPaintTower(MapLocation loc) {
        if (paintLocations.add(loc)) {
            if (homeTarget != null) {
                int newDis = rc.getLocation().distanceSquaredTo(loc);
                int oldDis = rc.getLocation().distanceSquaredTo(homeTarget);
                if (newDis < oldDis) {
                    homeTarget = loc;
                }
            }
        }
    }

    public static void removePaintTower(MapLocation loc) {
        paintLocations.remove(loc);
    }

    public static boolean endTurn() throws GameActionException {
        MapLocation loc2send = null;
        for (int i = Cache.nearbyRuins.length; --i >= 0;) {
            MapLocation loc = Cache.nearbyRuins[i];
            if (rc.canSenseRobotAtLocation(loc) && rc.canSendMessage(loc)) {
                loc2send = loc;
                break;
            }
        }
        if (loc2send != null && knownRuins.size > 0) {
            MapLocation ruin2send = null;
            if (rc.getRoundNum() % 2 == 0) {
                contestedRuins.updateIterable();
                for (int i = contestedRuins.size; --i >= 0;) {
                    MapLocation loc = contestedRuins.locs[i];
                    if (!loc.equals(loc2send) && loc.isWithinDistanceSquared(loc2send, GameConstants.BROADCAST_RADIUS_SQUARED)) {
                        ruin2send = loc;
                        break;
                    }
                }
            } else {
                knownRuins.updateIterable();
                int start = FastMath.rand256() % knownRuins.size;
                for (int i = start; --i >= 0;) {
                    MapLocation loc = knownRuins.locs[i];
                    if (!loc.equals(loc2send) && loc.isWithinDistanceSquared(loc2send, GameConstants.BROADCAST_RADIUS_SQUARED)) {
                        ruin2send = loc;
                        break;
                    }
                }
                if (ruin2send != null) {
                    for (int i = knownRuins.size; --i >= start;) {
                        MapLocation loc = knownRuins.locs[i];
                        if (!loc.equals(loc2send) && loc.isWithinDistanceSquared(loc2send, GameConstants.BROADCAST_RADIUS_SQUARED)) {
                            ruin2send = loc;
                            break;
                        }
                    }
                }
            }
            Comms.sendRobotHeartbeat(loc2send, MapRecorder.symmetry, Util.loc2int(ruin2send));
        }
        // symmetry go last
        if (Unit.endTurn())
            return true;
        return false;
    }
}
