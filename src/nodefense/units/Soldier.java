package nodefense.units;

import battlecode.common.*;
import nodefense.*;
import nodefense.fast.FastIterableLocSet;
import nodefense.fast.FastLocIntMap;
import nodefense.pathing.PathFinder;


public class Soldier extends Attacker {
    private static final int STATE_DEFAULT = 1;
    private static final int STATE_RUSHING = 2;
    private static int state = STATE_DEFAULT;

    public static boolean shouldStepAttack;
    private static MicroDirection bestMicro;

    public static boolean init() throws GameActionException {
        if (Attacker.init())
            return true;
        // if i dont know where to get paint, first priority should be to get paint
        if (rc.getRoundNum() <= 5 && Attacker.paintLocations.size > 0 && H * W <= 1600)
            state = STATE_RUSHING;
        return false;
    }

    public static boolean play() throws GameActionException {
        if (Attacker.play())
            return true;
        if (micro())
            return true;
        if (tryRuin())
            return true;
        if (rush())
            return true;
        if (returnHome())
            return true;

        explore();
        tryPaint();
        return false;
    }

    private static boolean rush() throws GameActionException {
        MapLocation target = MapRecorder.getSymmetricLoc(mySpawnRuin);
        if (state == STATE_RUSHING) {
            int cost2rush = Util.distance(rc.getLocation(), target) + 100;
            if (cost2rush > rc.getPaint()) {
                // cannot complete rush
                state = STATE_DEFAULT;
            }
            if (rc.canSenseLocation(target) && rc.senseMapInfo(target).hasRuin()
                    && (!rc.canSenseRobotAtLocation(target) || rc.senseRobotAtLocation(target).team == myTeam)) {
                // target destroyed
                state = STATE_DEFAULT;
            }
        }
        if (state == STATE_DEFAULT) {
            return false;
        }
        PathFinder.move(target);
        Debug.addIndicatorString(Debug.INFO, "rushing");
        return true;
    }

