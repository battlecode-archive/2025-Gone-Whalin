package bot1;

import battlecode.common.*;
import bot1.pathing.PathFinder;
import bot1.units.Attacker;

import java.nio.file.Path;

public class RushStrategy extends RobotPlayer {
    private static MapLocation centerLoc;

    public static void play() throws GameActionException {
        centerLoc = new MapLocation(H / 2, W / 2);
        switch (rc.getType()) {
            case UnitType.LEVEL_ONE_MONEY_TOWER:
                money_tower_play();
                break;
            case UnitType.LEVEL_ONE_PAINT_TOWER:
                paint_tower_play();
                break;
            case UnitType.MOPPER:
                mopper_play();
                break;
            case UnitType.SOLDIER:
                soldier_play();
                break;
        }
    }

    private static void money_tower_play() throws GameActionException {
        Direction dir2center = rc.getLocation().directionTo(centerLoc);
        if (rc.getRoundNum() == 1) {
            rc.buildRobot(UnitType.MOPPER, rc.getLocation().add(dir2center));
        }
        if (rc.getRoundNum() == 3) {
            rc.buildRobot(UnitType.SOLDIER, rc.getLocation().add(dir2center.rotateLeft()));
        }
    }

    private static void paint_tower_play() throws GameActionException {
        Direction dir2center = rc.getLocation().directionTo(centerLoc);
        if (rc.getRoundNum() == 1) {
            rc.buildRobot(UnitType.SOLDIER, rc.getLocation().add(dir2center));
        }
        if (rc.getRoundNum() == 3) {
            rc.buildRobot(UnitType.SOLDIER, rc.getLocation().add(dir2center.rotateLeft()));
        }
    }

    private static boolean goingForAttack = false;
    private static void mopper_play() throws GameActionException {
        RobotInfo robots[] = rc.senseNearbyRobots(GameConstants.BUILD_ROBOT_RADIUS_SQUARED, myTeam);
        int soldierCnt = 0;
        for (int i = robots.length; --i >= 0;) {
            if (robots[i].getType() == UnitType.SOLDIER)
                soldierCnt++;
        }
        if (soldierCnt >= 3)
            goingForAttack = true;
        if (goingForAttack) {
            PathFinder.move(centerLoc);
        } else {
            PathFinder.move(MapRecorder.getSymmetricLoc(Attacker.startingTower.location));
        }
    }

    private static void soldier_play() throws GameActionException {
        RobotInfo robots[] = rc.senseNearbyRobots(GameConstants.BUILD_ROBOT_RADIUS_SQUARED, myTeam);
        for (int i = robots.length; --i >= 0;) {
            if (robots[i].getType() == UnitType.MOPPER)
                PathFinder.move(robots[i].getLocation());
        }
    }
}
