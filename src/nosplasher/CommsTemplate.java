package nosplasher;

import battlecode.common.*;
import nosplasher.units.Attacker;
import nosplasher.units.Soldier;
import nosplasher.units.Tower;
import nosplasher.units.Unit;

public class CommsTemplate extends RobotPlayer {
    public static int lastMessageCnt = 0;

    public static void parse_messages() throws GameActionException {
        Message[] messages = rc.readMessages(rc.getRoundNum() - 1);
        for (int i = lastMessageCnt; i < messages.length; i++) {
            _parse_message(messages[i]);
        }
        messages = rc.readMessages(rc.getRoundNum());
        for (int i = 0; i < messages.length; i++) {
            _parse_message(messages[i]);
        }
        lastMessageCnt = messages.length;
    }

    public static void onTowerHeartbeat(int senderID, int sym, int loc, int isRespawn, int isPaintTower, int target) throws GameActionException {
        Debug.addIndicatorString("tmsg"+target);
        MapRecorder.eliminateSym(sym, null);
        MapLocation location = Util.int2loc(loc);
        if (myType.isTowerType()) {
            // relay and record the target if in range
            MapLocation targetLoc = Util.int2loc(target);
            if (targetLoc != null && !targetLoc.equals(rc.getLocation()) && rc.getLocation().isWithinDistanceSquared(targetLoc, GameConstants.BROADCAST_RADIUS_SQUARED)) {
                Unit.knownRuins.add(targetLoc);
            }
            MapLocation towerLoc = Util.int2loc(loc);
            if (towerLoc != null && rc.getLocation().isWithinDistanceSquared(towerLoc, GameConstants.BROADCAST_RADIUS_SQUARED)) {
                Tower.ruin2round.set(towerLoc, rc.getRoundNum());
                Unit.knownRuins.add(towerLoc);
            }
        } else {
            if (isRespawn != 0) {
                Attacker.rebuildLocation = location;
            }
            if (isPaintTower != 0) {
                Attacker.addPaintTower(location);
            } else {
                Attacker.removePaintTower(location);
            }
            MapLocation targetLoc = Util.int2loc(target);
            if (targetLoc != null) {
                Attacker.contestRuinTarget = targetLoc;
                Attacker.contestedRuins.add(targetLoc);
                if (myType == UnitType.SOLDIER) {
                    Soldier.ruinToProcessedRoundDivTen.remove(targetLoc);
                }
            }
        }
    }

    public static void onRobotHeartbeat(int senderID, int sym, int target) throws GameActionException {
        // receiver must be a tower
        MapRecorder.eliminateSym(sym, null);
        MapLocation targetLoc = Util.int2loc(target);
        if (targetLoc != null && rc.getLocation().isWithinDistanceSquared(targetLoc, GameConstants.BROADCAST_RADIUS_SQUARED)) {
            Unit.knownRuins.add(targetLoc);
        }
    }

    public static void _parse_message(Message message) throws GameActionException {
        int message_bytes = message.getBytes();
        // MAIN READ METHODS
    }

    // BUFFER POOL READ AND WRITE METHODS
}