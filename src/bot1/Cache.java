package bot1;

import battlecode.common.*;
import bot1.units.Attacker;
import bot1.units.Unit;

public class Cache extends RobotPlayer {
    public static RobotInfo[] nearbyEnemies, nearbyFriends;
    public static MapLocation[] nearbyRuins;
    public static int[] directionPaintCost = new int[9];
    public static int minMoveableCost;
    public static int nearbyMyPaintCnt = 0;
    public static int friendlyMopperCnt, friendlySoldierCnt;
    public static boolean[] canMove;
    public static RobotInfo defenseTower = null;

    public static void update() throws GameActionException {
        nearbyEnemies = rc.senseNearbyRobots(-1, oppTeam);
        nearbyFriends = rc.senseNearbyRobots(-1, myTeam);
        nearbyRuins = rc.senseNearbyRuins(-1);
        nearbyMyPaintCnt = 0;

        for (int i = nearbyRuins.length; --i >= 0; ) {
            if (defenseTower != null && nearbyRuins[i].equals(defenseTower.location))
                defenseTower = null;
            if (myType.isRobotType() && rc.canSenseRobotAtLocation(nearbyRuins[i])) {
                RobotInfo tower = rc.senseRobotAtLocation(nearbyRuins[i]);
                if (tower.team == myTeam &&
                        (tower.type.getBaseType() == UnitType.LEVEL_ONE_PAINT_TOWER || tower.type == UnitType.LEVEL_ONE_MONEY_TOWER))
                    Attacker.addPaintTower(nearbyRuins[i]);
                if (tower.team == myTeam)
                    Attacker.contestedRuins.remove(nearbyRuins[i]);
                if (tower.team == oppTeam && tower.type.getBaseType() == UnitType.LEVEL_ONE_DEFENSE_TOWER) {
                    defenseTower = tower;
                }
            }
            Unit.knownRuins.add(nearbyRuins[i]);
        }

        friendlyMopperCnt = 0;
        friendlySoldierCnt = 0;
        for (int i = nearbyFriends.length; --i >= 0; ) {
            switch (nearbyFriends[i].type) {
                case MOPPER: friendlyMopperCnt++; break;
                case SOLDIER: friendlySoldierCnt++; break;
            }
        }

        // calculate the paint cost of each possible move
        // also check adjacent ally paint count to decide on filling this tile
        // reference
        // https://github.com/battlecode/battlecode25/blob/master/engine/src/main/battlecode/world/InternalRobot.java#L599
        directionPaintCost = new int[9];
        canMove = new boolean[9];
        minMoveableCost = 0x3f3f3f3f;
        if (rc.isMovementReady() && rc.getType().isRobotType()) {
            for (int i = 9; --i >= 0;) {
                Direction dir = Direction.values()[i];
                if (dir != Direction.CENTER && !rc.canMove(dir)) {
                    continue;
                }
                canMove[dir.ordinal()] = true;
                MapLocation loc = rc.adjacentLocation(dir);

                if (defenseTower != null) {
                    int dis = loc.distanceSquaredTo(defenseTower.getLocation());
                    if (dis == 13 || dis == 16) {
                        canMove[dir.ordinal()] = false;
                    }
                }

                for (int j = nearbyEnemies.length; --j >= 0;) {
                    RobotInfo enemy = nearbyEnemies[j];
                    if (enemy.type == UnitType.MOPPER) {
                        if (enemy.location.isWithinDistanceSquared(loc, 8)) {
                            if (enemy.location.isWithinDistanceSquared(loc, 2)) {
                                directionPaintCost[dir.ordinal()] += 5;
                            } else {
                                directionPaintCost[dir.ordinal()] += 2;
                            }
                        }
                    } else if (enemy.type.isTowerType() && myType == UnitType.SPLASHER) {
                        if (loc.isWithinDistanceSquared(enemy.location, enemy.type.actionRadiusSquared)) {
                            canMove[dir.ordinal()] = false;
                        }
                    }
                }
                MapInfo info = rc.senseMapInfo(loc);
                int mopperMultiplier = rc.getType() == UnitType.MOPPER ? GameConstants.MOPPER_PAINT_PENALTY_MULTIPLIER : 1;
                int adjacentFriendCnt = rc.senseNearbyRobots(loc, 2, myTeam).length; // including towers...
                switch (info.getPaint()) {
                    case ALLY_PRIMARY: case ALLY_SECONDARY:
                        directionPaintCost[i] += adjacentFriendCnt;
                        nearbyMyPaintCnt++;
                        break;
                    case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                        directionPaintCost[i] += GameConstants.PENALTY_ENEMY_TERRITORY * mopperMultiplier + adjacentFriendCnt * 2;
                        break;
                    default:
                        directionPaintCost[i] += GameConstants.PENALTY_NEUTRAL_TERRITORY * mopperMultiplier + adjacentFriendCnt;
                        break;
                }
                if (dir != Direction.CENTER)
                    minMoveableCost = Math.min(minMoveableCost, directionPaintCost[i]);
                // when it's too likely we get attacked, don't go to that tile in pathing
                if (directionPaintCost[i] >= 10) {
                    Debug.addIndicatorString("no"+i);
                    canMove[i] = false;
                }
            }
        }
        if (minMoveableCost != 0x3f3f3f3f) {
            minMoveableCost = 0;
        }
    }
}
