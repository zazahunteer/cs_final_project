package com.liftlogic.app.model;

import java.util.ArrayList;

/**
 * One training day of the plan: a title and a list of exercises.
 *
 */
public class DayPlan {

    private String title;
    private ArrayList<PlannedExercise> exercises = new ArrayList<>();

    /** Firebase needs an empty constructor. */
    public DayPlan() {
    }

    public DayPlan(String title, ArrayList<PlannedExercise> exercises) {
        setTitle(title);
        setExercises(exercises);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            title = "Workout";
        }
        this.title = title;
    }

    public ArrayList<PlannedExercise> getExercises() {
        return exercises;
    }

    public void setExercises(ArrayList<PlannedExercise> exercises) {
        if (exercises == null) {
            exercises = new ArrayList<>();
        }
        this.exercises = exercises;
    }

    @Override
    public String toString() {
        return title + " (" + exercises.size() + " exercises)";
    }
}
