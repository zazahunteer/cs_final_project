package com.liftlogic.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.liftlogic.app.R;
import com.liftlogic.app.databinding.SheetSetBinding;
import com.liftlogic.app.logic.ProgressionEngine;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.SetEntry;

/**
 * The sheet at the bottom of the screen where the user types the weight and the reps
 * of one set. WorkoutActivity opens it for a new set, WorkoutDetailsActivity for an old one.
 *
 */
public class SetSheet implements View.OnClickListener {

    private Exercise exercise;
    private SheetSetBinding binding;
    private BottomSheetDialog dialog;

    /** The fields start with the numbers of the set "start". The listener works for the Save button. */
    public SetSheet(Context context, Exercise exercise, SetEntry start, View.OnClickListener saveListener) {
        this.exercise = exercise;
        binding = SheetSetBinding.inflate(LayoutInflater.from(context));
        dialog = new BottomSheetDialog(context);
        dialog.setContentView(binding.getRoot());

        binding.tvTitle.setText(exercise.getName());
        binding.etWeight.setText(String.valueOf(start.getWeight()));
        binding.etReps.setText(String.valueOf(start.getReps()));
        if (!exercise.isWeighted()) {
            // The weight stays 0 in the hidden field.
            binding.weightRow.setVisibility(View.GONE);
        } else if (start.getWeight() == 0) {
            binding.etWeight.setText("");
        }

        binding.btnSave.setOnClickListener(saveListener);
        binding.btnWeightMinus.setOnClickListener(this);
        binding.btnWeightPlus.setOnClickListener(this);
        binding.btnRepsMinus.setOnClickListener(this);
        binding.btnRepsPlus.setOnClickListener(this);
    }

    public void show(String subtitle) {
        binding.tvSubtitle.setText(subtitle);
        dialog.show();
    }

    public void close() {
        dialog.dismiss();
    }

    /** Returns the set from the fields. If a number is wrong, shows an error and returns null. */
    public SetEntry readSet() {
        String weightText = binding.etWeight.getText().toString().trim();
        String repsText = binding.etReps.getText().toString().trim();
        SetEntry set = exercise.makeSet(weightText, repsText);
        if (set == null) {
            binding.tvError.setVisibility(View.VISIBLE);
        }
        return set;
    }

    /** One listener for the four buttons with minus and plus. */
    @Override
    public void onClick(View button) {
        int id = button.getId();
        if (id == R.id.btnWeightMinus) {
            changeWeight(-ProgressionEngine.WEIGHT_STEP);
        } else if (id == R.id.btnWeightPlus) {
            changeWeight(ProgressionEngine.WEIGHT_STEP);
        } else if (id == R.id.btnRepsMinus) {
            changeReps(-1);
        } else if (id == R.id.btnRepsPlus) {
            changeReps(1);
        }
    }

    /** The weight stays between 0 and the biggest allowed weight. */
    private void changeWeight(double step) {
        double weight = readNumber(binding.etWeight) + step;
        weight = Math.max(0, Math.min(weight, SetEntry.MAX_WEIGHT));
        binding.etWeight.setText(String.valueOf(weight));
    }

    private void changeReps(int step) {
        int reps = (int) readNumber(binding.etReps) + step;
        reps = Math.max(1, Math.min(reps, SetEntry.MAX_REPS));
        binding.etReps.setText(String.valueOf(reps));
    }

    private double readNumber(EditText field) {
        try {
            return Double.parseDouble(field.getText().toString());
        } catch (NumberFormatException error) {
            // The field is empty or has only a dot.
            return 0;
        }
    }
}
