package com.example.bmicalculator;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "BMI_History";
    private static final String HISTORY_KEY = "history_data";
    private LinearLayout historyContainer;
    private TextView tvTotalRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyContainer = findViewById(R.id.historyContainer);
        tvTotalRecords = findViewById(R.id.tvTotalRecords);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        loadHistory();

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().clear().apply();
            historyContainer.removeAllViews();
            tvTotalRecords.setText("Total Records: 0");
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String historyData = prefs.getString(HISTORY_KEY, "");
        if (historyData.isEmpty()) {
            tvTotalRecords.setText("Total Records: 0");
            return;
        }

        String[] entries = historyData.split(";");
        tvTotalRecords.setText("Total Records: " + entries.length);
        
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String entry : entries) {
            if (entry.trim().isEmpty()) continue;
            
            // Format: bmi|category|height|weight|date|time
            String[] parts = entry.split("\\|");
            if (parts.length < 6) continue;

            View itemView = inflater.inflate(R.layout.item_history, historyContainer, false);
            
            ((TextView) itemView.findViewById(R.id.tvBmiValue)).setText(parts[0]);
            ((TextView) itemView.findViewById(R.id.tvCategoryLabel)).setText(parts[1]);
            ((TextView) itemView.findViewById(R.id.tvHeight)).setText(parts[2]);
            ((TextView) itemView.findViewById(R.id.tvWeight)).setText(parts[3]);
            ((TextView) itemView.findViewById(R.id.tvDate)).setText(parts[4]);
            ((TextView) itemView.findViewById(R.id.tvTime)).setText(parts[5]);

            historyContainer.addView(itemView);
        }
    }
}
