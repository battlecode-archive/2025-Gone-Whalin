package nodefense.units;

import battlecode.common.*;
import nodefense.*;

public class Splasher extends Attacker {
    public static boolean play() throws GameActionException {
        if (Attacker.play())
            return true;
        if (returnHome())
            return true;
        if (rc.isActionReady() && rc.getPaint() > 50)
            tryPaint();
        explore();
        if (rc.isActionReady() && rc.getPaint() > 50)
            tryPaint();
        return false;
    }

    private static void tryPaint() throws GameActionException {
        final int MY_PAINT_SCORE = -5;
        final int NEUTRAL_PAINT_SCORE = 5;
        final int ENEMY_PAINT_SCORE = 12;
        final int TOWER_DAMAGE_SCORE = 25;
        final int SCORE_CUFOFF = 65;
        MapLocation loc;
        PaintType paint;
        int score_0 = 0;
        MapLocation loc_0 = rc.getLocation().translate(2, 0);
        int score_1 = 0;
        MapLocation loc_1 = rc.getLocation().translate(0, 2);
        int score_2 = 0;
        MapLocation loc_2 = rc.getLocation().translate(-2, 0);
        int score_3 = 0;
        MapLocation loc_3 = rc.getLocation().translate(0, -2);
        int score_4 = 0;
        MapLocation loc_4 = rc.getLocation().translate(1, 1);
        int score_5 = 0;
        MapLocation loc_5 = rc.getLocation().translate(1, -1);
        int score_6 = 0;
        MapLocation loc_6 = rc.getLocation().translate(-1, 1);
        int score_7 = 0;
        MapLocation loc_7 = rc.getLocation().translate(-1, -1);
        loc = rc.getLocation().translate(-4, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-3, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-3, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-3, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-2, -2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_3 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-2, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-2, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-2, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-2, 2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_2 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, -3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, -2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    score_3 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_2 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_2 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    score_2 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_2 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, 2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(-1, 3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, -4);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, -3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, -2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_4 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    score_7 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_2 += NEUTRAL_PAINT_SCORE;
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_1 += MY_PAINT_SCORE;
                    score_2 += MY_PAINT_SCORE;
                    score_3 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, 2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    score_6 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, 3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(0, 4);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, -3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, -2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_3 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_3 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_7 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_3 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_7 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_1 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    score_6 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    score_6 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, 2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(1, 3);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_1 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(2, -2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_3 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_3 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(2, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(2, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    score_5 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(2, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    score_4 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(2, 2);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_4 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_1 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_1 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(3, -1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_5 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_5 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(3, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(3, 1);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case ENEMY_PRIMARY: case ENEMY_SECONDARY:
                    score_0 += ENEMY_PAINT_SCORE;
                    break;
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    score_4 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    score_4 += MY_PAINT_SCORE;
                    break;
            }
        }
        loc = rc.getLocation().translate(4, 0);
        if (rc.canSenseLocation(loc)) {
            paint = rc.senseMapInfo(loc).getPaint();
            switch (paint) {
                case EMPTY:
                    score_0 += NEUTRAL_PAINT_SCORE;
                    break;
                case ALLY_SECONDARY:
                    score_0 += MY_PAINT_SCORE;
                    break;
            }
        }
        int bestScore = SCORE_CUFOFF;
        MapLocation bestLoc = null;
        if (score_0 > bestScore) { bestScore = score_0; bestLoc = loc_0; }
        if (score_1 > bestScore) { bestScore = score_1; bestLoc = loc_1; }
        if (score_2 > bestScore) { bestScore = score_2; bestLoc = loc_2; }
        if (score_3 > bestScore) { bestScore = score_3; bestLoc = loc_3; }
        if (score_4 > bestScore) { bestScore = score_4; bestLoc = loc_4; }
        if (score_5 > bestScore) { bestScore = score_5; bestLoc = loc_5; }
        if (score_6 > bestScore) { bestScore = score_6; bestLoc = loc_6; }
        if (score_7 > bestScore) { bestScore = score_7; bestLoc = loc_7; }

        for (MapLocation ruinLoc : Cache.nearbyRuins) {
            if (rc.canSenseRobotAtLocation(ruinLoc) && rc.senseRobotAtLocation(ruinLoc).team == oppTeam) {
                if (ruinLoc.isWithinDistanceSquared(loc_0, 8)) score_0 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_1, 8)) score_1 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_2, 8)) score_2 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_3, 8)) score_3 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_4, 8)) score_4 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_5, 8)) score_5 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_6, 8)) score_6 += TOWER_DAMAGE_SCORE;
                if (ruinLoc.isWithinDistanceSquared(loc_7, 8)) score_7 += TOWER_DAMAGE_SCORE;

            }
        }
        Debug.addIndicatorString("0:"+score_0);
        Debug.addIndicatorString("1:"+score_1);
        Debug.addIndicatorString("2:"+score_2);
        Debug.addIndicatorString("3:"+score_3);
        Debug.addIndicatorString("4:"+score_4);
        Debug.addIndicatorString("5:"+score_5);
        Debug.addIndicatorString("6:"+score_6);
        Debug.addIndicatorString("7:"+score_7);
        if (bestScore > SCORE_CUFOFF && rc.canAttack(bestLoc)) rc.attack(bestLoc);
    }
}