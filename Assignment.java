package com.example.virtualclassroom;

public class Assignment {
    private String title;
    private String subject;
    private String teacher;
    private String description;
    private String dueDate;
    private int points;
    private boolean isSubmitted;
    private String submittedFile;
    private String submissionDate;
    private String comments;

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public boolean isSubmitted() { return isSubmitted; }
    public void setSubmitted(boolean submitted) { isSubmitted = submitted; }

    public String getSubmittedFile() { return submittedFile; }
    public void setSubmittedFile(String submittedFile) { this.submittedFile = submittedFile; }

    public String getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(String submissionDate) { this.submissionDate = submissionDate; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}

