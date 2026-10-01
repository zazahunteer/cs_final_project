package com.liftlogic.app.model;

public class PlannedExercise {

    public static final int MAX_SETS = 10;

    private String exerciseId;
    private int sets;
    private int minReps;
    private int maxReps;

    public PlannedExercise() {
    }

    public PlannedExercise(String exerciseId, int sets, int minReps, int maxReps) {
        setExerciseId(exerciseId);
        setSets(sets);
        setMinReps(minReps);
        setMaxReps(maxReps);
    }

    public String getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(String exerciseId) {
        if (exerciseId == null) {
            exerciseId = "";
        }
        this.exerciseId = exerciseId;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        if (sets >= 1 && sets <= MAX_SETS) {
            this.sets = sets;
        } else {
            this.sets = 1;
        }
    }

    public int getMinReps() {
        return minReps;
    }

    public void setMinReps(int minReps) {
        if (!SetEntry.isValidReps(minReps)) {
            minReps = 1;
        }
        if (maxReps > 0 && minReps > maxReps) {
            minReps = maxReps;
        }
        this.minReps = minReps;
    }

    public int getMaxReps() {
        return maxReps;
    }

    public void setMaxReps(int maxReps) {
        if (!SetEntry.isValidReps(maxReps)) {
            maxReps = SetEntry.MAX_REPS;
        }
        if (maxReps < minReps) {
            maxReps = minReps;
        }
        this.maxReps = maxReps;
    }

    @Override
    public String toString() {
        return sets + " x " + minReps + "-" + maxReps;
    }
}
