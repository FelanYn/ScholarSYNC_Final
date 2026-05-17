package com.example.geminitest;

import java.util.HashMap;
import java.util.Map;

public class NotificationData {
    private String notificationId;
    private String uid;
    private String taskId;
    private String type;
    private String title;
    private String message;
    private String target;
    private String date;
    private String taskDueDate;
    private String createdAt;
    private boolean read;
    private boolean dismissed;

    public NotificationData() {
        // Required for Firestore
    }

    public NotificationData(String notificationId, String uid, String taskId, String type, String title, String message, String target, String date, String taskDueDate, String createdAt, boolean read, boolean dismissed) {
        this.notificationId = notificationId;
        this.uid = uid;
        this.taskId = taskId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.target = target;
        this.date = date;
        this.taskDueDate = taskDueDate;
        this.createdAt = createdAt;
        this.read = read;
        this.dismissed = dismissed;
    }

    // Getters and Setters
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTaskDueDate() { return taskDueDate; }
    public void setTaskDueDate(String taskDueDate) { this.taskDueDate = taskDueDate; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public boolean isDismissed() { return dismissed; }
    public void setDismissed(boolean dismissed) { this.dismissed = dismissed; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("notificationId", notificationId);
        map.put("uid", uid);
        map.put("taskId", taskId);
        map.put("type", type);
        map.put("title", title);
        map.put("message", message);
        map.put("target", target);
        map.put("date", date);
        map.put("taskDueDate", taskDueDate);
        map.put("createdAt", createdAt);
        map.put("read", read);
        map.put("dismissed", dismissed);
        return map;
    }
}
