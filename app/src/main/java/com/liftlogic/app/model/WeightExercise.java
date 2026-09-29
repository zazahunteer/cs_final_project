package com.liftlogic.app.model;

public class WeightExercise extends Exercise {

    public WeightExercise(String id, String name, String muscle) {
        super(id, name, muscle);
    }

    @Override
    public boolean isWeighted() {
        return true;
    }

    @Override
    public boolean isValidWeight(double weight) {
        return weight > 0 && weight <= SetEntry.MAX_WEIGHT;
    }
}
