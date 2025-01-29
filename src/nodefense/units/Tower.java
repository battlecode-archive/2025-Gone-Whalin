package nodefense.units;

import battlecode.common.*;
import nodefense.*;
import nodefense.fast.*;


public class Tower extends Unit {
    public static boolean canProvidePaint = false;
    private static boolean shouldRespawn = false;
    public static FastLocIntMap ruin2round = new FastLocIntMap();
    public static MapLocation target = null;

    public static boolean initTurn() throws GameActionException {
        if (Unit.initTurn())
            return true;
        canProvidePaint = switch (rc.getType()) {
            case LEVEL_ONE_MONEY_TOWER -> true;
            case LEVEL_TWO_MONEY_TOWER -> false;
            case LEVEL_THREE_MONEY_TOWER -> false;
            case LEVEL_ONE_PAINT_TOWER -> true;
            case LEVEL_TWO_PAINT_TOWER -> true;
            case LEVEL_THREE_PAINT_TOWER -> true;
            case LEVEL_ONE_DEFENSE_TOWER -> false;
            case LEVEL_TWO_DEFENSE_TOWER -> false;
            case LEVEL_THREE_DEFENSE_TOWER -> false;
            default -> false;
        };
        if (target != null && (ruin2round.getVal(target) >= rc.getRoundNum() - 5 || rc.getNumberTowers() == 25)) {
            target = null;
        }
        if (target == null && rc.getNumberTowers() < 25) {
            Unit.knownRuins.updateIterable();
            for (int i = Unit.knownRuins.size; --i>=0;) {
                MapLocation loc = Unit.knownRuins.locs[i];
                if (!loc.equals(rc.getLocation()) && ruin2round.getVal(loc) < rc.getRoundNum() - 5) {
                    target = loc;
                }
            }
        }
        Debug.addIndicatorString(Debug.INFO, "target"+target);
        return false;
    }

    public static boolean play() throws GameActionException {
        if (Unit.play())
            return true;

        tryAttack();
        int buffer = 1000 + 250 * rc.getNumberTowers();

        if (Cache.nearbyEnemies.length > 0 && Cache.nearbyFriends.length <= 2 && rc.getMoney() >= UnitType.MOPPER.moneyCost + 1200) {
            tryBuildToward(UnitType.MOPPER, Cache.nearbyEnemies[0].location);
        }

        if (rc.isActionReady() && rc.getMoney() >= UnitType.SOLDIER.moneyCost + buffer) {
            // Logic right now = the bigger the map the more splashers you want
//            double splasherProbability = 0.5;
//            if (rc.getMapHeight() * rc.getMapWidth() >= 2500) {
//                splasherProbability = 0.9;
//            }
//            double splasherProbability = 0.5 * Math.max(1,Math.max(rc.getMapHeight(), rc.getMapWidth()) / 30);
            double mapSize = rc.getMapHeight() * rc.getMapWidth();
            double factor = Math.exp(mapSize / 1200); // at least at most e^3 = 20
            double splasherProbability = 0.3 + (0.5 * ((factor - 1) / (1 + factor))); // [0.5, 0.9]
//            if (rc.getRoundNum() >= 200 * Math.max(rc.getMapHeight(), rc.getMapWidth()) / 60 && FastMath.fakefloat() < (0.5 * Math.max(1,Math.max(rc.getMapHeight(), rc.getMapWidth()) / 40))) {
            if (rc.getRoundNum() >= Math.max(100, 300 * Math.max(rc.getMapHeight(), rc.getMapWidth())) / 60 && FastMath.fakefloat() < splasherProbability) {
                tryBuildToward(UnitType.SPLASHER, MapRecorder.getSymmetricLoc(rc.getLocation()));
            } else if (rc.getRoundNum() > 50 && FastMath.fakefloat() < 0.25) {
                tryBuildToward(UnitType.MOPPER, MapRecorder.getSymmetricLoc(rc.getLocation()));
            } else {
                tryBuildToward(UnitType.SOLDIER, MapRecorder.getSymmetricLoc(rc.getLocation()));
            }
        }
        return false;
    }

