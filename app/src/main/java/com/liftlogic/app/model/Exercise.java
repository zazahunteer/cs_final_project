package com.liftlogic.app.model;

/**
 * One exercise from the catalog. It is abstract: every real exercise is
 * a WeightExercise or a BodyweightExercise.
 * Exercises are not saved in Firebase, only their id is saved.
 *
 */
public abstract class Exercise {

    private String id;
    private String name;
    private String muscle;

    public Exercise(String id, String name, String muscle) {
        setId(id);
        setName(name);
        setMuscle(muscle);
    }

    /** True when the exercise is done with a barbell, dumbbells or a machine. */
    public abstract boolean isWeighted();

    /** Checks if this weight can be saved for this exercise. */
    public abstract boolean isValidWeight(double weight);

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null) {
            id = "";
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            name = "Exercise";
        }
        this.name = name;
    }

    public String getMuscle() {
        return muscle;
    }

    public void setMuscle(String muscle) {
        if (muscle == null) {
            muscle = "";
        }
        this.muscle = muscle;
    }

    @Override
    public String toString() {
        return name;
    }
}
