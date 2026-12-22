package com.liftlogic.app.ui;

import android.view.View;
import android.widget.Toast;

import com.liftlogic.app.R;

public class DesignOnlyListener implements View.OnClickListener {

    @Override
    public void onClick(View view) {
        Toast.makeText(view.getContext(), R.string.design_only, Toast.LENGTH_SHORT).show();
    }
}
