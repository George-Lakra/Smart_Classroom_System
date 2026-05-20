package com.smartclassroom.models;

import java.time.LocalDateTime;

public class Classroom {
    private int id;
    private String roomNumber;
    private int capacity;
    private int currentStudents;
    private int totalPower;
    private String currentMode;
    private LocalDateTime createdAt;

    public Classroom() {}

    public Classroom(String roomNumber, int capacity) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.currentStudents = 0;
        this.totalPower = 0;
        this.currentMode = "auto";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getCurrentStudents() { return currentStudents; }
    public void setCurrentStudents(int currentStudents) {
        this.currentStudents = Math.min(currentStudents, capacity);
    }

    public int getTotalPower() { return totalPower; }
    public void setTotalPower(int totalPower) { this.totalPower = totalPower; }

    public String getCurrentMode() { return currentMode; }
    public void setCurrentMode(String currentMode) { this.currentMode = currentMode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}