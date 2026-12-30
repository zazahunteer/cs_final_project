package com.liftlogic.app.model;

import java.util.ArrayList;

public class UserProfile {

    public static final String GOAL_STRENGTH = "Strength";
    public static final String GOAL_MUSCLE = "Muscle";
    public static final String GOAL_FITNESS = "Fitness";

    private String name;
    private String goal;
    private ArrayList<Integer> trainingDays = new ArrayList<>();

    public UserProfile() {
    }

    public UserProfile(String name, String goal, ArrayList<Integer> trainingDays) {
        setName(name);
        setGoal(goal);
        setTrainingDays(trainingDays);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            name = "Athlete";
        }
        this.name = name.trim();
    }

    public String makeInitial() {
        return name.substring(0, 1).toUpperCase();
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        if (GOAL_STRENGTH.equals(goal) || GOAL_MUSCLE.equals(goal)) {
            this.goal = goal;
        } else {
            this.goal = GOAL_FITNESS;
        }
    }

    public ArrayList<Integer> getTrainingDays() {
        return trainingDays;
    }

    public void setTrainingDays(ArrayList<Integer> trainingDays) {
        this.trainingDays = new ArrayList<>();
        if (trainingDays == null) {
            return;
        }
        for (Integer day : trainingDays) {
            if (day != null && day >= 1 && day <= 7 && !this.trainingDays.contains(day)) {
                this.trainingDays.add(day);
            }
        }
    }

    @Override
    public String toString() {
        return name + ", goal: " + goal + ", days: " + trainingDays.size();
    }
}
