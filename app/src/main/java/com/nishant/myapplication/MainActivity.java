package com.nishant.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "PhoneAuth";

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private EditText phoneEditText, otpEditText;
    private Button sendOtpButton, verifyOtpButton, resendOtpButton;
    private LinearLayout otpSection;
    private ProgressBar progressBar;

    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ✅ Check if user is already signed in
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        phoneEditText = findViewById(R.id.phoneEditText);
        otpEditText = findViewById(R.id.otpEditText);
        sendOtpButton = findViewById(R.id.sendOtpButton);
        verifyOtpButton = findViewById(R.id.verifyOtpButton);
        resendOtpButton = findViewById(R.id.resendOtpButton);
        otpSection = findViewById(R.id.otpSection);
        progressBar = findViewById(R.id.progressBar);

        initCallbacks();

        sendOtpButton.setOnClickListener(v -> {
            String raw = phoneEditText.getText().toString().trim();
            if (!isValidTenDigit(raw)) {
                toast("Enter a valid 10-digit phone");
                return;
            }
            String phoneNumber = "+91" + raw;
            startLoading(true);
            sendVerificationCode(phoneNumber);
        });

        verifyOtpButton.setOnClickListener(v -> {
            String code = otpEditText.getText().toString().trim();
            if (TextUtils.isEmpty(code) || code.length() < 6) {
                toast("Enter OTP");
                return;
            }
            if (verificationId == null) {
                toast("No verification in progress. Send OTP again.");
                return;
            }
            startLoading(true);
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
            signInWithPhoneAuthCredential(credential);
        });

        resendOtpButton.setOnClickListener(v -> {
            String raw = phoneEditText.getText().toString().trim();
            if (!isValidTenDigit(raw)) {
                toast("Enter a valid 10-digit phone");
                return;
            }
            if (resendToken == null) {
                toast("Please request OTP first.");
                return;
            }
            String phoneNumber = "+91" + raw;
            startLoading(true);
            resendVerificationCode(phoneNumber, resendToken);
        });
    }

    private void initCallbacks() {
        callbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            @Override
            public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                Log.d(TAG, "onVerificationCompleted: auto-retrieval");
                signInWithPhoneAuthCredential(credential);
            }

            @Override
            public void onVerificationFailed(@NonNull FirebaseException e) {
                startLoading(false);
                Log.e(TAG, "onVerificationFailed: " + e.getMessage(), e);
                toast("Verification failed: " + e.getMessage());
                otpSection.setVisibility(View.GONE);
                resendOtpButton.setVisibility(View.GONE);
            }

            @Override
            public void onCodeSent(@NonNull String verId,
                                   @NonNull PhoneAuthProvider.ForceResendingToken token) {
                startLoading(false);
                Log.d(TAG, "onCodeSent: verificationId received");
                toast("OTP sent");
                verificationId = verId;
                resendToken = token;
                otpSection.setVisibility(View.VISIBLE);
                resendOtpButton.setVisibility(View.VISIBLE);
            }
        };
    }

    private void sendVerificationCode(String phoneNumber) {
        Log.d(TAG, "sendVerificationCode: " + phoneNumber);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void resendVerificationCode(String phoneNumber, PhoneAuthProvider.ForceResendingToken token) {
        Log.d(TAG, "resendVerificationCode: " + phoneNumber);
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .setForceResendingToken(token)
                .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        Log.d(TAG, "signInWithPhoneAuthCredential: start");
        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    startLoading(false);
                    if (task.isSuccessful()) {
                        FirebaseUser user = task.getResult().getUser();
                        if (user == null) {
                            toast("Auth failed: user null");
                            return;
                        }
                        String phone = user.getPhoneNumber();
                        String uid = user.getUid();
                        Log.d(TAG, "signIn success. uid=" + uid + " phone=" + phone);
                        toast("Signed in as: " + phone);

                        // Navigate immediately
                        startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                        finish();

                        // Fire-and-forget Firestore write
                        Map<String, Object> map = new HashMap<>();
                        map.put("uid", uid);
                        map.put("phone", phone);
                        db.collection("users").document(uid).set(map)
                                .addOnSuccessListener(aVoid -> Log.d(TAG, "Firestore: user saved"))
                                .addOnFailureListener(e -> Log.e(TAG, "Firestore error: " + e.getMessage(), e));
                    } else {
                        Exception e = task.getException();
                        Log.e(TAG, "signIn failed: " + (e != null ? e.getMessage() : "unknown"));
                        toast("Sign-in failed" + (e != null ? ": " + e.getMessage() : ""));
                    }
                })
                .addOnFailureListener(e -> {
                    startLoading(false);
                    Log.e(TAG, "signIn failure listener: " + e.getMessage(), e);
                    toast("Sign-in error: " + e.getMessage());
                });
    }

    private boolean isValidTenDigit(String raw) {
        return !TextUtils.isEmpty(raw) && raw.length() == 10 && TextUtils.isDigitsOnly(raw);
    }

    private void startLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        sendOtpButton.setEnabled(!loading);
        verifyOtpButton.setEnabled(!loading);
        resendOtpButton.setEnabled(!loading);
        phoneEditText.setEnabled(!loading);
        otpEditText.setEnabled(!loading);
    }

    private void toast(String msg) {
        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
    }
}
