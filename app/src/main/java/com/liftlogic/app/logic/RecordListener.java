package com.liftlogic.app.logic;

/**
 * Our own event: "the user made a new record".
 * RecordTracker calls it, and the screen decides what to show.
 *
 */
public interface RecordListener {

    /** The result is kilograms, or reps in a bodyweight exercise. */
    void onNewRecord(String exerciseId, double result);
}
