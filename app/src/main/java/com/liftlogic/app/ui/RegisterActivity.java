package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ActivityRegisterBinding;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD = 6;

    private ActivityRegisterBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        auth = FirebaseAuth.getInstance();

        binding.btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkFields();
            }
        });
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void checkFields() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();
        LoginActivity.showEmptyError(binding.tilName, name);
        LoginActivity.showEmptyError(binding.tilEmail, email);
        LoginActivity.showEmptyError(binding.tilPassword, password);
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return;
        }
        if (password.length() < MIN_PASSWORD) {
            binding.tilPassword.setError(getString(R.string.password_too_short));
            return;
        }
        register(name, email, password);
    }

    private void register(String name, String email, String password) {
        binding.btnRegister.setEnabled(false);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        binding.btnRegister.setEnabled(true);
                        if (task.isSuccessful()) {
                            saveProfile(name);
                            finish();
                        } else {
                            String message = task.getException().getMessage();
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveProfile(String name) {
        UserProfile profile = new UserProfile(name, UserProfile.GOAL_FITNESS, new ArrayList<>());
        String uid = auth.getCurrentUser().getUid();
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.child(uid).child("profile").setValue(profile);
    }
}
