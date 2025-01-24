package nodefense.units;

import battlecode.common.*;
import nodefense.*;
import nodefense.pathing.BFS20;
import nodefense.pathing.PathFinder;

import java.nio.file.Path;

public class Mopper extends Attacker {
    private static MicroDirection[] micros;
    private static boolean hasRushed = false;

    public static boolean play() throws GameActionException {
        if (Attacker.play())
            return true;
        // Give paint to nearby allies with 0 paint to save them
        trySaveDeadAlly();
        if (micro()) {
            Debug.addIndicatorString(Debug.MICRO, "micro");
            return true;
        }
        if (returnHome())
            return true;
        tryErase();
//        MapLocation target = MapRecorder.getSymmetricLoc(mySpawnRuin);
//        if (rc.canSenseLocation(target) && rc.senseMapInfo(target).hasRuin()
//                && (!rc.canSenseRobotAtLocation(target) || rc.senseRobotAtLocation(target).team == myTeam)) {
//            hasRushed = true;
//        }
//        if (hasRushed || rc.getID() % 2 == 0) {
        explore();
//        } else {
//            PathFinder.move(target);
//        }
        return false;
    }

    private static void trySaveDeadAlly() throws GameActionException {
        if (rc.getPaint() <= myType.paintCapacity / 2) {
            return;
        }
        for (RobotInfo nearbyFriend: Cache.nearbyFriends) {
            if (nearbyFriend.paintAmount == 0 && rc.canTransferPaint(nearbyFriend.location, 10)) {
                rc.transferPaint(nearbyFriend.location, 10);
            }
        }
    }

    private static void tryErase() throws GameActionException {
        MapInfo[] infos = rc.senseNearbyMapInfos(-1);
        MapLocation bestTarget = null;
        double bestDistance = Double.MAX_VALUE;
        for (int i = infos.length; --i >= 0;) {
            MapInfo info = infos[i];
            if (info.getPaint().isEnemy()) {
                if (rc.canAttack(info.getMapLocation())) {
                    rc.attack(info.getMapLocation());
                    return;
                }
                if (!rc.isMovementReady())
                    return;
                double dis = BFS20.getDis(info.getMapLocation());
                if (dis < bestDistance) {
                    bestDistance = dis;
                    bestTarget = info.getMapLocation();
                }
            }
        }
        if (bestDistance < 50) {
            PathFinder.move(bestTarget);
            if (rc.canAttack(bestTarget)) {
                rc.attack(bestTarget);
            }
        }
    }

