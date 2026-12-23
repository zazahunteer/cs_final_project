package com.liftlogic.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ViewTabBarBinding;

public class TabBar implements View.OnClickListener {

    private Activity activity;
    private View selectedTab;

    public TabBar(Activity activity, ViewTabBarBinding binding, View selectedTab) {
        this.activity = activity;
        this.selectedTab = selectedTab;
        selectedTab.setSelected(true);
        binding.tabToday.setOnClickListener(this);
        binding.tabPlan.setOnClickListener(this);
        binding.tabProgress.setOnClickListener(this);
        binding.tabGroup.setOnClickListener(this);
        binding.tabCoach.setOnClickListener(this);
    }

    @Override
    public void onClick(View tab) {
        if (tab == selectedTab) {
            return;
        }
        int id = tab.getId();
        if (id == R.id.tabPlan) {
            activity.startActivity(new Intent(activity, PlanActivity.class));
        } else if (id == R.id.tabProgress) {
            activity.startActivity(new Intent(activity, ProgressActivity.class));
        } else if (id == R.id.tabGroup) {
            activity.startActivity(new Intent(activity, GroupActivity.class));
        } else if (id == R.id.tabCoach) {
            activity.startActivity(new Intent(activity, CoachActivity.class));
        }
        if (!(activity instanceof MainActivity)) {
            activity.finish();
        }
        activity.overridePendingTransition(0, 0);
    }
}
