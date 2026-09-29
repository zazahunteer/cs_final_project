package com.liftlogic.app.model;

public class BodyweightExercise extends Exercise {

    public BodyweightExercise(String id, String name, String muscle) {
        super(id, name, muscle);
    }

    @Override
    public boolean isWeighted() {
        return false;
    }

    @Override
    public boolean isValidWeight(double weight) {
        return weight == 0;
    }
}
