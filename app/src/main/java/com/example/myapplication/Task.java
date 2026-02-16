package com.example.myapplication;

public class Task {
    private String title;
    private String description;
    private String date;

    private String priority; // "Low" or "High"
    private boolean isCompleted;

    public Task(String title, String description, String date, String priority) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.priority = priority;
        this.isCompleted = false;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}
