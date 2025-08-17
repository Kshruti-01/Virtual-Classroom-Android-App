package com.example.virtualclassroom;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.UploadTask;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.FirebaseStorage;

import java.util.UUID;

public class AssignmentActivity extends BaseActivity {

    private TextView tvTitle, tvSubject, tvTeacher, tvDescription, tvDueDate, tvPoints, tvSubmissionStatus, tvSubmittedFile, tvSelectedFile;
    private EditText etComments;
    private Button btnSelectFile, btnSubmitAssignment;
    private ProgressBar progressBar;

    private Uri selectedFileUri = null;
    private String assignmentId = "assignment_001"; // Sample ID. Replace with dynamic one if needed.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment);


        // Bind UI components
        tvTitle = findViewById(R.id.tv_assignment_title);
        tvSubject = findViewById(R.id.tv_subject);
        tvTeacher = findViewById(R.id.tv_teacher);
        tvDescription = findViewById(R.id.tv_description);
        tvDueDate = findViewById(R.id.tv_due_date);
        tvPoints = findViewById(R.id.tv_points);
        tvSubmissionStatus = findViewById(R.id.tv_submission_status);
        tvSubmittedFile = findViewById(R.id.tv_submitted_file);
        tvSelectedFile = findViewById(R.id.tv_selected_file);
        etComments = findViewById(R.id.et_comments);
        btnSelectFile = findViewById(R.id.btn_select_file);
        btnSubmitAssignment = findViewById(R.id.btn_submit_assignment);
        progressBar = findViewById(R.id.progress_bar);

        btnSelectFile.setOnClickListener(v -> selectFile());
        btnSubmitAssignment.setOnClickListener(v -> uploadAssignment());

        fetchAssignmentData();
    }

    private void fetchAssignmentData() {
        databaseReference.child("assignments").child(assignmentId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Assignment assignment = snapshot.getValue(Assignment.class);
                        if (assignment != null) {
                            populateUI(assignment);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AssignmentActivity.this, "Failed to load assignment.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void populateUI(Assignment assignment) {
        tvTitle.setText(assignment.getTitle());
        tvSubject.setText("Subject: " + assignment.getSubject());
        tvTeacher.setText("Teacher: " + assignment.getTeacher());
        tvDescription.setText(assignment.getDescription());
        tvDueDate.setText(assignment.getDueDate());
        tvPoints.setText(assignment.getPoints());

        // Optional: Load previous submission data
        // You can implement it if needed
    }

    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData();
            if (selectedFileUri != null) {
                String fileName = selectedFileUri.getLastPathSegment();
                tvSelectedFile.setText(fileName);
                btnSubmitAssignment.setEnabled(true);
            }
        }
    }

    private void uploadAssignment() {
        if (selectedFileUri == null) {
            Toast.makeText(this, "Please select a file first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        String uniqueFileName = "assignments/" + UUID.randomUUID().toString();

        StorageReference fileRef = FirebaseStorage.getInstance().getReference().child(uniqueFileName);

        fileRef.putFile(selectedFileUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String fileUrl = uri.toString();

                    // Save to Firebase Realtime Database
                    String userId = getCurrentUserId(); // From BaseActivity
                    String comments = etComments.getText().toString();

                    databaseReference.child("submissions")
                            .child(assignmentId)
                            .child(userId)
                            .setValue(new Submission(fileUrl, comments, "Submitted"))
                            .addOnCompleteListener(task -> {
                                progressBar.setVisibility(View.GONE);
                                if (task.isSuccessful()) {
                                    Toast.makeText(this, "Assignment submitted!", Toast.LENGTH_SHORT).show();
                                    tvSubmissionStatus.setText("Submitted");
                                    tvSubmittedFile.setText(fileUrl);
                                    tvSubmittedFile.setVisibility(View.VISIBLE);
                                } else {
                                    Toast.makeText(this, "Submission failed", Toast.LENGTH_SHORT).show();
                                }
                            });

                }))
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String getCurrentUserId() {
        return mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "unknown_user";
    }

    // Helper class for submission (can be moved to a separate file)
    public static class Submission {
        public String fileUrl;
        public String comments;
        public String status;

        public Submission() {}

        public Submission(String fileUrl, String comments, String status) {
            this.fileUrl = fileUrl;
            this.comments = comments;
            this.status = status;
        }
    }
}