    private static boolean micro() throws GameActionException {
        if (Cache.nearbyEnemies.length == 0)
            return false;

        micros = new MicroDirection[9];
        for (int i = 9; --i >= 0;)
            micros[i] = new MicroDirection(Constants.ALL_DIRECTIONS[i]);
        RobotInfo[] enemies = Cache.nearbyEnemies;
        for (int i = enemies.length;
             --i >= 0 && Clock.getBytecodesLeft() >= Constants.MICRO_MIN_BYTECODE_REMAINING;) {
            RobotInfo enemy = enemies[i];
            processEnemy(enemy);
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
        for (int i = 0; i < 8; ++i) {
            micros[i].calculateScore();
        }

        if (rc.isActionReady()) {
            // consider whether we should do offense first and then move
            MicroDirection bestOffenseMove = null;
            MicroDirection bestMoveOffense = null;
            for (int i = 0; i < 7; ++i) {
                if (micros[i].canMove > 0 && micros[i].canBeAttacked == 0 &&
                        (bestOffenseMove == null || micros[i].paintCost < bestOffenseMove.paintCost)) {
                    bestOffenseMove = micros[i];
                }
                if (micros[i].canMove > 0 && micros[i].canBeAttacked == 0 &&
                        (bestMoveOffense == null || micros[i].bestOffenseScore - micros[i].paintCost > bestMoveOffense.bestOffenseScore - bestMoveOffense.paintCost)) {
                    bestMoveOffense = micros[i];
                }
            }
            if (bestOffenseMove != null && bestMoveOffense != null) {
                double offenseMoveScore = micros[8].bestOffenseScore - bestOffenseMove.paintCost;
                double moveOffenseScore = bestMoveOffense.bestOffenseScore - bestMoveOffense.paintCost;
                if (offenseMoveScore > moveOffenseScore) {
                    Debug.addIndicatorString(Debug.MICRO, "attstep");
                    execute_offense(bestOffenseMove);
                    rc.move(bestOffenseMove.dir);
                    return true;
                }
                Debug.addIndicatorString(Debug.MICRO, "stepfirst");
            }
        }

        // TODO consider skipping micro stage when there is a giant wall separating us and enemy
        MicroDirection micro = micros[8];
        for (int i = 0; i < 8; ++i) {
            if (micros[i].isBetterThan(micro)) micro = micros[i];
        }
        if (micro.dir.equals(Direction.CENTER) && micro.bestOffenseScore <= 0) {
            Debug.addIndicatorString(Debug.INFO, "quitmicro");
            for (int i = 8; --i >= 0;) {
                Cache.canMove[i] = micros[i].canBeAttacked <= 0;
            }
            return false;
        }
        if (micro.dir != Direction.CENTER) {
            rc.move(micro.dir);
        }
        if (rc.isActionReady() && micro.bestOffenseScore > 0) {
            execute_offense(micro);
        }
        return true;
    }

    public static void execute_offense(MicroDirection micro) throws GameActionException {
        Debug.addIndicatorString(Debug.MICRO,
                String.format("swing%.1fatt%.1f", micro.bestSwingScore, micro.bestAttackScore));
        if (micro.bestToSwing) {
            if (rc.canMopSwing(micro.bestSwingDir)) {
                rc.mopSwing(micro.bestSwingDir);
            } else {
                Debug.failFast("why cant swing");
            }
        } else {
            if (rc.canAttack(micro.bestAttackTarget)) {
                rc.attack(micro.bestAttackTarget);
            } else {
                Debug.failFast("why cant attack");
            }
        }
    }

    private static class MicroDirection {
        // xsquare micro: evaluate/update each direction separately
        // reference https://github.com/IvanGeffner/Battlecode23/blob/master/fortytwo/MicroAttacker.java
        Direction dir;
        MapLocation loc;
        int canMove;
        double paintCost;
        int canBeAttacked;

        boolean bestToSwing = false;
        double bestOffenseScore;
        MapLocation bestAttackTarget;
        double bestAttackScore;
        double[] swingScore;
        double bestSwingScore;
        Direction bestSwingDir;

        int minDistanceToEnemy = Integer.MAX_VALUE;

        public MicroDirection(Direction dir) throws GameActionException {
            this.dir = dir;
            this.loc = rc.getLocation().add(dir);
            swingScore = new double[4];
            paintCost = getEffectivePaintCost(Cache.directionPaintCost[dir.ordinal()]);
            if (dir == Direction.CENTER || rc.canMove(dir)) {
                canMove = 1;
            }
        }

        void updateEnemy(RobotInfo enemy) throws GameActionException {
            if (enemy.paintAmount == 0)
                return;
            if (canMove == 0) return;
            switch (enemy.type.getBaseType()) {
                case MOPPER:
                    if (loc.isAdjacentTo(enemy.location)) {
                        // in expectation... they attack us every 3 turns
                        paintCost += (getEffectivePaintCost(10) + getEffectivePaintCost(enemy, Math.min(5, 100 - enemy.paintAmount))) / 3;
                    } else if (loc.isWithinDistanceSquared(enemy.location, 13)) {
                        // in expectation... they mop swing us every 2 turns
                        paintCost += (getEffectivePaintCost(5)) / 2;
                    }
                    // !fall through!
                case SOLDIER:
                case SPLASHER:
                    if (rc.isActionReady() && loc.isAdjacentTo(enemy.location)) {
                        double attackScore = getEffectivePaintCost(enemy, 10) + getEffectivePaintCost(Math.min(5, 100 - rc.getPaint()));
                        if (rc.senseMapInfo(enemy.location).getPaint().isEnemy())
                            attackScore += 5;
                        if (attackScore > bestAttackScore) {
                            bestAttackScore = attackScore;
                            bestAttackTarget = enemy.location;
                        }
                    }
                    if (enemy.location.isWithinDistanceSquared(loc, minDistanceToEnemy)) {
                        minDistanceToEnemy = enemy.location.distanceSquaredTo(loc);
                    }
                    break;
                default:
                    canBeAttacked += enemy.location.isWithinDistanceSquared(loc, enemy.type.actionRadiusSquared)? 1 : 0;
            }
        }

        void updateAlly(RobotInfo ally) throws GameActionException {
            if (canMove == 0) return;
            switch (ally.type.getBaseType()) {
                case MOPPER:
                    break;
                case SOLDIER:
                    break;
                case SPLASHER:
                    break;
                default:
                    break;
            }
        }

        void calculateScore() {
            if (rc.isActionReady()) {
                Direction swingDir = Direction.WEST;
                for (int i = 4; --i >= 0;) {
                    if (swingScore[i] > bestSwingScore) {
                        bestSwingScore = swingScore[i];
                        bestSwingDir = swingDir;
                    }
                    swingDir = swingDir.rotateLeft().rotateLeft();
                }
                bestAttackScore /= 3.0;
                bestSwingScore /= 2.0;
                if (bestSwingScore > bestAttackScore) {
                    bestToSwing = true;
                    bestOffenseScore = bestSwingScore;
                } else {
                    bestToSwing = false;
                    bestOffenseScore = bestAttackScore;
                }
            }
        }

        boolean isBetterThan(MicroDirection other) {
            if (canMove != other.canMove) return canMove > other.canMove;
            if (canBeAttacked != other.canBeAttacked) return canBeAttacked < other.canBeAttacked;
            if (rc.isActionReady()) {
                if (bestOffenseScore - paintCost != other.bestOffenseScore - other.paintCost)
                    return bestOffenseScore - paintCost > other.bestOffenseScore - other.paintCost;
            }  else {
                return paintCost + Math.sqrt(minDistanceToEnemy) < other.paintCost + Math.sqrt(minDistanceToEnemy);
            }
            return false;
        }
    }

    public static void processEnemy(RobotInfo enemy) {
        if (enemy.type.isTowerType() || enemy.paintAmount == 0)
            return;
        double enemyScore = getEffectivePaintCost(enemy.type.moneyCost, enemy.paintAmount, GameConstants.MOPPER_SWING_PAINT_DEPLETION);
        int enemy_dx = enemy.location.x - rc.getLocation().x;
        int enemy_dy = enemy.location.y - rc.getLocation().y;
        switch (enemy_dx) {
            case -3:
                switch (enemy_dy) {
                    case -2:
                        micros[5].swingScore[3] += enemyScore;
                        break;
                    case -1:
                        micros[5].swingScore[3] += enemyScore;
                        micros[6].swingScore[3] += enemyScore;
                        break;
                    case 0:
                        micros[5].swingScore[3] += enemyScore;
                        micros[6].swingScore[3] += enemyScore;
                        micros[7].swingScore[3] += enemyScore;
                        break;
                    case 1:
                        micros[6].swingScore[3] += enemyScore;
                        micros[7].swingScore[3] += enemyScore;
                        break;
                    case 2:
                        micros[7].swingScore[3] += enemyScore;
                        break;
                    default: break;
                }
                break;
            case -2:
                switch (enemy_dy) {
                    case -3:
                        micros[5].swingScore[2] += enemyScore;
                        break;
                    case -2:
                        micros[4].swingScore[3] += enemyScore;
                        micros[5].swingScore[2] += enemyScore;
                        micros[5].swingScore[3] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        break;
                    case -1:
                        micros[4].swingScore[3] += enemyScore;
                        micros[5].swingScore[3] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        micros[6].swingScore[3] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 0:
                        micros[0].swingScore[3] += enemyScore;
                        micros[4].swingScore[3] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[5].swingScore[3] += enemyScore;
                        micros[6].swingScore[3] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        micros[7].swingScore[3] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 1:
                        micros[0].swingScore[3] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[6].swingScore[3] += enemyScore;
                        micros[7].swingScore[3] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 2:
                        micros[0].swingScore[3] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[7].swingScore[0] += enemyScore;
                        micros[7].swingScore[3] += enemyScore;
                        break;
                    default: break;
                }
                break;
            case -1:
                switch (enemy_dy) {
                    case -3:
                        micros[4].swingScore[2] += enemyScore;
                        micros[5].swingScore[2] += enemyScore;
                        break;
                    case -2:
                        micros[3].swingScore[3] += enemyScore;
                        micros[4].swingScore[2] += enemyScore;
                        micros[4].swingScore[3] += enemyScore;
                        micros[5].swingScore[2] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        break;
                    case -1:
                        micros[0].swingScore[2] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[3].swingScore[3] += enemyScore;
                        micros[4].swingScore[3] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 0:
                        micros[0].swingScore[2] += enemyScore;
                        micros[0].swingScore[3] += enemyScore;
                        micros[1].swingScore[3] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[3].swingScore[3] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[4].swingScore[3] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 1:
                        micros[0].swingScore[3] += enemyScore;
                        micros[1].swingScore[3] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        micros[8].swingScore[3] += enemyScore;
                        break;
                    case 2:
                        micros[0].swingScore[0] += enemyScore;
                        micros[0].swingScore[3] += enemyScore;
                        micros[1].swingScore[3] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[7].swingScore[0] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        break;
                    default: break;
                }
                break;
            case 0:
                switch (enemy_dy) {
                    case -3:
                        micros[3].swingScore[2] += enemyScore;
                        micros[4].swingScore[2] += enemyScore;
                        micros[5].swingScore[2] += enemyScore;
                        break;
                    case -2:
                        micros[2].swingScore[2] += enemyScore;
                        micros[3].swingScore[2] += enemyScore;
                        micros[3].swingScore[3] += enemyScore;
                        micros[4].swingScore[2] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[5].swingScore[2] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        break;
                    case -1:
                        micros[0].swingScore[2] += enemyScore;
                        micros[1].swingScore[2] += enemyScore;
                        micros[2].swingScore[2] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[3].swingScore[3] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[6].swingScore[2] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        break;
                    case 0:
                        micros[0].swingScore[2] += enemyScore;
                        micros[1].swingScore[2] += enemyScore;
                        micros[1].swingScore[3] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[3].swingScore[3] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[7].swingScore[2] += enemyScore;
                        break;
                    case 1:
                        micros[1].swingScore[3] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        micros[2].swingScore[3] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[5].swingScore[0] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        break;
                    case 2:
                        micros[0].swingScore[0] += enemyScore;
                        micros[1].swingScore[0] += enemyScore;
                        micros[1].swingScore[3] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        micros[6].swingScore[0] += enemyScore;
                        micros[7].swingScore[0] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        break;
                    default: break;
                }
                break;
            case 1:
                switch (enemy_dy) {
                    case -3:
                        micros[3].swingScore[2] += enemyScore;
                        micros[4].swingScore[2] += enemyScore;
                        break;
                    case -2:
                        micros[2].swingScore[2] += enemyScore;
                        micros[3].swingScore[2] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        micros[4].swingScore[2] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        break;
                    case -1:
                        micros[0].swingScore[2] += enemyScore;
                        micros[1].swingScore[2] += enemyScore;
                        micros[2].swingScore[2] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        micros[8].swingScore[2] += enemyScore;
                        break;
                    case 0:
                        micros[0].swingScore[1] += enemyScore;
                        micros[0].swingScore[2] += enemyScore;
                        micros[1].swingScore[2] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        micros[5].swingScore[1] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        break;
                    case 1:
                        micros[0].swingScore[1] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[4].swingScore[0] += enemyScore;
                        micros[6].swingScore[1] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        break;
                    case 2:
                        micros[0].swingScore[0] += enemyScore;
                        micros[0].swingScore[1] += enemyScore;
                        micros[1].swingScore[0] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        micros[7].swingScore[1] += enemyScore;
                        micros[8].swingScore[0] += enemyScore;
                        break;
                    default: break;
                }
                break;
            case 2:
                switch (enemy_dy) {
                    case -3:
                        micros[3].swingScore[2] += enemyScore;
                        break;
                    case -2:
                        micros[2].swingScore[2] += enemyScore;
                        micros[3].swingScore[1] += enemyScore;
                        micros[3].swingScore[2] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        break;
                    case -1:
                        micros[1].swingScore[2] += enemyScore;
                        micros[2].swingScore[1] += enemyScore;
                        micros[2].swingScore[2] += enemyScore;
                        micros[3].swingScore[1] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        break;
                    case 0:
                        micros[0].swingScore[1] += enemyScore;
                        micros[1].swingScore[1] += enemyScore;
                        micros[1].swingScore[2] += enemyScore;
                        micros[2].swingScore[1] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[3].swingScore[1] += enemyScore;
                        micros[4].swingScore[1] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        break;
                    case 1:
                        micros[0].swingScore[1] += enemyScore;
                        micros[1].swingScore[1] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        micros[2].swingScore[1] += enemyScore;
                        micros[3].swingScore[0] += enemyScore;
                        micros[8].swingScore[1] += enemyScore;
                        break;
                    case 2:
                        micros[0].swingScore[1] += enemyScore;
                        micros[1].swingScore[0] += enemyScore;
                        micros[1].swingScore[1] += enemyScore;
                        micros[2].swingScore[0] += enemyScore;
                        break;
                    default: break;
                }
                break;
            default: break;
        }
    }
}
