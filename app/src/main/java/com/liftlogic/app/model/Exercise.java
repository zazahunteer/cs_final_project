package com.liftlogic.app.model;

public abstract class Exercise {

    private String id;
    private String name;
    private String muscle;

    public Exercise(String id, String name, String muscle) {
        setId(id);
        setName(name);
        setMuscle(muscle);
    }

    public abstract boolean isWeighted();

    public abstract boolean isValidWeight(double weight);

    public SetEntry makeSet(String weightText, String repsText) {
        if (weightText.isEmpty() || repsText.isEmpty()) {
            return null;
        }
        try {
            double weight = Double.parseDouble(weightText);
            int reps = Integer.parseInt(repsText);
            if (isValidWeight(weight) && SetEntry.isValidReps(reps)) {
                return new SetEntry(id, weight, reps);
            }
            return null;
        } catch (NumberFormatException error) {
            return null;
        }
    }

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
