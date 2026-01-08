package com.example.questlife;

public class Quest {
    private int id;
    private String title;
    private String description;
    private int difficulty;
    private long dueDate;
    private boolean isCompleted;

    public Quest() {}

    public Quest(String title, String description, int difficulty, long dueDate) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.dueDate = dueDate;
        this.isCompleted = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }
    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}