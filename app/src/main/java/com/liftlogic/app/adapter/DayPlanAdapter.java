package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ItemDayPlanBinding;
import com.liftlogic.app.databinding.ItemPlanExerciseBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.PlannedExercise;

import java.util.ArrayList;
public class DayPlanAdapter extends ArrayAdapter<DayPlan> {

    private static final int NOTHING = -1;

    private ExerciseCatalog catalog = new ExerciseCatalog();
    private View.OnClickListener startListener;
    private int openPosition = NOTHING;

    public DayPlanAdapter(Context context, ArrayList<DayPlan> days, View.OnClickListener startListener) {
        super(context, 0, days);
        this.startListener = startListener;
    }

    public void toggle(int position) {
        if (openPosition == position) {
            openPosition = NOTHING;
        } else {
            openPosition = position;
        }
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemDayPlanBinding binding = ItemDayPlanBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        DayPlan day = getItem(position);
        binding.tvTitle.setText(day.getTitle());
        binding.tvInfo.setText(makeInfo(getContext(), day));
        binding.getRoot().setBackgroundResource(findBackground(position, getCount()));
        if (position > 0) {
            binding.divider.setVisibility(View.VISIBLE);
        }
        if (position == openPosition) {
            binding.ivArrow.setRotation(180);
            binding.btnStartDay.setTag(position);
            binding.btnStartDay.setOnClickListener(startListener);
            showExercises(binding, day);
        }
        return binding.getRoot();
    }

    private void showExercises(ItemDayPlanBinding binding, DayPlan day) {
        binding.exercises.setVisibility(View.VISIBLE);
        for (int i = 0; i < day.getExercises().size(); i++) {
            PlannedExercise planned = day.getExercises().get(i);
            ItemPlanExerciseBinding row = ItemPlanExerciseBinding.inflate(
                    LayoutInflater.from(getContext()), binding.exercises, false);
            row.tvName.setText(catalog.findName(planned.getExerciseId()));
            row.tvSets.setText(planned.toString());
            binding.exercises.addView(row.getRoot(), i);
        }
    }

    public static String makeInfo(Context context, DayPlan day) {
        int sets = 0;
        for (PlannedExercise planned : day.getExercises()) {
            sets = sets + planned.getSets();
        }
        return context.getString(R.string.day_info, day.getExercises().size(), sets);
    }

    public static int findBackground(int position, int count) {
        if (count == 1) {
            return R.drawable.bg_row_single;
        }
        if (position == 0) {
            return R.drawable.bg_row_top;
        }
        if (position == count - 1) {
            return R.drawable.bg_row_bottom;
        }
        return R.drawable.bg_row_middle;
    }
}
