package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.databinding.ItemDayPlanBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.PlannedExercise;

import java.util.ArrayList;

/**
 * Shows the training days of the plan in a ListView.
 *
 */
public class DayPlanAdapter extends ArrayAdapter<DayPlan> {

    private ExerciseCatalog catalog = new ExerciseCatalog();

    public DayPlanAdapter(Context context, ArrayList<DayPlan> days) {
        super(context, 0, days);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemDayPlanBinding binding = ItemDayPlanBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        DayPlan day = getItem(position);
        binding.tvTitle.setText(day.getTitle());
        binding.tvExercises.setText(makeExerciseList(day));
        return binding.getRoot();
    }

    /** For example: "Squat, Bench Press, Barbell Row". */
    private String makeExerciseList(DayPlan day) {
        String text = "";
        for (PlannedExercise planned : day.getExercises()) {
            if (!text.isEmpty()) {
                text = text + ", ";
            }
            text = text + catalog.findName(planned.getExerciseId());
        }
        return text;
    }
}
