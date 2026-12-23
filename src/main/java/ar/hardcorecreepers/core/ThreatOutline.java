package ar.hardcorecreepers.core;

/** Synced outline state. Positive IDs track a player, zero means idle, -1 means unmarked. */
public interface ThreatOutline {
    int GHOST = -2;
    int hc5$outlineTarget();

    static boolean behindCover(int target, int viewer, double distanceSquared, double height) {
        return target > 0 && target == viewer && distanceSquared <= 36 && Math.abs(height) <= 3;
    }
}
