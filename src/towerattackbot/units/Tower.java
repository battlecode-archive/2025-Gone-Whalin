package towerattackbot.units;

import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;

public class Tower extends Unit {
    public static boolean play() throws GameActionException {
        if (Unit.play())
            return true;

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
        return false;
    }
}
