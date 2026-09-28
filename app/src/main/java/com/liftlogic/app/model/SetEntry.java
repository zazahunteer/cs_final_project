package com.liftlogic.app.model;

public class SetEntry {

    public static final double MAX_WEIGHT = 500;
    public static final int MAX_REPS = 100;

    private String exerciseId;
    private double weight;
    private int reps;

    public SetEntry() {
    }

    public SetEntry(String exerciseId, double weight, int reps) {
        setExerciseId(exerciseId);
        setWeight(weight);
        setReps(reps);
    }

    public static boolean isValidReps(int reps) {
        return reps >= 1 && reps <= MAX_REPS;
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

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (weight >= 0 && weight <= MAX_WEIGHT) {
            this.weight = weight;
        } else {
            this.weight = 0;
        }
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        if (isValidReps(reps)) {
            this.reps = reps;
        } else {
            this.reps = 1;
        }
    }

    @Override
    public String toString() {
        if (weight == 0) {
            return reps + " reps";
        }
        return weight + " kg x " + reps;
    }
}
