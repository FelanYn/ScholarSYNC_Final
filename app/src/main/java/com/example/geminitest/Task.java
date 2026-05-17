package com.example.geminitest;

import java.util.HashMap;
import java.util.Map;

public class Task {
    private String taskId;
    private String uid;
    private String taskName;
    private String note;
    private String category;
    private String createdTime;
    private String dueDate;
    private String updatedAt;
    private boolean completed;

    public Task() {
        // Required for Firestore deserialization
    }

    public Task(String taskId, String uid, String taskName, String note, String category, String createdTime, String dueDate, boolean completed) {
        this.taskId = taskId;
        this.uid = uid;
        this.taskName = taskName;
        this.note = note;
        this.category = category;
        this.createdTime = createdTime;
        this.dueDate = dueDate;
        this.updatedAt = createdTime;
        this.completed = completed;
    }

    // Getters and Setters
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCreatedTime() { return createdTime; }
    public void setCreatedTime(String createdTime) { this.createdTime = createdTime; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("taskId", taskId);
        map.put("uid", uid);
        map.put("taskName", taskName);
        map.put("note", note);
        map.put("category", category);
        map.put("createdTime", createdTime);
        map.put("dueDate", dueDate);
        map.put("updatedAt", updatedAt);
        map.put("completed", completed);
        return map;
    }
}
