package bot1.units;

import battlecode.common.*;
import bot1.Cache;
import bot1.Constants;
import bot1.Debug;
import bot1.MapRecorder;
import bot1.pathing.PathFinder;

public class Splasher extends Attacker {
    public static boolean shouldStepAttack;
//    private static Splasher.MicroDirection[] micros;
    private static Splasher.MicroDirection bestMicro;
    private static Splasher.MicroDirectionPaint bestPaintMicro;


    public static boolean play() throws GameActionException {
        if (Attacker.play())
            return true;
        if (micro()) {
            Debug.addIndicatorString(Debug.MICRO, "micro");
            return true;
        }

        // Return to tower if out of paint
        if (shouldReturnToTower()) {
            returnToTower();
            return false;
        }

        MapLocation closestFriend = null;
        for (int i = Cache.nearbyFriends.length; --i >= 0;) {
            RobotInfo r = Cache.nearbyFriends[i];
            if (r.type == UnitType.SOLDIER && r.paintAmount > 100) {
                if (closestFriend == null ||
                        rc.getLocation().distanceSquaredTo(closestFriend) > rc.getLocation().distanceSquaredTo(r.location)) {
                    closestFriend = r.location;
                }
            }
        }
        if (closestFriend != null) {
            PathFinder.move(closestFriend.add(closestFriend.directionTo(rc.getLocation())));
        } else {
            MapLocation target = MapRecorder.getSymmetricLoc(mySpawnRuin);
            PathFinder.move(target);
        }
        return false;
    }

