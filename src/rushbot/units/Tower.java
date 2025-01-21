package rushbot.units;

import battlecode.common.*;
import rushbot.Cache;
import rushbot.MapRecorder;

public class Tower extends Unit {
    public static boolean play() throws GameActionException {
        if (Unit.play())
            return true;

        tryAttack();

//        if (Cache.nearbyEnemies.length > 0 && Cache.nearbyFriends.length == 0) {
//            tryBuildToward(UnitType.MOPPER, Cache.nearbyEnemies[0].location);
//        }
        if (rc.isActionReady() && rc.getMoney() >= UnitType.SOLDIER.moneyCost) {
            tryBuildToward(UnitType.SOLDIER, MapRecorder.getSymmetricLoc(rc.getLocation()));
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
}
