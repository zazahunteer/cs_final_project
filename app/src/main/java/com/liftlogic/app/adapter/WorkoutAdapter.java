package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ItemWorkoutBinding;
import com.liftlogic.app.model.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class WorkoutAdapter extends ArrayAdapter<Workout> {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, d MMM yyyy, HH:mm", Locale.US);

    public WorkoutAdapter(Context context, ArrayList<Workout> workouts) {
        super(context, 0, workouts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemWorkoutBinding binding = ItemWorkoutBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        Workout workout = getItem(position);
        String date = dateFormat.format(new Date(workout.getDate()));
        binding.tvTitle.setText(workout.getTitle());
        binding.tvInfo.setText(getContext().getString(
                R.string.workout_info, date, workout.getSets().size()));
        binding.getRoot().setBackgroundResource(DayPlanAdapter.findBackground(position, getCount()));
        if (position > 0) {
            binding.divider.setVisibility(View.VISIBLE);
        }
        return binding.getRoot();
    }
}