    public static boolean micro() throws GameActionException {
        if (Cache.nearbyEnemies.length != 0) {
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
        tryPaint(true);
        bestPaintMicro = getBestPaintMicro();
        if (bestPaintMicro == null) {
            return false;
        }
        if (bestPaintMicro.dir != Direction.CENTER)
            rc.move(bestPaintMicro.dir);
        tryPaint(false);
        Debug.addIndicatorString(Debug.MICRO, "splasher paint micro");
        return true;
    }

    private static Splasher.MicroDirection getBestMicro() throws GameActionException {
        shouldStepAttack = true;
        Splasher.MicroDirection[] micros = new Splasher.MicroDirection[9];
        for (int i = 9; --i >= 0;)
            micros[i] = new Splasher.MicroDirection(Constants.ALL_DIRECTIONS[i]);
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
        Splasher.MicroDirection micro = micros[8];
        int canBeAttacked = 0;
        for (int i = 0; i < 8; ++i) {
            canBeAttacked |= micros[i].canBeAttacked;
            if (micros[i].isBetterThan(micro)) micro = micros[i];
        }
        if (canBeAttacked == 0)
            return null;
        return micro;
    }

    private static Splasher.MicroDirectionPaint getBestPaintMicro() throws GameActionException {
        shouldStepAttack = true;
        Splasher.MicroDirectionPaint[] micros = new Splasher.MicroDirectionPaint[9];
        for (int i = 9; --i >= 0;)
            micros[i] = new Splasher.MicroDirectionPaint(Constants.ALL_DIRECTIONS[i]);
        RobotInfo[] enemies = Cache.nearbyEnemies;

        micros[0].update();
        micros[1].update();
        micros[2].update();
        micros[3].update();
        micros[4].update();
        micros[5].update();
        micros[6].update();
        micros[7].update();
        micros[8].update();


        // TODO consider skipping micro stage when there is a giant wall
        Splasher.MicroDirectionPaint micro = micros[8];
        for (int i = 0; i < 8; ++i) {
            if (micros[i].isBetterThan(micro)) micro = micros[i];
        }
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

    private static void tryPaint(boolean beforeMicro) throws GameActionException {
        if (!rc.isActionReady())
            return;
        // Iterate over all locations within the attack radius
        int maxTilesPaintable = 0;
        MapLocation bestTarget = null;
        for (MapLocation attackableLoc : rc.getAllLocationsWithinRadiusSquared(rc.getLocation(),myType.actionRadiusSquared)) {
            int tilesPainted = 0;

            // Check each tile in the circular area of effect
            for (MapInfo aoeLoc : rc.senseNearbyMapInfos(attackableLoc, 4)) {
                if (rc.onTheMap(aoeLoc.getMapLocation()) && aoeLoc.getPaint() != PaintType.ALLY_PRIMARY && aoeLoc.getPaint() != PaintType.ALLY_SECONDARY) {
                    tilesPainted++; // Paint empty tiles
                }
            }

            // Update the best target if this location paints more tiles
            if (tilesPainted > maxTilesPaintable) {
                maxTilesPaintable = tilesPainted;
                bestTarget = attackableLoc;
            }
        }
        if (beforeMicro && maxTilesPaintable < 5) { // Not worth it to attack if beforeMicro and few tiles paintable
            return;
        }
        if (rc.canAttack(bestTarget)) {
            rc.attack(bestTarget);
        }
    }

    // Function to check if attacker should return to nearest tower to refill paint
    public static boolean shouldReturnToTower() {
        return rc.getPaint() <= 50;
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

        boolean isBetterThan(Splasher.MicroDirection other) {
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

    static class MicroDirectionPaint {
        // xsquare micro: evaluate/update each direction separately
        // reference https://github.com/IvanGeffner/Battlecode23/blob/master/fortytwo/MicroAttacker.java
        Direction dir;
        MapLocation loc;
        int canMove;
        int canPaintNumTiles;
        int canAttack;
        int canKill;
        int canBeAttacked;
        int canMoveAttackAgain;
        int paintCost;
        MapLocation bestTarget;

        public MicroDirectionPaint(Direction dir) throws GameActionException {
            this.dir = dir;
            this.loc = rc.getLocation().add(dir);
            paintCost = Cache.directionPaintCost[dir.ordinal()];
//            canMoveAttackAgain = shouldStepAttack && canAttackAgain(paintCost) && canMoveAgain(paintCost) ? 1 : 0;
            if (dir == Direction.CENTER || rc.canMove(dir)) {
                canMove = 1;
            }
        }

        void update() throws GameActionException {
//            MapLocation bestTarget = null;
            int maxTilesPaintable = 0;

            // Iterate over all locations within the attack radius
            for (MapLocation attackableLoc : rc.getAllLocationsWithinRadiusSquared(loc,myType.actionRadiusSquared)) {
                int tilesPainted = 0;

                // Check each tile in the circular area of effect
                for (MapInfo aoeLoc : rc.senseNearbyMapInfos(attackableLoc, 4)) {
                    if (rc.onTheMap(aoeLoc.getMapLocation()) && aoeLoc.getPaint() != PaintType.ALLY_PRIMARY && aoeLoc.getPaint() != PaintType.ALLY_SECONDARY) {
                        tilesPainted++; // Paint empty tiles
                    }
                }

                // Update the best target if this location paints more tiles
                if (tilesPainted > maxTilesPaintable) {
                    maxTilesPaintable = tilesPainted;
                    bestTarget = attackableLoc;
                }
            }

            canPaintNumTiles = maxTilesPaintable;
        }

        boolean isBetterThan(Splasher.MicroDirectionPaint other) {
            if (canMove != other.canMove) return canMove > other.canMove;
            if (canPaintNumTiles != other.canPaintNumTiles) return canPaintNumTiles > other.canPaintNumTiles;
//            if (canKill != other.canKill) return canKill > other.canKill;
//            if (canMoveAttackAgain != other.canMoveAttackAgain) return canMoveAttackAgain > other.canMoveAttackAgain;
//            if (canMoveAttackAgain > 0) {
//                if (canAttack != other.canAttack) return canAttack > other.canAttack;
//                if (canBeAttacked != other.canBeAttacked) return canBeAttacked < other.canBeAttacked;
//            } else {
//                if (canBeAttacked != other.canBeAttacked) return canBeAttacked < other.canBeAttacked;
//            }
            if (paintCost != other.paintCost) return paintCost < other.paintCost;
            return false;
        }
    }

}
