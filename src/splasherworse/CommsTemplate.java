package splasherworse;

import battlecode.common.*;
import splasherworse.units.Attacker;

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

    public static void onTowerHeartbeat(int senderID, int sym, int loc, int isRespawn, int isPaintTower) throws GameActionException {
        MapRecorder.eliminateSym(sym, null);
        MapLocation location = Util.int2loc(loc);
        if (myType.isTowerType()) {

        } else {
            if (isRespawn != 0) {
                Attacker.rebuildLocation = location;
            }
            if (isPaintTower != 0) {
                Attacker.addPaintTower(location);
            } else {
                Attacker.removePaintTower(location);
            }
        }
    }

    public static void onRobotHeartbeat(int senderID, int sym) throws GameActionException {
        MapRecorder.eliminateSym(sym, null);
    }

    public static void _parse_message(Message message) throws GameActionException {
        int message_bytes = message.getBytes();
        // MAIN READ METHODS
    }

    // BUFFER POOL READ AND WRITE METHODS
}