    public static void tryBuildToward(UnitType unitType, MapLocation target) throws GameActionException {
        // do not check money
        MapInfo infos[] = rc.senseNearbyMapInfos(GameConstants.BUILD_ROBOT_RADIUS_SQUARED);
        MapInfo bestInfo = null;
        for (int i = infos.length; --i >= 0;) {
            MapInfo info = infos[i];
            if (rc.canBuildRobot(unitType, info.getMapLocation())) {
                if (bestInfo == null ||
                        !bestInfo.getPaint().isAlly() && info.getPaint().isAlly() ||
                        bestInfo.getMapLocation().distanceSquaredTo(target) > info.getMapLocation().distanceSquaredTo(target)) {
                    bestInfo = info;
                }
            }
        }
        if (bestInfo != null) {
            rc.buildRobot(unitType, bestInfo.getMapLocation());
        }
    }

    public static void tryAttack() throws GameActionException {
        // find single attack target
        int aoeDamage = rc.getType().aoeAttackStrength;
        // TODO need better estimate of how many defense towers
        int attackDamage = rc.getType().attackStrength
                + GameConstants.EXTRA_DAMAGE_FROM_DEFENSE_TOWER * getNumDefenseTower();
        double bestValue = Double.MIN_VALUE;
        MapLocation attackLoc = null;
        for (RobotInfo r : rc.senseNearbyRobots(rc.getType().actionRadiusSquared, oppTeam)) {
            if (r.health <= aoeDamage)
                continue;
            double targetValueChips = r.type.moneyCost + r.paintAmount * 2;
            int round2kill = Math.ceilDiv(r.health, (attackDamage + aoeDamage));
            double valuePerAttack = targetValueChips / round2kill;
            if (valuePerAttack > bestValue) {
                attackLoc = r.location;
                bestValue = valuePerAttack;
            }
        }
        if (rc.canAttack(attackLoc))
            rc.attack(attackLoc);

        // AOE attack
        if (rc.canAttack(null))
            rc.attack(null);
    }

    public static boolean endTurn() throws GameActionException {
        if (rc.getPaint() == 0 && rc.getType() == UnitType.LEVEL_ONE_MONEY_TOWER && rc.getMoney() > 1500 && checkPaint()) {
            shouldRespawn = true;
        } else {
            shouldRespawn = false;
        }

        Comms.sendTowerHeartbeat(null, MapRecorder.symmetry, Util.loc2int(rc.getLocation()),
                shouldRespawn? 1 : 0, canProvidePaint? 1 : 0, Util.loc2int(target));
        int messsagesSent = 0;
        for (int i = Cache.nearbyFriends.length; --i >= 0;) {
            if (rc.canSendMessage(Cache.nearbyFriends[i].location)) {
                messsagesSent += Comms.sendTowerHeartbeat(Cache.nearbyFriends[i].location,
                        MapRecorder.symmetry, Util.loc2int(rc.getLocation()),
                        shouldRespawn? 1 : 0, canProvidePaint? 1 : 0, Util.loc2int(target));
            }
        }
        if (shouldRespawn && messsagesSent > 0) {
            rc.disintegrate();
        }

        // symmetry go last plz
        if (Unit.endTurn())
            return true;
        return false;
    }

    private static boolean checkPaint() throws GameActionException {
        int pattern = GameConstants.MONEY_TOWER_PATTERN;
        int myPaintCnt = 0;
        for (int i = 25; --i >= 0;) {
            int shift_cnt = 25 - i - 1;
            int x = (i % 5) - 2;
            int y = (i / 5) - 2;
            MapLocation l1 = rc.getLocation().translate(x, y);
            MapInfo i1 = rc.senseMapInfo(l1);
            switch (i1.getPaint()) {
                case ALLY_PRIMARY:
                    if ((pattern & (1 << shift_cnt)) == 0) {
                        myPaintCnt++;
                    }
                    break;
                case ALLY_SECONDARY:
                    if ((pattern & (1 << shift_cnt)) != 0) {
                        myPaintCnt++;
                    }
                    break;
            }
        }
        return myPaintCnt == 24;
    }
}