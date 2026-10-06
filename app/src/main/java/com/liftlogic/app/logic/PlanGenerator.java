package com.liftlogic.app.logic;

import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

public class PlanGenerator {

    private static final int FULL_BODY_MAX_DAYS = 2;
    private static final int SPLIT_EXERCISES = 3;

    private static final String[] ALL_MUSCLES = {
            ExerciseCatalog.LEGS, ExerciseCatalog.CHEST, ExerciseCatalog.BACK,
            ExerciseCatalog.SHOULDERS, ExerciseCatalog.ARMS, ExerciseCatalog.CORE};

    private static final String[][] SPLIT = {
            {ExerciseCatalog.CHEST, ExerciseCatalog.SHOULDERS},
            {ExerciseCatalog.BACK, ExerciseCatalog.ARMS},
            {ExerciseCatalog.LEGS, ExerciseCatalog.CORE}};

    private ExerciseCatalog catalog = new ExerciseCatalog();

    public ArrayList<DayPlan> generate(UserProfile profile) {
        ArrayList<DayPlan> plan = new ArrayList<>();
        int days = profile.getTrainingDays().size();
        for (int day = 0; day < days; day++) {
            if (days <= FULL_BODY_MAX_DAYS) {
                String title = "Day " + (day + 1) + ": Full body";
                plan.add(buildDay(title, ALL_MUSCLES, day, 1, profile.getGoal()));
            } else {
                String[] muscles = SPLIT[day % SPLIT.length];
                String title = "Day " + (day + 1) + ": " + muscles[0] + ", " + muscles[1];
                int round = day / SPLIT.length;
                plan.add(buildDay(title, muscles, round, SPLIT_EXERCISES, profile.getGoal()));
            }
        }
        return plan;
    }

    private DayPlan buildDay(String title, String[] muscles, int round, int perMuscle, String goal) {
        ArrayList<PlannedExercise> exercises = new ArrayList<>();
        for (String muscle : muscles) {
            ArrayList<Exercise> options = catalog.findByMuscle(muscle);
            for (int i = 0; i < perMuscle; i++) {
                int index = (round * perMuscle + i) % options.size();
                exercises.add(planExercise(options.get(index), goal));
            }
        }
        return new DayPlan(title, exercises);
    }

    private PlannedExercise planExercise(Exercise exercise, String goal) {
        if (UserProfile.GOAL_STRENGTH.equals(goal)) {
            return new PlannedExercise(exercise.getId(), 4, 4, 6);
        }
        if (UserProfile.GOAL_MUSCLE.equals(goal)) {
            return new PlannedExercise(exercise.getId(), 3, 8, 12);
        }
        return new PlannedExercise(exercise.getId(), 3, 10, 15);
    }
}
