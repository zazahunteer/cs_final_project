package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.liftlogic.app.R;

public class StartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView title = new TextView(this);
        title.setGravity(Gravity.CENTER);
        title.setText(R.string.app_name);
        setContentView(title);
    }
}
