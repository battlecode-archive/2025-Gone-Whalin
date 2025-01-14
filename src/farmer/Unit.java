package farmer;

import battlecode.common.*;
import farmer.pathing.PathFinder;
import farmer.pathing.PathingTest;
import farmer.fast.FastMath;

public class Unit extends RobotPlayer {
    private static int unitSpawned = 0;
    private static MapLocation target = null;
    private static int targetSinceRound = 0;
    private static boolean isReturnHome = false;
    private static MapLocation homeLoc = null;
    private static MapLocation enemyLoc = null;
    private static boolean isAttacking = false;
    private static MapLocation ruinLoc = null;
    private static Direction targetdir = null;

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
            playTower();
        } else if (rc.getType().isRobotType()) {
            playSoldier();
        }
    }

    public void playTower() throws GameActionException {
        // pick a diagonal direction
        if (targetdir == null)
            targetdir = Constants.MOVEABLE_DIRECTIONS[(2 * FastMath.rand256() + 1) % 8];
        else targetdir = targetdir.rotateRight().rotateRight();
        UnitType robotToMake = UnitType.SOLDIER;
        if ((rc.getRoundNum() < 5 || (rc.getMoney() > 1250 && FastMath.rand256() < 16)) && rc.canBuildRobot(robotToMake, rc.getLocation().add(targetdir))) {
            rc.buildRobot(robotToMake, rc.getLocation().add(targetdir));
            unitSpawned++;
        }
        // attack enemies if possible
        RobotInfo robots[] = rc.senseNearbyRobots();
        for (RobotInfo robot : robots) {
            if ((robot.getTeam()).equals(rc.getTeam()))
                continue;
            // single target
            if (rc.canAttack(robot.getLocation()))
                rc.attack(robot.getLocation());
            // aoe
            if (rc.canAttack(null))
                rc.attack(null);
            break;
        }
    }

    public void playSoldier() throws GameActionException {
        if (homeLoc == null) {
            RobotInfo robots[] = rc.senseNearbyRobots();
            for (RobotInfo robot : robots) {
                if (robot.getType().isTowerType() && robot.getTeam().equals(rc.getTeam())) {
                    homeLoc = robot.getLocation();
                    targetdir = rc.getLocation().directionTo(homeLoc).opposite();
                    target = MapRecorder.getExtremeLoc(homeLoc, targetdir);
                }
            }
        }

        if (!isReturnHome && ruinLoc == null) {
            MapInfo[] nearbyTiles = rc.senseNearbyMapInfos();
            // Search for a nearby ruin to complete.
            for (MapInfo tile : nearbyTiles){
                if (tile.hasRuin() && !rc.canSenseRobotAtLocation(tile.getMapLocation())){
                    ruinLoc = tile.getMapLocation();
                    target = ruinLoc;
                }
            }
        }

        if ((rc.getPaint() < 30 && homeLoc != null) || (ruinLoc == null && rc.getLocation().isWithinDistanceSquared(target, 2) && !isReturnHome)) {
            isReturnHome = true;
            target = homeLoc;
        }

        if (isReturnHome && rc.getLocation().isAdjacentTo(homeLoc)) {
            RobotInfo homeInfo = rc.senseRobotAtLocation(homeLoc);
            if (homeInfo == null) {
                isReturnHome = false;
                homeLoc = null;
            } else {
                int paintToTransfer = Math.min(rc.getType().paintCapacity - rc.getPaint(), homeInfo.getPaintAmount());
                if (rc.canTransferPaint(homeLoc, -paintToTransfer)) {
                    rc.transferPaint(homeLoc, -paintToTransfer);
                }
            }
        }

        if (isReturnHome && rc.getPaint() == rc.getType().paintCapacity) {
            isReturnHome = false;
            if (ruinLoc == null) {
                targetdir = targetdir.rotateRight();
                target = MapRecorder.getExtremeLoc(homeLoc, targetdir);
            } else {
                target = ruinLoc;
            }
        }

        if (ruinLoc != null && rc.getLocation().isWithinDistanceSquared(ruinLoc, 2)
                && !isReturnHome) {
            // Mark the pattern we need to draw to build a tower here if we haven't already.
            MapLocation shouldBeMarked = ruinLoc.subtract(targetdir);
            if (rc.senseMapInfo(shouldBeMarked).getMark() == PaintType.EMPTY && rc.canMarkTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, ruinLoc)){
                rc.markTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, ruinLoc);
            }
            // Fill in any spots in the pattern with the appropriate paint.
            for (MapInfo patternTile : rc.senseNearbyMapInfos(ruinLoc, 8)){
                if (patternTile.getMark() != patternTile.getPaint() && patternTile.getMark() != PaintType.EMPTY && !patternTile.getPaint().isEnemy()){
                    boolean useSecondaryColor = patternTile.getMark() == PaintType.ALLY_SECONDARY;
                    if (rc.canAttack(patternTile.getMapLocation()))
                        rc.attack(patternTile.getMapLocation(), useSecondaryColor);
                }
            }
            // Complete the ruin if we can.
            if (rc.canCompleteTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, ruinLoc)){
                rc.completeTowerPattern(UnitType.LEVEL_ONE_PAINT_TOWER, ruinLoc);
                homeLoc = ruinLoc;
                targetdir = Constants.MOVEABLE_DIRECTIONS[(2 * FastMath.rand256()) % 8];
                isReturnHome = true;
                target = homeLoc;
                ruinLoc = null;
            }
        }

        Debug.setIndicatorLine(rc.getLocation(), target, rc.getID() % 255, (rc.getID() + 80) % 255, (rc.getID() + 160) % 255);
        PathFinder.move(target);
        MapInfo myTile = rc.senseMapInfo(rc.getLocation());
        if (myTile.getPaint() == PaintType.EMPTY && rc.canAttack(myTile.getMapLocation())) {
            boolean useSecondaryColor = myTile.getMark() == PaintType.ALLY_SECONDARY;
            rc.attack(myTile.getMapLocation(),useSecondaryColor);
        }
    }

    public void endTurn() throws GameActionException {
        MapRecorder.recordSym(1000);
    }
}
