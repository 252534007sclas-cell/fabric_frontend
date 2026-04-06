package com.example.textile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImageView;
    private TextView profileNameText, profileEmailText, memberSinceText, userIdText, accountCreatedText;
    private EditText editName, editEmail;
    private Button saveChangesButton;
    private int userId;
    private String originalName, originalEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Get user ID
        userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        profileImageView = findViewById(R.id.profile_image);
        profileNameText = findViewById(R.id.profile_name);
        profileEmailText = findViewById(R.id.profile_email);
        memberSinceText = findViewById(R.id.member_since);
        userIdText = findViewById(R.id.user_id_text);
        accountCreatedText = findViewById(R.id.account_created_text);
        editName = findViewById(R.id.edit_name);
        editEmail = findViewById(R.id.edit_email);
        saveChangesButton = findViewById(R.id.save_changes_button);

        // Set click listeners
        saveChangesButton.setOnClickListener(v -> saveProfileChanges());

        // Setup bottom navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_history) {
                startActivity(new Intent(getApplicationContext(), DefectHistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_categories) {
                startActivity(new Intent(getApplicationContext(), CategoriesActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_stock) {
                startActivity(new Intent(getApplicationContext(), StockActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_reports) {
                startActivity(new Intent(getApplicationContext(), ReportActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (item.getItemId() == R.id.navigation_profile) {
                return true;
            }
            return false;
        });

        Button logoutButton = findViewById(R.id.logout_button);
        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Fetch profile data
        fetchProfile();
    }

    private void fetchProfile() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        GetProfileRequest request = new GetProfileRequest(userId);

        Call<ProfileResponse> call = apiService.getProfile(request);
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profileResponse = response.body();
                    if ("success".equals(profileResponse.getStatus()) && profileResponse.getData() != null) {
                        ProfileResponse.ProfileData data = profileResponse.getData();
                        profileNameText.setText(data.getUsername() != null ? data.getUsername() : "");
                        profileEmailText.setText(data.getEmail() != null ? data.getEmail() : "");
                        memberSinceText.setText("Member since " + (data.getMember_since() != null ? data.getMember_since() : ""));
                        userIdText.setText(String.valueOf(data.getUser_id()));
                        accountCreatedText.setText(data.getAccount_created() != null ? data.getAccount_created() : "");

                        editName.setText(data.getUsername() != null ? data.getUsername() : "");
                        editEmail.setText(data.getEmail() != null ? data.getEmail() : "");

                        originalName = data.getUsername() != null ? data.getUsername() : "";
                        originalEmail = data.getEmail() != null ? data.getEmail() : "";
                    } else {
                        Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Log error response
                    String errorMsg = "Network error";
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            Log.e("ProfileActivity", "Error response: " + errorBody);
                            // Try to parse as JSON
                            try {
                                UpdateProfileResponse errorResponse = new Gson().fromJson(errorBody, UpdateProfileResponse.class);
                                if (errorResponse != null && errorResponse.getMessage() != null) {
                                    errorMsg = errorResponse.getMessage();
                                }
                            } catch (Exception e) {
                                // Not JSON, use raw
                                errorMsg = errorBody;
                            }
                        } catch (Exception e) {
                            Log.e("ProfileActivity", "Failed to read error body", e);
                        }
                    }
                    Toast.makeText(ProfileActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Log.e("ProfileActivity", "Network failure", t);
                Toast.makeText(ProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveProfileChanges() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.equals(originalName) && email.equals(originalEmail)) {
            Toast.makeText(this, "No changes made", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        UpdateProfileRequest request = new UpdateProfileRequest(userId, name, email);

        Call<UpdateProfileResponse> call = apiService.updateProfile(request);
        call.enqueue(new Callback<UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<UpdateProfileResponse> call, Response<UpdateProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UpdateProfileResponse updateResponse = response.body();
                    Toast.makeText(ProfileActivity.this, updateResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    if ("success".equals(updateResponse.getStatus())) {
                        // Refresh profile data
                        fetchProfile();
                    }
                } else {
                    String errorMsg = "Failed to update profile";
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            Log.e("ProfileActivity", "Update error response: " + errorBody);
                            try {
                                UpdateProfileResponse errorResponse = new Gson().fromJson(errorBody, UpdateProfileResponse.class);
                                if (errorResponse != null && errorResponse.getMessage() != null) {
                                    errorMsg = errorResponse.getMessage();
                                }
                            } catch (Exception e) {
                                errorMsg = errorBody;
                            }
                        } catch (Exception e) {
                            Log.e("ProfileActivity", "Failed to read error body", e);
                        }
                    }
                    Toast.makeText(ProfileActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UpdateProfileResponse> call, Throwable t) {
                Log.e("ProfileActivity", "Update network failure", t);
                Toast.makeText(ProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}