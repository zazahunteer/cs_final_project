package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;

import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ItemPlannedExerciseBinding;
import com.liftlogic.app.databinding.ItemSetBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.logic.ProgressionEngine;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;
import com.liftlogic.app.ui.DesignOnlyListener;

import java.util.ArrayList;

/**
 * Shows the exercises of a workout as cards in a ListView: the target,
 * the sets that are already done and the button for the next set.
 *
 */
public class PlannedExerciseAdapter extends ArrayAdapter<PlannedExercise> {

    private ExerciseCatalog catalog = new ExerciseCatalog();
    private ArrayList<SetEntry> sets;
    private ArrayList<Workout> history;
    private View.OnClickListener logListener;
    /** The place of the exercise that the user does now. */
    private int current = 0;

    /** The listener gets the button "Log set". Its tag is the place of the exercise in the list. */
    public PlannedExerciseAdapter(Context context, ArrayList<PlannedExercise> exercises,
                                  ArrayList<SetEntry> sets, ArrayList<Workout> history,
                                  View.OnClickListener logListener) {
        super(context, 0, exercises);
        this.sets = sets;
        this.history = history;
        this.logListener = logListener;
    }

    public void setCurrent(int position) {
        current = position;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemPlannedExerciseBinding binding = ItemPlannedExerciseBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        PlannedExercise planned = getItem(position);
        binding.tvPosition.setText(getContext().getString(
                R.string.exercise_position, position + 1, getCount()));
        binding.tvName.setText(catalog.findName(planned.getExerciseId()));
        binding.tvPlan.setText(planned.toString());
        binding.btnTechnique.setOnClickListener(new DesignOnlyListener());
        binding.btnReplace.setOnClickListener(new DesignOnlyListener());

        int done = showSets(binding, planned.getExerciseId());
        binding.tvDone.setText(getContext().getString(R.string.sets_done, done, planned.getSets()));

        Exercise exercise = catalog.findById(planned.getExerciseId());
        if (exercise != null) {
            SetEntry target = new ProgressionEngine().suggest(exercise, planned, history);
            binding.tvTarget.setText(makeTargetText(getContext(), exercise, target));
            showLogButton(binding, position, done + 1);
        }
        return binding.getRoot();
    }

    /** Adds a row for every set of this exercise. Returns how many there are. */
    private int showSets(ItemPlannedExerciseBinding binding, String exerciseId) {
        int number = 0;
        for (SetEntry set : sets) {
            if (set.getExerciseId().equals(exerciseId)) {
                number++;
                ItemSetBinding row = ItemSetBinding.inflate(
                        LayoutInflater.from(getContext()), binding.setRows, true);
                row.tvNumber.setText(String.valueOf(number));
                row.tvResult.setText(set.toString());
            }
        }
        return number;
    }

    /** The current exercise has a light border and a light button, the others have a dark button. */
    private void showLogButton(ItemPlannedExerciseBinding binding, int position, int setNumber) {
        Button button = binding.btnLogOther;
        if (position == current) {
            button = binding.btnLogCurrent;
            binding.getRoot().setStrokeColor(getContext().getColor(R.color.selected_border));
        }
        button.setVisibility(View.VISIBLE);
        button.setText(getContext().getString(R.string.log_set, setNumber));
        button.setTag(position);
        button.setOnClickListener(logListener);
    }

    /** Weight 0 means that there is no history yet, so the user picks the weight. */
    public static String makeTargetText(Context context, Exercise exercise, SetEntry target) {
        if (exercise.isWeighted() && target.getWeight() == 0) {
            return context.getString(R.string.target_first_time, target.getReps());
        }
        return context.getString(R.string.target, target.toString());
    }
}
