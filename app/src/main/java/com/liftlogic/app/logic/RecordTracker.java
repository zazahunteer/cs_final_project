package com.liftlogic.app.logic;

import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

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

    public void addSet(SetEntry set) {
        double best = findBestResult(set.getExerciseId());
        double result = getResult(set);
        knownSets.add(set);
        if (best > 0 && result > best) {
            listener.onNewRecord(set);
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

    private double getResult(SetEntry set) {
        if (set.getWeight() > 0) {
            return set.getWeight();
        }
        return set.getReps();
    }
}
