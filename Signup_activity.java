package com.example.virtualclassroom;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;

public class Signup_activity extends BaseActivity {

    EditText username, phone, email, password;
    RadioGroup roleRadioGroup;
    RadioButton studentRadioBtn, teacherRadioBtn;
    Button registerBtn;
    TextView loginText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup); // your updated XML file

        // Initialize views
        username = findViewById(R.id.editTextText);
        phone = findViewById(R.id.editTextPhone);
        email = findViewById(R.id.editTextTextEmailAddress);
        password = findViewById(R.id.editTextTextPassword);
        registerBtn = findViewById(R.id.button);
        loginText = findViewById(R.id.textView8);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        studentRadioBtn = findViewById(R.id.studentRadioBtn);
        teacherRadioBtn = findViewById(R.id.teacherRadioBtn);

        registerBtn.setOnClickListener(view -> registerUser());

        loginText.setOnClickListener(view -> {
            startActivity(new Intent(Signup_activity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String nameStr = username.getText().toString().trim();
        String phoneStr = phone.getText().toString().trim();
        String emailStr = email.getText().toString().trim();
        String passStr = password.getText().toString().trim();
        int selectedRoleId = roleRadioGroup.getCheckedRadioButtonId();

        if (nameStr.isEmpty() || phoneStr.isEmpty() || emailStr.isEmpty() || passStr.isEmpty() || selectedRoleId == -1) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = (selectedRoleId == R.id.studentRadioBtn) ? "student" : "teacher";

        mAuth.createUserWithEmailAndPassword(emailStr, passStr).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    String uid = user.getUid();

                    // Save general data
                    database.getReference().child("users").child(uid).child("name").setValue(nameStr);
                    database.getReference().child("users").child(uid).child("phone").setValue(phoneStr);
                    database.getReference().child("users").child(uid).child("role").setValue(role);

                    // Save role-specific data
                    HashMap<String, String> userData = new HashMap<>();
                    userData.put("name", nameStr);
                    userData.put("email", emailStr);
                    userData.put("phone",phoneStr);

                    if (role.equals("student")) {
                        database.getReference("students").child(uid).setValue(userData);
                        database.getReference("Users").child("Students").child(uid)
                                .setValue(new student(nameStr, emailStr,phoneStr, "student"))
                                .addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful()) {
                                        Toast.makeText(this, "Student registered", Toast.LENGTH_SHORT).show();
                                        finish();
                                    } else {
                                        Toast.makeText(this, "Failed to save student data", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        database.getReference("teachers").child(uid).setValue(userData);
                        database.getReference("Users").child("Teachers").child(uid)
                                .setValue(new teacher(nameStr, emailStr, "teacher"))
                                .addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful()) {
                                        Toast.makeText(this, "Teacher registered", Toast.LENGTH_SHORT).show();
                                        finish();
                                    } else {
                                        Toast.makeText(this, "Failed to save teacher data", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                }
            } else {
                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
