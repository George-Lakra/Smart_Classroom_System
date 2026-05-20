package com.smartclassroom.models;

import java.time.LocalDateTime;

public class EnergyLog {
    public int id;
    public int classroomId;
    public LocalDateTime logTime;
    public int studentsCount;
    public boolean lightsOn;
    public boolean fansOn;
    public boolean acOn;
    public int totalWatts;
    public double energyKwh;

    public EnergyLog() {}

    public EnergyLog(int classroomId, int studentsCount, boolean lightsOn,
                     boolean fansOn, boolean acOn, int totalWatts) {
        this.classroomId = classroomId;
        this.studentsCount = studentsCount;
        this.lightsOn = lightsOn;
        this.fansOn = fansOn;
        this.acOn = acOn;
        this.totalWatts = totalWatts;
        this.energyKwh = (totalWatts * 1.0) / 1000.0;
        this.logTime = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClassroomId() { return classroomId; }
    public void setClassroomId(int classroomId) { this.classroomId = classroomId; }

    public LocalDateTime getLogTime() { return logTime; }
    public void setLogTime(LocalDateTime logTime) { this.logTime = logTime; }

    public int getStudentsCount() { return studentsCount; }
    public void setStudentsCount(int studentsCount) { this.studentsCount = studentsCount; }

    public boolean isLightsOn() { return lightsOn; }
    public void setLightsOn(boolean lightsOn) { this.lightsOn = lightsOn; }

    public boolean isFansOn() { return fansOn; }
    public void setFansOn(boolean fansOn) { this.fansOn = fansOn; }

    public boolean isAcOn() { return acOn; }
    public void setAcOn(boolean acOn) { this.acOn = acOn; }

    public int getTotalWatts() { return totalWatts; }
    public void setTotalWatts(int totalWatts) {
        this.totalWatts = totalWatts;
        this.energyKwh = (totalWatts * 1.0) / 1000.0;
    }

    public double getEnergyKwh() { return energyKwh; }
    public void setEnergyKwh(double energyKwh) { this.energyKwh = energyKwh; }
}