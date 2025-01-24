package nosplasher.units;

import battlecode.common.*;
import nosplasher.*;
import nosplasher.fast.FastIterableLocSet;
import nosplasher.pathing.*;

public class Unit extends RobotPlayer {
    public static FastIterableLocSet knownRuins = new FastIterableLocSet(10);
    // all returns mean to exit immediately

    public static boolean init() throws GameActionException {
        return false;
    }

    public static boolean initTurn() throws GameActionException {
        Cache.update();
        Comms.parse_messages();
        return false;
    }

    public static boolean play() throws GameActionException {
        if (Constants.PATHING_TEST) {
            PathingTest.run(rc);
            return true;
        }
        return false;
    }

    public static boolean endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
        return false;
    }

    public static void tryMove(Direction dir) throws GameActionException {
        if (dir == Direction.CENTER)
            return;
        if (rc.canMove(dir)) {
            rc.move(dir);
        }
    }

    public static int getNumDefenseTower() {
        // TODO, unimportant
        return rc.getType().getBaseType() == UnitType.LEVEL_ONE_DEFENSE_TOWER ? 1 : 0;
    }

    public static int getEnemyNumDefenseTower() {
        // TODO
        return 0;
    }

    public static boolean canMoveAgain(int paintUsage) {
        // https://github.com/battlecode/battlecode25/blob/master/engine/src/main/battlecode/world/InternalRobot.java#L277
        int paintAmount = rc.getPaint() - paintUsage;
        int paintPercentage = (int) Math.round(paintAmount * 100.0 / myType.paintCapacity);
        if (paintPercentage >= GameConstants.INCREASED_COOLDOWN_THRESHOLD)
            return true;
        int movementCooldown = rc.getMovementCooldownTurns() + (int) Math.round(GameConstants.MOVEMENT_COOLDOWN
                * (GameConstants.INCREASED_COOLDOWN_INTERCEPT + GameConstants.INCREASED_COOLDOWN_SLOPE * paintPercentage) / 100.0);
        return movementCooldown < GameConstants.COOLDOWN_LIMIT;
    }

    public static boolean canAttackAgain(int paintUsage) {
        Debug.betterAssert(myType == UnitType.SOLDIER, "soldier only");
        // https://github.com/battlecode/battlecode25/blob/master/engine/src/main/battlecode/world/InternalRobot.java#L277
        int paintAmount = rc.getPaint() - paintUsage;
        int paintPercentage = (int) Math.round(paintAmount * 100.0 / myType.paintCapacity);
        if (paintPercentage >= GameConstants.INCREASED_COOLDOWN_THRESHOLD)
            return true;
        int actionCooldown = rc.getActionCooldownTurns() + (int) Math.round(10
                * (GameConstants.INCREASED_COOLDOWN_INTERCEPT + GameConstants.INCREASED_COOLDOWN_SLOPE * paintPercentage) / 100.0);
        return actionCooldown < GameConstants.COOLDOWN_LIMIT;
    }

    public static double getEffectivePaintCost(int damage) {
        return getEffectivePaintCost(rc.getType().moneyCost, rc.getPaint(), damage);
    }

    public static double getEffectivePaintCost(RobotInfo enemy, int damage) {
        return getEffectivePaintCost(enemy.type.moneyCost, enemy.paintAmount, damage);
    }

    public static double getEffectivePaintCost(int moneyCost, int paintAmount, int damage) {
        if (damage == 0)
            return 0;
        if (damage < 0)
            Debug.failFast("negative damage??");
        // make the paint/money factor 4 to balance out a bit
        double targetValuePaint = moneyCost / 4.0 + paintAmount;
        int round2kill = Math.ceilDiv(paintAmount, damage);
        return targetValuePaint / round2kill;
    }
}
