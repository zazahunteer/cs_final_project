package com.liftlogic.app.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.liftlogic.app.databinding.ActivityGroupBinding;

public class GroupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityGroupBinding binding = ActivityGroupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new TabBar(this, binding.tabBar, binding.tabBar.tabGroup);
        binding.btnCreate.setOnClickListener(new DesignOnlyListener());
        binding.btnJoin.setOnClickListener(new DesignOnlyListener());
    }
}
