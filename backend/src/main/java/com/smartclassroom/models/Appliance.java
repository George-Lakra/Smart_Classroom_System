package com.smartclassroom.models;

import java.time.LocalDateTime;

public class Appliance {
    private int id;
    private int classroomId;
    private String name;
    private String type;
    private boolean status;
    private int powerWatts;
    private Integer thresholdStudents;
    private boolean autoMode;
    private LocalDateTime lastUpdated;

    public Appliance() {}

    public Appliance(int classroomId, String name, String type, int powerWatts, Integer thresholdStudents) {
        this.classroomId = classroomId;
        this.name = name;
        this.type = type;
        this.powerWatts = powerWatts;
        this.thresholdStudents = thresholdStudents;
        this.status = false;
        this.autoMode = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClassroomId() { return classroomId; }
    public void setClassroomId(int classroomId) { this.classroomId = classroomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }

    public int getPowerWatts() { return powerWatts; }
    public void setPowerWatts(int powerWatts) { this.powerWatts = powerWatts; }

    public Integer getThresholdStudents() { return thresholdStudents; }
    public void setThresholdStudents(Integer thresholdStudents) { this.thresholdStudents = thresholdStudents; }

    public boolean isAutoMode() { return autoMode; }
    public void setAutoMode(boolean autoMode) { this.autoMode = autoMode; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}