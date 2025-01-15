package bot1.units;

import battlecode.common.GameActionException;

public class Splasher extends Attacker {
    public static void init() throws GameActionException {
        Attacker.init();
    }

    public static void initTurn() throws GameActionException {
        Attacker.initTurn();
    }

    public static void play() throws GameActionException {
        Attacker.play();
    }

    public static void endTurn() throws GameActionException {
        Attacker.endTurn();
    }
}
