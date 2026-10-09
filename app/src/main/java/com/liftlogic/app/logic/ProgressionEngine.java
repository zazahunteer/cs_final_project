package com.liftlogic.app.logic;

import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

public class ProgressionEngine {

    public static final double WEIGHT_STEP = 2.5;

    public SetEntry suggest(Exercise exercise, PlannedExercise planned, ArrayList<Workout> history) {
        String id = exercise.getId();
        Workout last = findLastWorkout(id, history);
        if (last == null) {
            return new SetEntry(id, 0, planned.getMinReps());
        }

        double weight = last.findBestWeight(id);
        int worstReps = findWorstReps(last.findSets(id), weight);

        if (exercise.isWeighted() && worstReps >= planned.getMaxReps()) {
            double heavier = Math.min(weight + WEIGHT_STEP, SetEntry.MAX_WEIGHT);
            return new SetEntry(id, heavier, planned.getMinReps());
        }
        if (exercise.isWeighted() && worstReps < planned.getMinReps() - 1) {
            return new SetEntry(id, findLighterWeight(weight), planned.getMinReps());
        }
        int nextReps = Math.min(worstReps + 1, planned.getMaxReps());
        return new SetEntry(id, weight, nextReps);
    }

    private Workout findLastWorkout(String exerciseId, ArrayList<Workout> history) {
        Workout last = null;
        for (Workout workout : history) {
            boolean hasExercise = !workout.findSets(exerciseId).isEmpty();
            if (hasExercise && (last == null || workout.getDate() > last.getDate())) {
                last = workout;
            }
        }
        return last;
    }

    private int findWorstReps(ArrayList<SetEntry> sets, double workingWeight) {
        int worst = SetEntry.MAX_REPS;
        for (SetEntry set : sets) {
            if (set.getWeight() == workingWeight && set.getReps() < worst) {
                worst = set.getReps();
            }
        }
        return worst;
    }

    private double findLighterWeight(double weight) {
        if (weight <= WEIGHT_STEP) {
            return weight;
        }
        double lighter = weight * 9 / 10;
        double steps = Math.floor(lighter / WEIGHT_STEP);
        return Math.max(steps * WEIGHT_STEP, WEIGHT_STEP);
    }
}
