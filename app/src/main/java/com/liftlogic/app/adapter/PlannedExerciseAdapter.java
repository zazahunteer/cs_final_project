package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.databinding.ItemPlannedExerciseBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.PlannedExercise;

import java.util.ArrayList;

/**
 * Shows the exercises of one training day in a ListView.
 *
 */
public class PlannedExerciseAdapter extends ArrayAdapter<PlannedExercise> {

    private ExerciseCatalog catalog = new ExerciseCatalog();

    public PlannedExerciseAdapter(Context context, ArrayList<PlannedExercise> exercises) {
        super(context, 0, exercises);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemPlannedExerciseBinding binding = ItemPlannedExerciseBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        PlannedExercise exercise = getItem(position);
        binding.tvName.setText(catalog.findName(exercise.getExerciseId()));
        binding.tvPlan.setText(exercise.toString());
        return binding.getRoot();
    }
}
