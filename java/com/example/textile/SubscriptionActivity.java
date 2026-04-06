package com.example.textile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.pm.PackageInfoCompat;

import android.content.pm.PackageInfo;
import androidx.appcompat.app.AppCompatActivity;

import com.android.billingclient.api.*;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionActivity extends AppCompatActivity implements PurchasesUpdatedListener {

    private static final String TAG = "SubscriptionActivity";
    private static final String SUBSCRIPTION_SKU = "nutriai_premium_subscription";
    private static final String TEST_SUBSCRIPTION_SKU = "android.test.purchased";

    private MaterialButton btnSubscribe;
    private MaterialButton btnSkipForNow;
    private BillingClient billingClient;
    private ProductDetails productDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);

        addDebugInformation();
        initializeViews();
        setupBillingClient();
        setupClickListeners();
    }

    private void addDebugInformation() {
        Log.d(TAG, "=== DEBUG INFORMATION ===");
        Log.d(TAG, "Package name: " + getPackageName());

        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            long versionCode = PackageInfoCompat.getLongVersionCode(pInfo);
            String versionName = pInfo.versionName;

            Log.d(TAG, "Version code: " + versionCode);
            Log.d(TAG, "Version name: " + versionName);
        } catch (Exception e) {
            Log.w(TAG, "Unable to get package info: " + e.getMessage());
        }

        Log.d(TAG, "Product ID: " + SUBSCRIPTION_SKU);
        Log.d(TAG, "=========================");
    }

    private void initializeViews() {
        btnSubscribe = findViewById(R.id.btnSubscribe);
        btnSkipForNow = findViewById(R.id.btnSkipForNow);
    }

    private void setupBillingClient() {
        billingClient = BillingClient.newBuilder(this)
                .setListener(this)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing setup successful");
                    querySubscriptionDetails();
                } else {
                    Log.e(TAG, "Billing setup failed: " + billingResult.getDebugMessage());
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Log.d(TAG, "Billing service disconnected");
            }
        });
    }

    private void querySubscriptionDetails() {

        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        productList.add(
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SUBSCRIPTION_SKU)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
        );

        QueryProductDetailsParams params =
                QueryProductDetailsParams.newBuilder()
                        .setProductList(productList)
                        .build();

        billingClient.queryProductDetailsAsync(params,
                (billingResult, productDetailsList) -> {

                    if (billingResult.getResponseCode()
                            == BillingClient.BillingResponseCode.OK
                            && productDetailsList != null
                            && !productDetailsList.isEmpty()) {

                        productDetails = productDetailsList.get(0);
                        Log.d(TAG, "Product details loaded");

                    } else {
                        Log.e(TAG, "No product details found");
                    }
                });
    }

    private void setupClickListeners() {

        btnSkipForNow.setOnClickListener(v -> navigateToMain());

        btnSubscribe.setOnClickListener(v -> launchSubscriptionFlow());
    }

    private void launchSubscriptionFlow() {

        if (!billingClient.isReady()) {
            Toast.makeText(this,
                    "Billing service not ready",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (productDetails == null) {
            Toast.makeText(this,
                    "Subscription not available",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList;

        if (BillingClient.ProductType.SUBS.equals(productDetails.getProductType())) {

            List<ProductDetails.SubscriptionOfferDetails> offers =
                    productDetails.getSubscriptionOfferDetails();

            if (offers == null || offers.isEmpty()) {
                Toast.makeText(this,
                        "No subscription offers available",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String offerToken = offers.get(0).getOfferToken();

            productDetailsParamsList = new ArrayList<>();
            productDetailsParamsList.add(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .setOfferToken(offerToken)
                            .build()
            );

        } else {

            productDetailsParamsList = new ArrayList<>();
            productDetailsParamsList.add(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .build()
            );
        }

        BillingFlowParams billingFlowParams =
                BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(productDetailsParamsList)
                        .build();

        BillingResult result =
                billingClient.launchBillingFlow(this, billingFlowParams);

        if (result.getResponseCode()
                != BillingClient.BillingResponseCode.OK) {

            Toast.makeText(this,
                    "Failed: " + result.getDebugMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult,
                                   List<Purchase> purchases) {

        switch (billingResult.getResponseCode()) {

            case BillingClient.BillingResponseCode.OK:
                if (purchases != null) {
                    for (Purchase purchase : purchases) {
                        handlePurchase(purchase);
                    }
                }
                break;

            case BillingClient.BillingResponseCode.USER_CANCELED:
                Toast.makeText(this,
                        "Purchase canceled",
                        Toast.LENGTH_SHORT).show();
                break;

            case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
                Toast.makeText(this,
                        "Already subscribed",
                        Toast.LENGTH_SHORT).show();
                navigateToMain();
                break;

            default:
                Toast.makeText(this,
                        "Purchase failed: "
                                + billingResult.getDebugMessage(),
                        Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void handlePurchase(Purchase purchase) {

        if (purchase.getPurchaseState()
                == Purchase.PurchaseState.PURCHASED) {

            if (!purchase.isAcknowledged()) {

                AcknowledgePurchaseParams acknowledgeParams =
                        AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(purchase.getPurchaseToken())
                                .build();

                billingClient.acknowledgePurchase(acknowledgeParams,
                        billingResult -> {

                            if (billingResult.getResponseCode()
                                    == BillingClient.BillingResponseCode.OK) {

                                onSubscriptionSuccess();
                            }
                        });

            } else {
                onSubscriptionSuccess();
            }
        }
    }

    private void onSubscriptionSuccess() {

        Toast.makeText(this,
                "Subscription successful!",
                Toast.LENGTH_LONG).show();

        SharedPreferences sharedPref =
                getSharedPreferences("subscription_prefs", MODE_PRIVATE);

        sharedPref.edit()
                .putBoolean("is_premium_user", true)
                .putLong("subscription_time",
                        System.currentTimeMillis())
                .apply();

        // After successful subscription, return to MainActivity and instruct it to open picker
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("open_picker_after_subscribe", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToMain() {

        Intent intent =
            new Intent(this, MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }
}
