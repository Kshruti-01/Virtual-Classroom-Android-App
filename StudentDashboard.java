package com.example.virtualclassroom;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends BaseActivity {

    DrawerLayout drawerLayout;
    ImageView menuIcon;
    BarChart attendanceChart;
    EditText editDoubt;
    Button btnAskDoubt;

    // Card buttons
    LinearLayout cardAssign, cardTest, cardAttendance, cardClass;

    FirebaseAuth mAuth;
    FirebaseDatabase database;

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Initialize Firebase
        database = FirebaseDatabase.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        drawerLayout = findViewById(R.id.drawerLayout);
        menuIcon = findViewById(R.id.menuIcon);
        attendanceChart = findViewById(R.id.attendanceChart);
        editDoubt = findViewById(R.id.editDoubt);
        btnAskDoubt = findViewById(R.id.btnAskDoubt);

        // Initialize Cards
        cardAssign = findViewById(R.id.card_assign);
        cardTest = findViewById(R.id.card_test);
        cardAttendance = findViewById(R.id.card_attendance);
        cardClass = findViewById(R.id.card_class);

        // Toggle Navigation Drawer
        menuIcon.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.openDrawer(GravityCompat.START);
            } else {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        });

        // Ask Doubt Button Click
        btnAskDoubt.setOnClickListener(v -> {
            String doubt = editDoubt.getText().toString().trim();
            if (!doubt.isEmpty()) {
                String userId = mAuth.getCurrentUser().getUid();
                database.getReference("Doubts").child(userId).push().setValue(doubt);
                Toast.makeText(this, "Doubt submitted", Toast.LENGTH_SHORT).show();
                editDoubt.setText("");
            } else {
                Toast.makeText(this, "Please enter a doubt", Toast.LENGTH_SHORT).show();
            }
        });

        // Load Attendance Chart
        loadAttendanceChart();

        // Set click listeners for cards
        setupCardListeners();
    }

    private void setupCardListeners() {
        cardAssign.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboard.this, AssignmentActivity.class));
        });

        cardTest.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboard.this, TestActivity.class));
        });

        cardAttendance.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboard.this, AttendanceDetailsActivity.class));
        });

        cardClass.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboard.this, JoinClassActivity.class));
        });
    }

    private void loadAttendanceChart() {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference attendanceRef = database.getReference("Attendance").child(userId);

        attendanceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BarEntry> entries = new ArrayList<>();
                int index = 0;
                for (DataSnapshot subjectSnapshot : snapshot.getChildren()) {
                    Long present = subjectSnapshot.child("present").getValue(Long.class);
                    if (present != null) {
                        entries.add(new BarEntry(index++, present));
                    }
                }

                BarDataSet dataSet = new BarDataSet(entries, "Attendance");
                dataSet.setColor(Color.parseColor("#3F51B5"));
                BarData barData = new BarData(dataSet);
                barData.setBarWidth(0.9f);

                attendanceChart.setData(barData);
                attendanceChart.setFitBars(true);
                Description description = new Description();
                description.setText("Subject-wise Attendance");
                attendanceChart.setDescription(description);
                attendanceChart.invalidate();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentDashboard.this, "Failed to load attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
