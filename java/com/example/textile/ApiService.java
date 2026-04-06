package com.example.textile;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {
    @POST("login.php")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("signup.php")
    Call<SignupResponse> signup(@Body SignupRequest signupRequest);

    @POST("forgot_password.php")
    Call<ForgotPasswordResponse> forgotPassword(@Body ForgotPasswordRequest forgotPasswordRequest);

    @POST("get_stock_inventory.php")
    Call<StockResponse> getStockInventory(@Body StockRequest stockRequest);

    @POST("add_stock_item.php")
    Call<AddItemResponse> addStockItem(@Body AddItemRequest addItemRequest);

    @POST("get_profile.php")
    Call<ProfileResponse> getProfile(@Body GetProfileRequest getProfileRequest);

    @POST("update_profile.php")
    Call<UpdateProfileResponse> updateProfile(@Body UpdateProfileRequest updateProfileRequest);

    @Multipart
    @POST("upload_profile_image.php")
    Call<UploadImageResponse> uploadProfileImage(@Part("user_id") RequestBody userId, @Part MultipartBody.Part image);

    @Multipart
    @POST("upload_fabric.php")
    Call<UploadFabricResponse> uploadFabric(@Part("user_id") RequestBody userId, @Part MultipartBody.Part image);

    @POST("get_categories_data.php")
    Call<CategoriesResponse> getCategoriesData(@Body CategoriesRequest categoriesRequest);

    @POST("get_defect_history.php")
    Call<DefectHistoryResponse> getDefectHistory(@Body DefectHistoryRequest defectHistoryRequest);

    @POST("get_report_data.php")
    Call<ReportResponse> getReportData(@Body ReportRequest reportRequest);

    @POST("get_dashboard_stats.php")
    Call<DashboardStatsResponse> getDashboardStats(@Body DashboardStatsRequest dashboardStatsRequest);
}