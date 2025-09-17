package com.nishant.myapplication;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private LinearLayout announcementList;
    private DatabaseReference dbRef;

    // ✅ Apply locale before activity attaches
    @Override
    protected void attachBaseContext(Context newBase) {
        SharedPreferences prefs = newBase.getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String lang = prefs.getString("language", "en");
        Context context = updateLocale(newBase, lang);
        super.attachBaseContext(context);
    }

    private Context updateLocale(Context context, String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        announcementList = findViewById(R.id.announcementList);
        dbRef = FirebaseDatabase.getInstance().getReference("announcements");

        loadAnnouncements();
        setupLogoZoom();

        Button button1 = findViewById(R.id.button1);
        button1.setOnClickListener(v -> startActivity(new Intent(this, WaterQualityActivity.class)));

        Button button2 = findViewById(R.id.button2);
        button2.setOnClickListener(v -> startActivity(new Intent(this, McWaterSupplyActivity.class)));

        Button logoutButton = findViewById(R.id.button8);
        logoutButton.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle(getString(R.string.logout_title))
                    .setMessage(getString(R.string.logout_confirm))
                    .setPositiveButton(getString(R.string.logout_yes), (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton(getString(R.string.logout_cancel), null)
                    .show();
        });

        Button languageButton = findViewById(R.id.languageButton);
        languageButton.setOnClickListener(v -> {
            String[] languages = {"English", "हिंदी", "ਪੰਜਾਬੀ"};
            String[] codes = {"en", "hi", "pa"};

            new android.app.AlertDialog.Builder(this)
                    .setTitle(getString(R.string.choose_language))
                    .setItems(languages, (dialog, which) -> {
                        saveLanguage(codes[which]);
                        recreate(); // restart activity with new locale
                    })
                    .show();
        });
    }

    private void saveLanguage(String langCode) {
        getSharedPreferences("AppPrefs", MODE_PRIVATE)
                .edit()
                .putString("language", langCode)
                .apply();
    }

    private void loadAnnouncements() {
        dbRef.limitToLast(10).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                announcementList.removeAllViews();

                if (!snapshot.hasChildren()) {
                    addInfoRow(getString(R.string.no_announcements));
                    return;
                }

                for (DataSnapshot child : snapshot.getChildren()) {
                    String title = child.child("title").getValue(String.class);
                    String fileUrl = child.child("file").getValue(String.class);
                    addLinkRow(title, fileUrl);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                addInfoRow(getString(R.string.announcement_error));
            }
        });
    }

    private void addInfoRow(String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextSize(13f);
        tv.setTextColor(Color.DKGRAY);
        tv.setPadding(0, 6, 0, 6);
        announcementList.addView(tv);
    }

    private void addLinkRow(String title, String url) {
        TextView tv = new TextView(this);
        tv.setText(title != null ? title : getString(R.string.untitled));
        tv.setTextSize(14f);
        tv.setTextColor(Color.BLUE);
        tv.setPadding(0, 6, 0, 6);
        tv.setClickable(true);
        tv.setOnClickListener(v -> {
            if (url != null && !url.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        });
        announcementList.addView(tv);
    }

    private void setupLogoZoom() {
        ImageView logoImage = findViewById(R.id.logoImage);
        logoImage.setOnClickListener(v -> {
            Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            dialog.setContentView(R.layout.dialog_zoom_image);

            ImageView zoomedImage = dialog.findViewById(R.id.zoomedImage);
            zoomedImage.setImageResource(R.drawable.logo);
            zoomedImage.setOnClickListener(view -> dialog.dismiss());
            dialog.show();
        });
    }
}
