package com.nishant.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.*;

public class WaterQualityActivity extends AppCompatActivity {

    Spinner stateSpinner, districtSpinner, divisionSpinner, subdivisionSpinner;
    Button submitButton;

    String selectedState = "", selectedDistrict = "", selectedDivision = "", selectedSubdivision = "";

    Map<String, List<String>> districtMap = new HashMap<>();
    Map<String, List<String>> divisionMap = new HashMap<>();
    Map<String, List<String>> subdivisionMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_water_quality);

        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinner);
        divisionSpinner = findViewById(R.id.divisionSpinner);
        subdivisionSpinner = findViewById(R.id.subdivisionSpinner);
        submitButton = findViewById(R.id.submitButton);

        setupData();
        setupSpinners();
        setupSubmitButton();
    }

    private void setupData() {
        districtMap.put("Assam", Arrays.asList("Kamrup", "Dibrugarh", "Jorhat"));
        districtMap.put("Manipur", Arrays.asList("Imphal East", "Thoubal", "Churachandpur"));
        districtMap.put("Meghalaya", Arrays.asList("East Khasi Hills", "West Garo Hills"));
        districtMap.put("Tripura", Arrays.asList("West Tripura", "South Tripura"));
        districtMap.put("Nagaland", Arrays.asList("Kohima", "Dimapur"));
        districtMap.put("Mizoram", Arrays.asList("Aizawl", "Lunglei"));
        districtMap.put("Arunachal Pradesh", Arrays.asList("Itanagar", "Tawang"));
        districtMap.put("Sikkim", Arrays.asList("East Sikkim", "West Sikkim"));

        divisionMap.put("Kamrup", Arrays.asList("Guwahati Division", "North Kamrup Division"));
        divisionMap.put("Imphal East", Arrays.asList("Imphal Division"));
        divisionMap.put("East Khasi Hills", Arrays.asList("Shillong Division"));

        subdivisionMap.put("Guwahati Division", Arrays.asList("Guwahati Subdivision", "Dispur Subdivision"));
        subdivisionMap.put("Imphal Division", Arrays.asList("Porompat Subdivision"));
        subdivisionMap.put("Shillong Division", Arrays.asList("Laitumkhrah Subdivision"));
    }

    private void setupSpinners() {
        String[] states = {
                "Arunachal Pradesh", "Assam", "Manipur", "Meghalaya",
                "Mizoram", "Nagaland", "Sikkim", "Tripura"
        };

        ArrayAdapter<String> stateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, states);
        stateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        stateSpinner.setAdapter(stateAdapter);

        stateSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedState = states[position];
                List<String> districts = districtMap.getOrDefault(selectedState, Collections.singletonList("No Districts"));
                ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(WaterQualityActivity.this, android.R.layout.simple_spinner_item, districts);
                districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                districtSpinner.setAdapter(districtAdapter);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDistrict = districtSpinner.getSelectedItem().toString();
                List<String> divisions = divisionMap.getOrDefault(selectedDistrict, Collections.singletonList("No Divisions"));
                ArrayAdapter<String> divisionAdapter = new ArrayAdapter<>(WaterQualityActivity.this, android.R.layout.simple_spinner_item, divisions);
                divisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                divisionSpinner.setAdapter(divisionAdapter);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        divisionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDivision = divisionSpinner.getSelectedItem().toString();
                List<String> subdivisions = subdivisionMap.getOrDefault(selectedDivision, Collections.singletonList("No Subdivisions"));
                ArrayAdapter<String> subdivisionAdapter = new ArrayAdapter<>(WaterQualityActivity.this, android.R.layout.simple_spinner_item, subdivisions);
                subdivisionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                subdivisionSpinner.setAdapter(subdivisionAdapter);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        subdivisionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSubdivision = subdivisionSpinner.getSelectedItem().toString();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSubmitButton() {
        submitButton.setOnClickListener(v -> {
            String summary = "Selected:\n" +
                    "State: " + selectedState + "\n" +
                    "District: " + selectedDistrict + "\n" +
                    "Division: " + selectedDivision + "\n" +
                    "Subdivision: " + selectedSubdivision;

            Toast.makeText(WaterQualityActivity.this, summary, Toast.LENGTH_LONG).show();

            // 🔒 Later: Save to Firebase or use for filtering
        });
    }
}
