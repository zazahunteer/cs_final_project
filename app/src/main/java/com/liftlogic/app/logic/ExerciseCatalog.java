package com.liftlogic.app.logic;

import com.liftlogic.app.model.BodyweightExercise;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.WeightExercise;

import java.util.ArrayList;

/**
 * The list of all exercises that the app knows.
 * For every muscle the most important exercises are first.
 *
 */
public class ExerciseCatalog {

    public static final String CHEST = "Chest";
    public static final String BACK = "Back";
    public static final String LEGS = "Legs";
    public static final String SHOULDERS = "Shoulders";
    public static final String ARMS = "Arms";
    public static final String CORE = "Core";

    private ArrayList<Exercise> exercises;

    public ExerciseCatalog() {
        exercises = new ArrayList<>();
        addUpperBody();
        addLegsAndCore();
    }

    private void addUpperBody() {
        exercises.add(new WeightExercise("bench_press", "Bench Press", CHEST));
        exercises.add(new WeightExercise("incline_db_press", "Incline Dumbbell Press", CHEST));
        exercises.add(new BodyweightExercise("push_up", "Push-up", CHEST));
        exercises.add(new WeightExercise("cable_fly", "Cable Fly", CHEST));

        exercises.add(new WeightExercise("barbell_row", "Barbell Row", BACK));
        exercises.add(new WeightExercise("lat_pulldown", "Lat Pulldown", BACK));
        exercises.add(new BodyweightExercise("pull_up", "Pull-up", BACK));
        exercises.add(new WeightExercise("seated_cable_row", "Seated Cable Row", BACK));

        exercises.add(new WeightExercise("overhead_press", "Overhead Press", SHOULDERS));
        exercises.add(new WeightExercise("lateral_raise", "Lateral Raise", SHOULDERS));
        exercises.add(new WeightExercise("face_pull", "Face Pull", SHOULDERS));
        exercises.add(new WeightExercise("db_shoulder_press", "Dumbbell Shoulder Press", SHOULDERS));

        exercises.add(new WeightExercise("barbell_curl", "Barbell Curl", ARMS));
        exercises.add(new WeightExercise("triceps_pushdown", "Triceps Pushdown", ARMS));
        exercises.add(new WeightExercise("hammer_curl", "Hammer Curl", ARMS));
        exercises.add(new WeightExercise("overhead_db_extension", "Overhead Triceps Extension", ARMS));
    }

    private void addLegsAndCore() {
        exercises.add(new WeightExercise("squat", "Squat", LEGS));
        exercises.add(new WeightExercise("romanian_deadlift", "Romanian Deadlift", LEGS));
        exercises.add(new WeightExercise("leg_press", "Leg Press", LEGS));
        exercises.add(new WeightExercise("leg_curl", "Leg Curl", LEGS));
        exercises.add(new WeightExercise("calf_raise", "Machine Calf Raise", LEGS));

        exercises.add(new WeightExercise("cable_crunch", "Cable Crunch", CORE));
        exercises.add(new BodyweightExercise("leg_raise", "Hanging Leg Raise", CORE));
        exercises.add(new BodyweightExercise("crunch", "Crunch", CORE));
    }

    public ArrayList<Exercise> getAll() {
        return exercises;
    }

    /** Returns the exercise with this id, or null if there is no such exercise. */
    public Exercise findById(String id) {
        for (Exercise exercise : exercises) {
            if (exercise.getId().equals(id)) {
                return exercise;
            }
        }
        return null;
    }

    public ArrayList<Exercise> findByMuscle(String muscle) {
        ArrayList<Exercise> result = new ArrayList<>();
        for (Exercise exercise : exercises) {
            if (exercise.getMuscle().equals(muscle)) {
                result.add(exercise);
            }
        }
        return result;
    }
}
