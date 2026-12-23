package com.liftlogic.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.adapter.DayPlanAdapter;
import com.liftlogic.app.databinding.ActivityPlanBinding;
import com.liftlogic.app.databinding.ViewPlanTopBinding;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

/**
 * The tab Plan: all the training days. A tap on a day opens its exercises,
 * and the button inside starts this workout.
 *
 */
public class PlanActivity extends AppCompatActivity {

    private ActivityPlanBinding binding;
    /** The part above the days. It is inside the ListView, so it scrolls together with it. */
    private ViewPlanTopBinding top;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private ArrayList<DayPlan> plan = new ArrayList<>();
    private DayPlanAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new TabBar(this, binding.tabBar, binding.tabBar.tabPlan);
        binding.header.tvScreenTitle.setText(R.string.plan_title);
        binding.header.btnAccount.setVisibility(View.VISIBLE);

        top = ViewPlanTopBinding.inflate(getLayoutInflater(), binding.lvDays, false);
        binding.lvDays.addHeaderView(top.getRoot(), null, false);
        adapter = new DayPlanAdapter(this, plan, new View.OnClickListener() {
            @Override
            public void onClick(View button) {
                startWorkout((int) button.getTag());
            }
        });
        binding.lvDays.setAdapter(adapter);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readUser();
        setDayClick();
        setButtons();
    }

    private void readUser() {
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserProfile profile = snapshot.child("profile").getValue(UserProfile.class);
                if (profile != null) {
                    binding.header.tvInitial.setText(profile.getName().substring(0, 1).toUpperCase());
                    top.tvGoal.setText(profile.getGoal());
                }
                showPlan(snapshot.child("plan"));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // After Sign out the database stops this listener. That is not an error.
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    Toast.makeText(PlanActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        };
        userRef.addValueEventListener(userListener);
    }

    private void showPlan(DataSnapshot planSnapshot) {
        plan.clear();
        for (DataSnapshot child : planSnapshot.getChildren()) {
            plan.add(child.getValue(DayPlan.class));
        }
        adapter.notifyDataSetChanged();
        if (plan.isEmpty()) {
            top.tvEmpty.setVisibility(View.VISIBLE);
        } else {
            top.tvEmpty.setVisibility(View.GONE);
        }
    }

    private void setDayClick() {
        binding.lvDays.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // The header is row 0 of the list, so the first day is row 1.
                adapter.toggle(position - binding.lvDays.getHeaderViewsCount());
            }
        });
    }

    private void setButtons() {
        binding.header.btnAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(PlanActivity.this, AccountActivity.class));
            }
        });
        top.btnProgram.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(PlanActivity.this, SetupActivity.class));
            }
        });
        top.btnLibrary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(PlanActivity.this, LibraryActivity.class));
            }
        });
        top.btnRecords.setOnClickListener(new DesignOnlyListener());
    }

    private void startWorkout(int day) {
        Intent intent = new Intent(this, WorkoutActivity.class);
        intent.putExtra(WorkoutActivity.EXTRA_DAY, day);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userRef.removeEventListener(userListener);
    }
}
