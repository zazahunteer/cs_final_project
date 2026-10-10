package com.liftlogic.app.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.liftlogic.app.model.BodyweightExercise;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.WeightExercise;
import com.liftlogic.app.model.Workout;

import org.junit.Test;

import java.util.ArrayList;

/** Checks every rule of ProgressionEngine. */
public class ProgressionEngineTest {

    private ProgressionEngine engine = new ProgressionEngine();
    private Exercise squat = new WeightExercise("squat", "Squat", "Legs");
    private Exercise pushUp = new BodyweightExercise("push_up", "Push-up", "Chest");
    private PlannedExercise squatPlan = new PlannedExercise("squat", 3, 8, 12);
    private PlannedExercise pushUpPlan = new PlannedExercise("push_up", 3, 8, 12);
    private ArrayList<Workout> history = new ArrayList<>();

    private void addWorkout(long date, String exerciseId, double weight, int... reps) {
        ArrayList<SetEntry> sets = new ArrayList<>();
        for (int oneSet : reps) {
            sets.add(new SetEntry(exerciseId, weight, oneSet));
        }
        history.add(new Workout("key" + date, "Test", date, sets));
    }

    private void checkSquat(double weight, int reps) {
        SetEntry target = engine.suggest(squat, squatPlan, history);
        assertEquals(weight, target.getWeight(), 0.001);
        assertEquals(reps, target.getReps());
    }

    @Test
    public void noHistoryGivesMinimumReps() {
        checkSquat(0, 8);
    }

    @Test
    public void allSetsAtMaximumRaiseTheWeight() {
        addWorkout(1, "squat", 60, 12, 12, 12);
        checkSquat(62.5, 8);
    }

    @Test
    public void oneWeakSetKeepsTheWeight() {
        addWorkout(1, "squat", 60, 12, 12, 10);
        checkSquat(60, 11);
    }

    @Test
    public void oneRepBelowMinimumKeepsTheWeight() {
        addWorkout(1, "squat", 60, 9, 8, 7);
        checkSquat(60, 8);
    }

    @Test
    public void farBelowMinimumLowersTheWeight() {
        addWorkout(1, "squat", 60, 8, 7, 6);
        checkSquat(52.5, 8);
    }

    @Test
    public void exactTenPercentIsNotRoundedDownTwice() {
        addWorkout(1, "squat", 100, 5);
        checkSquat(90, 8);
    }

    @Test
    public void weightNeverGoesBelowOneStep() {
        addWorkout(1, "squat", 2.5, 3);
        checkSquat(2.5, 8);
    }

    @Test
    public void weightNeverGoesAboveTheMaximum() {
        addWorkout(1, "squat", 500, 12, 12, 12);
        checkSquat(500, 8);
    }

    @Test
    public void lighterSetsAreIgnored() {
        addWorkout(1, "squat", 60, 12, 12);
        history.get(0).getSets().add(new SetEntry("squat", 30, 5));
        checkSquat(62.5, 8);
    }

    @Test
    public void newestWorkoutIsUsedInAnyOrder() {
        addWorkout(5, "squat", 80, 9);
        addWorkout(2, "squat", 60, 12);
        addWorkout(9, "bench_press", 40, 12);
        checkSquat(80, 10);
    }

    @Test
    public void bodyweightGrowsOnlyInReps() {
        addWorkout(1, "push_up", 0, 10, 9);
        SetEntry target = engine.suggest(pushUp, pushUpPlan, history);
        assertEquals(0, target.getWeight(), 0.001);
        assertEquals(10, target.getReps());
    }

    @Test
    public void bodyweightStopsAtMaximumReps() {
        addWorkout(1, "push_up", 0, 12, 12);
        SetEntry target = engine.suggest(pushUp, pushUpPlan, history);
        assertEquals(0, target.getWeight(), 0.001);
        assertEquals(12, target.getReps());
    }

    @Test
    public void weightGrowsAfter24WorkoutsByTheTarget() {
        double startWeight = 60;
        addWorkout(1, "squat", startWeight, 8, 8, 8);
        for (int day = 2; day <= 24; day++) {
            SetEntry target = engine.suggest(squat, squatPlan, history);
            int reps = target.getReps();
            addWorkout(day, "squat", target.getWeight(), reps, reps, reps);
        }
        assertEquals(24, history.size());
        double lastWeight = history.get(23).findBestWeight("squat");
        assertTrue(lastWeight > startWeight);
        assertEquals(70, lastWeight, 0.001);
    }
}
