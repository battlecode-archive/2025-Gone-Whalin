package rushbot;

import battlecode.common.*;

public class Cache extends RobotPlayer {
    public static RobotInfo[] nearbyEnemies, nearbyFriends;
    public static int[] directionPaintCost = new int[9];
    public static int minMoveableCost;

    public static void update() throws GameActionException {
        nearbyEnemies = rc.senseNearbyRobots(-1, oppTeam);
        nearbyFriends = rc.senseNearbyRobots(-1, myTeam);

        // reference
        // https://github.com/battlecode/battlecode25/blob/master/engine/src/main/battlecode/world/InternalRobot.java#L599
        directionPaintCost = new int[9];
        minMoveableCost = 0x3f3f3f3f;
        if (rc.isMovementReady() && rc.getType().isRobotType()) {
            for (int i = 9; --i >= 0;) {
                Direction dir = Direction.values()[i];
                if (dir != Direction.CENTER && !rc.canMove(dir)) {
                    continue;
                }
                MapLocation loc = rc.adjacentLocation(dir);
                MapInfo info = rc.senseMapInfo(loc);
                int mopperMultiplier = rc.getType() == UnitType.MOPPER ? GameConstants.MOPPER_PAINT_PENALTY_MULTIPLIER : 1;
                int adjacentFriendCnt = rc.senseNearbyRobots(loc, 2, myTeam).length; // including towers...
                switch (info.getPaint()) {
                    case ALLY_PRIMARY: case ALLY_SECONDARY:
                        directionPaintCost[i] = adjacentFriendCnt;
                        break;
                    case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                        directionPaintCost[i] = GameConstants.PENALTY_ENEMY_TERRITORY * mopperMultiplier + adjacentFriendCnt * 2;
                        break;
                    default:
                        directionPaintCost[i] = GameConstants.PENALTY_NEUTRAL_TERRITORY * mopperMultiplier + adjacentFriendCnt;
                        break;
                }
                if (dir != Direction.CENTER)
                    minMoveableCost = Math.min(minMoveableCost, directionPaintCost[i]);
            }
        }
    }
}
