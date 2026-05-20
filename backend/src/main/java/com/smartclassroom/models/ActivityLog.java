package com.smartclassroom.models;

import java.time.LocalDateTime;

public class ActivityLog {
    private int id;
    private int classroomId;
    private LocalDateTime logTime;
    private String activityType;
    private String details;

    public ActivityLog() {}

    public ActivityLog(int classroomId, String activityType, String details) {
        this.classroomId = classroomId;
        this.activityType = activityType;
        this.details = details;
        this.logTime = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClassroomId() { return classroomId; }
    public void setClassroomId(int classroomId) { this.classroomId = classroomId; }

    public LocalDateTime getLogTime() { return logTime; }
    public void setLogTime(LocalDateTime logTime) { this.logTime = logTime; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}