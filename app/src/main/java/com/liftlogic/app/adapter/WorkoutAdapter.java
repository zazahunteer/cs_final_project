package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.databinding.ItemWorkoutBinding;
import com.liftlogic.app.model.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Shows the finished workouts in a ListView.
 *
 */
public class WorkoutAdapter extends ArrayAdapter<Workout> {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.US);

    public WorkoutAdapter(Context context, ArrayList<Workout> workouts) {
        super(context, 0, workouts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemWorkoutBinding binding = ItemWorkoutBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        Workout workout = getItem(position);
        binding.tvTitle.setText(workout.toString());
        binding.tvDate.setText(dateFormat.format(new Date(workout.getDate())));
        return binding.getRoot();
    }
}
