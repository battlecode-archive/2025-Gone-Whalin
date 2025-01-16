package bot1;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;

public class Comms extends RobotPlayer {
    public static void parse_message(int[] messages) {
        // read the messages and parse, calling all the oncall functions below
    }

    // receiving functions below
    public static void on_tower_spawn(int sender_id, int loc) {

    }

    public static void on_enemy_spoted(int sender_id, int type, int loc) {
    }

    // sending below
    // define a buffer
    public static void send_message(MapLocation loc) throws GameActionException {
        rc.sendMessage(loc, 0);
        // send all the messages in the buffer
    }

    public static void buildmsg_tower_spawn(int loc) {

    }
    public static void buildmsg_enemy_spoted(int type, int loc) {

    }

}
