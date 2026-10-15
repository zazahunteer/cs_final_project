package com.liftlogic.app.logic;

import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

/**
 * Remembers all the sets and checks if a new set is a record.
 * When it is a record, it calls the RecordListener.
 *
 */
public class RecordTracker {

    private ArrayList<SetEntry> knownSets;
    private RecordListener listener;

    public RecordTracker(ArrayList<Workout> history, RecordListener listener) {
        this.listener = listener;
        knownSets = new ArrayList<>();
        for (Workout workout : history) {
            knownSets.addAll(workout.getSets());
        }
    }

    /** Call this after every new set. */
    public void addSet(SetEntry set) {
        double best = findBestResult(set.getExerciseId());
        double result = getResult(set);
        knownSets.add(set);
        // The first set of an exercise has nothing to beat, so it is not a record.
        if (best > 0 && result > best) {
            listener.onNewRecord(set.getExerciseId(), result);
        }
    }

    private double findBestResult(String exerciseId) {
        double best = 0;
        for (SetEntry set : knownSets) {
            if (set.getExerciseId().equals(exerciseId) && getResult(set) > best) {
                best = getResult(set);
            }
        }
        return best;
    }

    /** With a weight we compare kilograms, without a weight we compare reps. */
    private double getResult(SetEntry set) {
        if (set.getWeight() > 0) {
            return set.getWeight();
        }
        return set.getReps();
    }
}
