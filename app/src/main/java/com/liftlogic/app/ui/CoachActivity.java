package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.common.util.concurrent.FutureCallback;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.QuotaExceededException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ActivityCoachBinding;
import com.liftlogic.app.helper.AiCoach;
import com.liftlogic.app.model.Workout;

import java.io.IOException;
import java.util.ArrayList;

public class CoachActivity extends AppCompatActivity {

    private ActivityCoachBinding binding;
    private DatabaseReference workoutsRef;
    private ValueEventListener workoutsListener;
    private ArrayList<Workout> workouts = new ArrayList<>();
    private AiCoach coach;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoachBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new TabBar(this, binding.tabBar, binding.tabBar.tabCoach);
        binding.header.tvScreenTitle.setText(R.string.coach_title);
        binding.segmentChat.setSelected(true);
        binding.segmentReview.setOnClickListener(new DesignOnlyListener());
        coach = new AiCoach(this);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        workoutsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("workouts");
        readWorkouts();

        binding.btnAsk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ask();
            }
        });
    }

    private void readWorkouts() {
        workoutsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                workouts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    workouts.add(child.getValue(Workout.class));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CoachActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        workoutsRef.addValueEventListener(workoutsListener);
    }

    private void ask() {
        String question = binding.etQuestion.getText().toString().trim();
        if (question.isEmpty()) {
            Toast.makeText(this, R.string.write_question, Toast.LENGTH_SHORT).show();
            return;
        }
        showWaiting(question);
        coach.ask(question, workouts, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse response) {
                showAnswer(response.getText());
            }

            @Override
            public void onFailure(@NonNull Throwable error) {
                showAnswer(findErrorText(error));
                if (binding.etQuestion.getText().toString().isEmpty()) {
                    binding.etQuestion.setText(question);
                }
            }
        });
    }

    private String findErrorText(Throwable error) {
        String message = String.valueOf(error.getMessage());
        if (error.getCause() instanceof IOException) {
            return getString(R.string.coach_no_internet);
        }
        if (error instanceof QuotaExceededException) {
            return getString(R.string.coach_limit);
        }
        if (message.contains("App Check")) {
            return getString(R.string.coach_app_check);
        }
        return getString(R.string.coach_error, message);
    }

    private void showWaiting(String question) {
        binding.tvQuestion.setText(question);
        binding.tvQuestion.setVisibility(View.VISIBLE);
        binding.etQuestion.setText("");
        binding.tvAnswer.setVisibility(View.GONE);
        binding.progress.setVisibility(View.VISIBLE);
        binding.btnAsk.setEnabled(false);
    }

    private void showAnswer(String answer) {
        binding.tvAnswer.setText(answer);
        binding.tvAnswer.setVisibility(View.VISIBLE);
        binding.progress.setVisibility(View.GONE);
        binding.btnAsk.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutsRef.removeEventListener(workoutsListener);
    }
}
