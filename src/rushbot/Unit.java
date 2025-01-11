package rushbot;

import battlecode.common.*;
import rushbot.pathing.PathFinder;
import rushbot.pathing.PathingTest;
import rushbot.fast.FastMath;

public class Unit extends RobotPlayer {
    private static int unitSpawned = 0;
    private static MapLocation target = null;
    private static int targetSinceRound = 0;
    private static boolean isReturnHome = false;
    private static MapLocation homeLoc = null;
    private static MapLocation enemyLoc = null;
    private static boolean isAttacking = false;

    public void init() {
        PathFinder.init(rc);
    }
    public void initTurn() {
    }
    public void play() throws GameActionException {
        if (Constants.PATHING_TEST) {
            PathingTest.run(rc);
        }

        if (rc.getType().isTowerType()) {
            Direction dir = Constants.MOVEABLE_DIRECTIONS[rc.getRoundNum() % 8];
            UnitType robotToMake = UnitType.SOLDIER;
            if (rc.canBuildRobot(robotToMake, rc.getLocation().add(dir))) {
                rc.buildRobot(robotToMake, rc.getLocation().add(dir));
                unitSpawned++;
            }
            RobotInfo robots[] = rc.senseNearbyRobots();
            for (RobotInfo robot : robots) {
                if ((robot.getTeam()).equals(rc.getTeam()))
                    continue;
                // attack enemy robot
                if (rc.canAttack(robot.getLocation()))
                    rc.attack(robot.getLocation());
                // perform aoe attack
                if (rc.canAttack(null))
                    rc.attack(null);
                break;
            }
        } else if (rc.getType().isRobotType()) {
            if (homeLoc == null) {
                RobotInfo robots[] = rc.senseNearbyRobots();
                for (RobotInfo robot : robots) {
                    if ((robot.getType().isTowerType()) && (robot.getTeam()).equals(rc.getTeam()))
                        homeLoc = robot.getLocation();
                }
            } else {
                RobotInfo robots[] = rc.senseNearbyRobots();
                for (RobotInfo robot : robots) {
                    if ((robot.getTeam()).equals(rc.getTeam()) || robot.getType().isRobotType())
                        continue;
                    enemyLoc = robot.getLocation();
                    // attack enemy tower
                    if (rc.canAttack(enemyLoc))
                        rc.attack(enemyLoc);
                    break;
                }
            }
            if ((enemyLoc != null) && (rc.canSenseLocation(enemyLoc)) && (!rc.canSenseRobotAtLocation(enemyLoc)))
                enemyLoc = null;

            if ((rc.getPaint() < 90 && rc.getHealth() > 30) && (homeLoc != null)) {
                isReturnHome = true;
                target = homeLoc;
            }

            if (isReturnHome && rc.getLocation().isAdjacentTo(homeLoc)) {
                RobotInfo homeInfo = rc.senseRobotAtLocation(homeLoc);
                if (homeInfo == null) {
                    isReturnHome = false;
                    homeLoc = null;
                } else {
                    int paintToTransfer = Math.min(rc.getType().paintCapacity - rc.getPaint(), homeInfo.paintAmount);
                    if (rc.canTransferPaint(homeLoc, -paintToTransfer)) {
                        rc.transferPaint(homeLoc, -paintToTransfer);
                    }
                }
            }

            if (isReturnHome && rc.getPaint() == rc.getType().paintCapacity) {
                isReturnHome = false;
                target = enemyLoc;
            }

            if ((target == null || rc.getLocation().isWithinDistanceSquared(target, 2))
                    && (!isReturnHome) && (enemyLoc == null)) {
                if (homeLoc != null)
                    target = MapRecorder.getSymmetricLoc(homeLoc);
                else
                    target = new MapLocation(FastMath.rand256() % rc.getMapWidth(), FastMath.rand256() % rc.getMapHeight());
                targetSinceRound = rc.getRoundNum();
            }
            Debug.setIndicatorLine(rc.getLocation(), target, rc.getID() % 255, (rc.getID() + 80) % 255, (rc.getID() + 160) % 255);
            PathFinder.move(target);
        }
    }
    public void endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
    }
}
