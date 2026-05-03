package com.example.bmicalculator;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class ChartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);
        
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        float bmi = getIntent().getFloatExtra("BMI_VALUE", 0);
        TextView tvCurrentBMI = findViewById(R.id.tvCurrentBMI);
        tvCurrentBMI.setText(String.format(Locale.getDefault(), "%.1f", bmi));
    }
}
