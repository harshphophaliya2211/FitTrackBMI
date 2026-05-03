package com.example.bmicalculator;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etHeight, etWeight;
    private AppCompatButton btnCalculate;
    private CardView cardChart, cardHistory;
    
    // Result views on main page
    private LinearLayout llResult;
    private TextView tvBmiResult, tvCategoryResult;

    private static final String PREFS_NAME = "BMI_History";
    private static final String HISTORY_KEY = "history_data";
    private float lastBmi = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        cardChart = findViewById(R.id.cardChart);
        cardHistory = findViewById(R.id.cardHistory);
        
        llResult = findViewById(R.id.llResult);
        tvBmiResult = findViewById(R.id.tvBmiResult);
        tvCategoryResult = findViewById(R.id.tvCategoryResult);
    }

    private void setupListeners() {
        btnCalculate.setOnClickListener(v -> calculateBMI());
        cardChart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChartActivity.class);
            intent.putExtra("BMI_VALUE", lastBmi);
            startActivity(intent);
        });
        cardHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBMI() {
        String heightStr = etHeight.getText().toString();
        String weightStr = etWeight.getText().toString();

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both height and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float height = Float.parseFloat(heightStr) / 100; // convert cm to m
            float weight = Float.parseFloat(weightStr);

            if (height <= 0 || weight <= 0) {
                Toast.makeText(this, "Please enter valid values", Toast.LENGTH_SHORT).show();
                return;
            }

            lastBmi = weight / (height * height);
            saveToHistory(lastBmi, heightStr, weightStr);
            
            // Show result on main page
            showResultOnMain(lastBmi);
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void showResultOnMain(float bmi) {
        tvBmiResult.setText(String.format(Locale.getDefault(), "%.1f", bmi));
        String category = getBMICategory(bmi);
        tvCategoryResult.setText(category);
        
        // Update category color background (optional but looks nice)
        if (category.equals("Underweight")) tvCategoryResult.getBackground().setTint(getResources().getColor(R.color.bmi_underweight));
        else if (category.equals("Normal Weight")) tvCategoryResult.getBackground().setTint(getResources().getColor(R.color.bmi_normal));
        else if (category.equals("Overweight")) tvCategoryResult.getBackground().setTint(getResources().getColor(R.color.bmi_overweight));
        else tvCategoryResult.getBackground().setTint(getResources().getColor(R.color.bmi_obese));

        llResult.setVisibility(View.VISIBLE);
    }

    private String getBMICategory(float bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25) return "Normal Weight";
        if (bmi < 30) return "Overweight";
        return "Obese";
    }

    private void saveToHistory(float bmi, String height, String weight) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String currentHistory = prefs.getString(HISTORY_KEY, "");
        
        String date = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        
        // Format: bmi|category|height|weight|date|time
        String entry = String.format(Locale.getDefault(), "%.1f|%s|%s|%s|%s|%s", 
                bmi, getBMICategory(bmi), height, weight, date, time);
        
        String newHistory = entry + ";" + currentHistory;
        prefs.edit().putString(HISTORY_KEY, newHistory).apply();
    }
}
