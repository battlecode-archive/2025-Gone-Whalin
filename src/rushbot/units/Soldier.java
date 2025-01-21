package rushbot.units;

import battlecode.common.*;
import rushbot.*;
import rushbot.pathing.PathFinder;

public class Soldier extends Attacker {
    public static boolean shouldStepAttack;
    private static MicroDirection bestMicro;

    public static boolean play() throws GameActionException {
        if (Attacker.play())
            return true;
        if (micro())
            return true;

        MapLocation target = MapRecorder.getSymmetricLoc(mySpawnRuin);
        PathFinder.move(target);
        return false;
    }

    public static boolean micro() throws GameActionException {
        if (Cache.nearbyEnemies.length == 0)
            return false;
        tryAttack();
        bestMicro = getBestMicro();
        if (bestMicro == null)
            return false;
        if (bestMicro.dir != Direction.CENTER)
            rc.move(bestMicro.dir);
        tryAttack();
        Debug.addIndicatorString(Debug.MICRO, "micro");
        return true;
    }

    private static MicroDirection getBestMicro() throws GameActionException {
        shouldStepAttack = true;
        MicroDirection[] micros = new MicroDirection[9];
        for (int i = 9; --i >= 0;)
            micros[i] = new MicroDirection(Constants.ALL_DIRECTIONS[i]);
        RobotInfo[] enemies = Cache.nearbyEnemies;
        for (int i = enemies.length;
             --i >= 0 && Clock.getBytecodesLeft() >= Constants.MICRO_MIN_BYTECODE_REMAINING;) {
            RobotInfo enemy = enemies[i];
            micros[0].updateEnemy(enemy);
            micros[1].updateEnemy(enemy);
            micros[2].updateEnemy(enemy);
            micros[3].updateEnemy(enemy);
            micros[4].updateEnemy(enemy);
            micros[5].updateEnemy(enemy);
            micros[6].updateEnemy(enemy);
            micros[7].updateEnemy(enemy);
            micros[8].updateEnemy(enemy);
        }
        RobotInfo[] allies = Cache.nearbyFriends;
        for (int i = allies.length;
             --i >= 0 && Clock.getBytecodesLeft() >= Constants.MICRO_MIN_BYTECODE_REMAINING;) {
            RobotInfo ally = allies[i];
            if (ally.type == UnitType.SOLDIER) {
                // when there are multiple soldier, synchronize their step attacks
                shouldStepAttack = rc.getRoundNum() % 2 == 0;
            }
            micros[0].updateAlly(ally);
            micros[1].updateAlly(ally);
            micros[2].updateAlly(ally);
            micros[3].updateAlly(ally);
            micros[4].updateAlly(ally);
            micros[5].updateAlly(ally);
            micros[6].updateAlly(ally);
            micros[7].updateAlly(ally);
            micros[8].updateAlly(ally);
        }
        // TODO consider skipping micro stage when there is a giant wall separating us and enemy
        MicroDirection micro = micros[8];
        int canBeAttacked = 0;
        for (int i = 0; i < 8; ++i) {
            canBeAttacked |= micros[i].canBeAttacked;
            if (micros[i].isBetterThan(micro)) micro = micros[i];
        }
        if (canBeAttacked == 0)
            return null;
        return micro;
    }

    private static void tryAttack() throws GameActionException {
        if (!rc.isActionReady())
            return;
        RobotInfo bestTarget = null;
        double bestScore = -Double.MAX_VALUE;
        for (RobotInfo r : rc.senseNearbyRobots(myType.actionRadiusSquared, oppTeam)) {
            if (r.type.isTowerType() && rc.canAttack(r.location))
                rc.attack(r.location);
        }
    }

    static class MicroDirection {
        // xsquare micro: evaluate/update each direction separately
        // reference https://github.com/IvanGeffner/Battlecode23/blob/master/fortytwo/MicroAttacker.java
        Direction dir;
        MapLocation loc;
        int canMove;
        int canAttack;
        int canKill;
        int canBeAttacked;
        int canMoveAttackAgain;
        int paintCost;

        public MicroDirection(Direction dir) throws GameActionException {
            this.dir = dir;
            this.loc = rc.getLocation().add(dir);
            paintCost = Cache.directionPaintCost[dir.ordinal()];
            canMoveAttackAgain = shouldStepAttack && canAttackAgain(paintCost) && canMoveAgain(paintCost)? 1 : 0;
            if (dir == Direction.CENTER || rc.canMove(dir)) {
                canMove = 1;
            }
        }

        void updateEnemy(RobotInfo enemy) throws GameActionException {
            if (canMove == 0) return;
            switch (enemy.type.getBaseType()) {
                case MOPPER: break;
                case SOLDIER: break;
                case SPLASHER: break;
                default:
                    canBeAttacked += enemy.location.isWithinDistanceSquared(loc, enemy.type.actionRadiusSquared)? 1 : 0;
                    if (rc.isActionReady()) {
                        if (enemy.location.isWithinDistanceSquared(loc, myType.actionRadiusSquared)) {
                            canAttack = 1;
                            if (enemy.health <= myType.attackStrength)
                                canKill = 1;
                        }
                    }
            }
        }

        void updateAlly(RobotInfo ally) throws GameActionException {
            if (canMove == 0) return;
            switch (ally.type.getBaseType()) {
                case MOPPER: break;
                case SOLDIER: break;
                case SPLASHER: break;
                default:
                    break;
            }
        }

        boolean isBetterThan(MicroDirection other) {
            if (canMove != other.canMove) return canMove > other.canMove;
            if (canKill != other.canKill) return canKill > other.canKill;
            if (canMoveAttackAgain != other.canMoveAttackAgain) return canMoveAttackAgain > other.canMoveAttackAgain;
            if (canMoveAttackAgain > 0) {
                if (canAttack != other.canAttack) return canAttack > other.canAttack;
                if (canBeAttacked != other.canBeAttacked) return canBeAttacked < other.canBeAttacked;
            } else {
                if (canBeAttacked != other.canBeAttacked) return canBeAttacked < other.canBeAttacked;
            }
            if (paintCost != other.paintCost) return paintCost < other.paintCost;
            return false;
        }
    }
}
