package com.liftlogic.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.liftlogic.app.databinding.ItemSetBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.SetEntry;

import java.util.ArrayList;

public class SetAdapter extends ArrayAdapter<SetEntry> {

    private ExerciseCatalog catalog = new ExerciseCatalog();

    public SetAdapter(Context context, ArrayList<SetEntry> sets) {
        super(context, 0, sets);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemSetBinding binding = ItemSetBinding.inflate(
                LayoutInflater.from(getContext()), parent, false);
        SetEntry set = getItem(position);
        binding.tvNumber.setText(String.valueOf(position + 1));
        binding.tvName.setText(catalog.findName(set.getExerciseId()));
        binding.tvResult.setText(set.toString());
        binding.tvName.setVisibility(View.VISIBLE);
        binding.ivEdit.setVisibility(View.VISIBLE);
        return binding.getRoot();
    }
}