    private static void tryPaint() throws GameActionException {
        int roundLimit = 100;
        if (H * W >= 2500)
            roundLimit = 300;
        else if (H * W >= 1600)
            roundLimit = 200;

        if (rc.getRoundNum() < roundLimit || rc.getNumberTowers() < 4 || !rc.isActionReady())
            return;
        MapInfo[] infos = rc.senseNearbyMapInfos(myType.actionRadiusSquared);
        for (int i = infos.length; --i >= 0;) {
            MapInfo info = infos[i];
            if (info.getPaint() == PaintType.EMPTY && rc.canAttack(info.getMapLocation())) {
                rc.attack(info.getMapLocation());
                return;
            }
        }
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
        int canDie = 0;
        for (int i = 0; i < 8; ++i) {
            canBeAttacked |= micros[i].canBeAttacked;
            canDie |= micros[i].canDie;
            if (micros[i].isBetterThan(micro)) micro = micros[i];
        }
        if (canBeAttacked == 0)
            return null;
        if (canDie > 0) {
            for (int i = 8; --i >= 0;) {
                Cache.canMove[i] = micros[i].canBeAttacked <= 0;
            }
            return null;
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
        int canDie;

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
                    if(enemy.location.isWithinDistanceSquared(loc, enemy.type.actionRadiusSquared)) {
                        canBeAttacked += enemy.type.attackStrength + enemy.type.aoeAttackStrength;
                        if (canBeAttacked >= rc.getHealth())
                            canDie = 1;
                    }
                    if (rc.isActionReady()) {
                        if (enemy.location.isWithinDistanceSquared(loc, myType.actionRadiusSquared)) {
                            canAttack = Math.max(canAttack, 5000 - enemy.health);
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
            if (canDie != other.canDie) return canDie < other.canDie;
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

    public static FastLocIntMap ruinToProcessedRoundDivTen = new FastLocIntMap();
    private static MapLocation ruinTarget = null;
    private static boolean tryRuin() throws GameActionException {
        // TODO we need to make sure that each ruin has at least one of our paint on it
        //  so enemy soldier can't take it
        // may need bytecode optimization

        if (ruinTarget == null) {
            for (MapLocation ruinLoc : Cache.nearbyRuins) {
                int lastProcessedRound = ruinToProcessedRoundDivTen.getVal(ruinLoc) * 10;
                if (state == STATE_RUSHING) {
                    // while rushing, do not ever move to ruin, only paint if necessary
//                    if (ruinLoc.x >= rc.getMapWidth() / 4 && ruinLoc.x <= rc.getMapWidth() * 3 / 4 && ruinLoc.y >= rc.getMapHeight() / 4 && ruinLoc.y <= rc.getMapHeight() * 3 / 4) {
//                        System.out.println("Building defense tower");
//                        tryPatternAndCheckShouldStop(ruinLoc, GameConstants.DEFENSE_TOWER_PATTERN);
//                    } else {
                    tryPatternAndCheckShouldStop(ruinLoc, GameConstants.MONEY_TOWER_PATTERN);
//                    }
                    continue;
                }
                // don't reprocess a ruin within 50 rounds, we probably can't do anything anyway
                if (lastProcessedRound < 0 || lastProcessedRound < rc.getRoundNum() - 50) {
                    Debug.addIndicatorString(Debug.MICRO, "set" + ruinLoc);
                    ruinTarget = ruinLoc;
                    ruinToProcessedRoundDivTen.set(ruinLoc, rc.getRoundNum() / 10);
                    break;
                }
            }
        }

        if (ruinTarget == null)
            return false;

        // Choose pattern based on ruinLoc
        int pattern = GameConstants.MONEY_TOWER_PATTERN;
//        if (ruinTarget.x >= rc.getMapWidth() / 4 && ruinTarget.x <= rc.getMapWidth() * 3 / 4 && ruinTarget.y >= rc.getMapHeight() / 4 && ruinTarget.y <= rc.getMapHeight() * 3 / 4) {
//            pattern = GameConstants.DEFENSE_TOWER_PATTERN;
//        }
        Debug.addIndicatorString(Debug.MICRO, "ruin" + ruinTarget);
        if (rc.senseNearbyRobots(ruinTarget, 2, myTeam).length > 2) {
            // if a ruin is already congested, don't go
            Debug.addIndicatorString(Debug.MICRO, "congest");
            ruinTarget = null;
            return false;
        }

        if (tryPatternAndCheckShouldStop(ruinTarget, pattern)) {
            ruinTarget = null;
            return false;
        }
        if (rc.getLocation().isAdjacentTo(ruinTarget)) {
            Direction dir2target = rc.getLocation().directionTo(ruinTarget);
            tryMove(dir2target.rotateLeft());
            tryMove(dir2target.rotateRight());
        } else {
            PathFinder.move(ruinTarget);
        }
        if (tryPatternAndCheckShouldStop(ruinTarget, pattern)) {
            ruinTarget = null;
            return false;
        }
        return false;
    }

    private static boolean tryPatternAndCheckShouldStop(MapLocation center, int pattern) throws GameActionException {
        // bytecode cost 2k
        if (!rc.isActionReady())
            return false;
        if (rc.getPaint() < 10)
            return false;

        RobotInfo tower = null;
        if (rc.canSenseRobotAtLocation(center)) {
            tower = rc.senseRobotAtLocation(center);
            if (!tower.type.isTowerType())
                tower = null;
        }
        if (tower != null) {
            if (tower.team == oppTeam) {
                contestedRuins.add(center);
                return true;
            }
            // for level > 1 tower, they should never deconstruct so no need to paint them early
            if (tower.type.level > 1 && rc.getRoundNum() < 100)
                return true;
        }

        MapLocation loc2paint = null;
        boolean useSecondaryColor = false;
        int enemyPaintCnt = 0;
        int myPaintCnt = 0;

        for (int i = 25; --i >= 0;) {
            int shift_cnt = 25 - i - 1;
            int x = (i % 5) - 2;
            int y = (i / 5) - 2;
            MapLocation l1 = center.translate(x, y);
            if (rc.canSenseLocation(l1)) {
                MapInfo i1 = rc.senseMapInfo(l1);
                switch (i1.getPaint()) {
                    case ALLY_PRIMARY:
                        if ((pattern & (1 << shift_cnt)) != 0) {
                            if (rc.canPaint(l1)) {
                                loc2paint = l1;
                                useSecondaryColor = true;
                            }
                        } else {
                            myPaintCnt++;
                        }
                        break;
                    case ALLY_SECONDARY:
                        if ((pattern & (1 << shift_cnt)) == 0) {
                            if (rc.canPaint(l1)) {
                                loc2paint = l1;
                                useSecondaryColor = false;
                            }
                        } else {
                            myPaintCnt++;
                        }
                        break;
                    case EMPTY:
                        if (rc.canPaint(l1)) {
                            loc2paint = l1;
                            useSecondaryColor = (pattern & (1 << shift_cnt)) != 0;
                        }
                        break;
                    case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                        enemyPaintCnt++;
                        break;
                }
            }
        }
        if (enemyPaintCnt > 0 && myPaintCnt > 0) {
            contestedRuins.add(center);
            // it's a contested ruin, no need to continue painting in the first few rounds
            if (loc2paint == null || rc.getRoundNum() < 100) {
                return true;
            }
        }
        if (state == STATE_RUSHING && myPaintCnt > 0) {
            return true;
        }
        if (loc2paint != null) {
            rc.attack(loc2paint, useSecondaryColor);
            if (rc.getPaint() < 5 * (24 - myPaintCnt)) {
                // cannot finish this, fill paint and come back again
                contestedRuins.add(center);
                contestRuinTarget = center;
                needReturnHome = true;
                return true;
            }
            return enemyPaintCnt > 0;
        }
        // if enemy has painted the whole pattern, we can't do anything
        if (enemyPaintCnt >= 24) {
            contestedRuins.add(center);
            return true;
        }
        // if a tower is built and paint is good, nothing to do
        if (myPaintCnt >= 24 && tower != null)
            return true;
        if (myPaintCnt >= 24 && rc.getNumberTowers() == 25)
            return true;
        // build the relevant tower
        switch (pattern) {
            case GameConstants.MONEY_TOWER_PATTERN:
                if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_MONEY_TOWER, center)) {
                    rc.completeTowerPattern(UnitType.LEVEL_ONE_MONEY_TOWER, center);
                    mySpawnRuin = center;
                    return true;
                }
                break;
            case GameConstants.DEFENSE_TOWER_PATTERN:
                if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_DEFENSE_TOWER, center)) {
                    rc.completeTowerPattern(UnitType.LEVEL_THREE_DEFENSE_TOWER, center);
                    mySpawnRuin = center;
                    return true;
                }
                break;
            case GameConstants.PAINT_TOWER_PATTERN:
                if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, center)) {
                    rc.completeTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, center);
                    mySpawnRuin = center;
                    return true;
                }
                break;
        }
        return false;
    }
}
