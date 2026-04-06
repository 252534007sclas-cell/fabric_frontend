package com.example.textile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {

    private EditText emailEditText;
    private TextInputEditText passwordEditText;
    private EditText fullNameEditText;
    private EditText ageEditText;
    private Button signUpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        fullNameEditText = findViewById(R.id.full_name);
        ageEditText = findViewById(R.id.age);
        signUpButton = findViewById(R.id.sign_up_button);

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String fullName = fullNameEditText.getText().toString().trim();
                String ageStr = ageEditText.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty() || fullName.isEmpty() || ageStr.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                    return;
                }

    if (!email.matches("^[a-z].*@gmail\\.com$")) {
        Toast.makeText(SignupActivity.this, "Email must start with a lowercase letter and be a valid @gmail.com address", Toast.LENGTH_SHORT).show();
        return;
    }

    if (!password.matches("[a-zA-Z0-9]{4,}")) {
        Toast.makeText(SignupActivity.this, "Password must be at least 4 characters long and contain only letters and numbers", Toast.LENGTH_SHORT).show();
        return;
    }

    int age;
    try {
        age = Integer.parseInt(ageStr);
    } catch (NumberFormatException e) {
        Toast.makeText(SignupActivity.this, "Please enter a valid age", Toast.LENGTH_SHORT).show();
        return;
    }

    signupUser(email, password, fullName, age);
            }
        });

        TextView signInText = findViewById(R.id.sign_in_text);
        signInText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }

    private void signupUser(String email, String password, String fullName, int age) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        SignupRequest signupRequest = new SignupRequest(email, password, fullName, age);

        Call<SignupResponse> call = apiService.signup(signupRequest);
        call.enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SignupResponse signupResponse = response.body();
                    if ("success".equals(signupResponse.getStatus())) {
                        Toast.makeText(SignupActivity.this, signupResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(SignupActivity.this, signupResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SignupActivity.this, "Signup failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                Toast.makeText(SignupActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
