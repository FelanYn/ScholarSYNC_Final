package com.example.geminitest;

import java.util.HashMap;
import java.util.Map;

public class CalendarData {
    private String calendarId;
    private String taskId;
    private String uid;
    private String category;
    private String note;
    private String dueDate;
    private String color;
    private boolean completed;
    private String createdTime;

    public CalendarData() {
        // Required for Firestore
    }

    public CalendarData(String calendarId, String taskId, String uid, String category, String note, String dueDate, String color, boolean completed, String createdTime) {
        this.calendarId = calendarId;
        this.taskId = taskId;
        this.uid = uid;
        this.category = category;
        this.note = note;
        this.dueDate = dueDate;
        this.color = color;
        this.completed = completed;
        this.createdTime = createdTime;
    }

    // Getters and Setters
    public String getCalendarId() { return calendarId; }
    public void setCalendarId(String calendarId) { this.calendarId = calendarId; }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getCreatedTime() { return createdTime; }
    public void setCreatedTime(String createdTime) { this.createdTime = createdTime; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("calendarId", calendarId);
        map.put("taskId", taskId);
        map.put("uid", uid);
        map.put("category", category);
        map.put("note", note);
        map.put("dueDate", dueDate);
        map.put("color", color);
        map.put("completed", completed);
        map.put("createdTime", createdTime);
        return map;
    }
}
