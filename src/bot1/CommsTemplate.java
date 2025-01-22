package bot1;

import battlecode.common.*;

public class CommsTemplate extends RobotPlayer {
    public static int lastMessageCnt = 0;

    public static void parse_message(int message_bytes) throws GameActionException {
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

    public static void _parse_message(Message message) {
        int message_bytes = message.getBytes();
        // MAIN READ METHODS
    }

    // BUFFER POOL READ AND WRITE METHODS
}