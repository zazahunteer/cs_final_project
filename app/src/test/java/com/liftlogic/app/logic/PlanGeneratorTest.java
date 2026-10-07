package com.liftlogic.app.logic;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.UserProfile;

import org.junit.Test;

import java.util.ArrayList;

/** Checks that the plan fits the goal and the number of training days. */
public class PlanGeneratorTest {

    private PlanGenerator generator = new PlanGenerator();
    private ExerciseCatalog catalog = new ExerciseCatalog();

    private ArrayList<DayPlan> makePlan(String goal, int days) {
        ArrayList<Integer> trainingDays = new ArrayList<>();
        for (int day = 1; day <= days; day++) {
            trainingDays.add(day);
        }
        return generator.generate(new UserProfile("Test", goal, trainingDays));
    }

    private void checkGoal(String goal, int sets, int minReps, int maxReps) {
        for (DayPlan day : makePlan(goal, 3)) {
            for (PlannedExercise planned : day.getExercises()) {
                assertEquals(sets, planned.getSets());
                assertEquals(minReps, planned.getMinReps());
                assertEquals(maxReps, planned.getMaxReps());
            }
        }
    }

    @Test
    public void goalChangesSetsAndReps() {
        checkGoal(UserProfile.GOAL_STRENGTH, 4, 4, 6);
        checkGoal(UserProfile.GOAL_MUSCLE, 3, 8, 12);
        checkGoal(UserProfile.GOAL_FITNESS, 3, 10, 15);
    }

    @Test
    public void everyTrainingDayGetsItsOwnPlan() {
        for (int days = 1; days <= 7; days++) {
            assertEquals(days, makePlan(UserProfile.GOAL_MUSCLE, days).size());
        }
    }

    @Test
    public void noTrainingDaysGiveAnEmptyPlan() {
        assertTrue(makePlan(UserProfile.GOAL_MUSCLE, 0).isEmpty());
    }

    @Test
    public void oneDayHasRealExercisesWithoutRepeats() {
        for (int days = 1; days <= 7; days++) {
            for (DayPlan day : makePlan(UserProfile.GOAL_MUSCLE, days)) {
                ArrayList<String> ids = new ArrayList<>();
                assertEquals(6, day.getExercises().size());
                for (PlannedExercise planned : day.getExercises()) {
                    assertNotNull(catalog.findById(planned.getExerciseId()));
                    assertFalse(ids.contains(planned.getExerciseId()));
                    ids.add(planned.getExerciseId());
                }
            }
        }
    }

    @Test
    public void everyWeekTrainsAllMuscles() {
        for (int days = 1; days <= 7; days++) {
            ArrayList<String> muscles = new ArrayList<>();
            for (DayPlan day : makePlan(UserProfile.GOAL_MUSCLE, days)) {
                for (PlannedExercise planned : day.getExercises()) {
                    String muscle = catalog.findById(planned.getExerciseId()).getMuscle();
                    if (!muscles.contains(muscle)) {
                        muscles.add(muscle);
                    }
                }
            }
            assertEquals(6, muscles.size());
        }
    }
}
