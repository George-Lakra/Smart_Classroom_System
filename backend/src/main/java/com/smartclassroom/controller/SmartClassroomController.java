package com.smartclassroom.controller;

import com.smartclassroom.dao.ClassroomDAO;
import com.smartclassroom.models.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.List;

public class SmartClassroomController {
    private ClassroomDAO classroomDAO;
    private Gson gson;

    public SmartClassroomController(Gson gson) {
        this.classroomDAO = new ClassroomDAO();
        this.gson = gson;
    }

    public String getClassroomState(int classroomId) {
        Classroom classroom = classroomDAO.getClassroom(classroomId);
        List<Appliance> appliances = classroomDAO.getAppliances(classroomId);
        List<String> activityLogs = classroomDAO.getActivityLogs(classroomId, 10);

        JsonObject response = new JsonObject();
        JsonObject classroomObj = new JsonObject();

        if (classroom != null) {
            classroomObj.addProperty("id", classroom.getId());
            classroomObj.addProperty("roomNumber", classroom.getRoomNumber());
            classroomObj.addProperty("capacity", classroom.getCapacity());
            classroomObj.addProperty("currentStudents", classroom.getCurrentStudents());
            classroomObj.addProperty("totalPower", classroom.getTotalPower());
            classroomObj.addProperty("currentMode", classroom.getCurrentMode());
            response.add("classroom", classroomObj);
        } else {
            // Return default values if classroom not found
            classroomObj.addProperty("id", classroomId);
            classroomObj.addProperty("roomNumber", "101");
            classroomObj.addProperty("capacity", 30);
            classroomObj.addProperty("currentStudents", 0);
            classroomObj.addProperty("totalPower", 0);
            classroomObj.addProperty("currentMode", "auto");
            response.add("classroom", classroomObj);
        }

        response.add("appliances", gson.toJsonTree(appliances));
        response.add("activityLog", gson.toJsonTree(activityLogs));

        return gson.toJson(response);
    }

    public String updateStudentCount(int classroomId, int students) {
        boolean success = classroomDAO.updateStudents(classroomId, students);

        JsonObject response = new JsonObject();
        response.addProperty("success", success);

        return gson.toJson(response);
    }

    public String toggleAppliance(int applianceId, boolean status) {
        boolean success = classroomDAO.updateApplianceStatus(applianceId, status);

        JsonObject response = new JsonObject();
        response.addProperty("success", success);

        return gson.toJson(response);
    }

    public String toggleAutoMode(int applianceId, boolean autoMode) {
        boolean success = classroomDAO.toggleAutoMode(applianceId, autoMode);

        JsonObject response = new JsonObject();
        response.addProperty("success", success);

        return gson.toJson(response);
    }

    public String changeMode(int classroomId, String mode) {
        boolean success = classroomDAO.updateMode(classroomId, mode);

        JsonObject response = new JsonObject();
        response.addProperty("success", success);

        return gson.toJson(response);
    }

    public String getEnergyStats(int classroomId) {
        List<EnergyLog> energyLogs = classroomDAO.getEnergyLogs(classroomId, 10);
        JsonObject response = new JsonObject();
        response.add("energyLogs", gson.toJsonTree(energyLogs));

        return gson.toJson(response);
    }

    public String calculateSavings(int classroomId) {
        Classroom classroom = classroomDAO.getClassroom(classroomId);
        List<Appliance> appliances = classroomDAO.getAppliances(classroomId);

        // Default values if classroom not found
        int currentStudents = 0;
        int totalPower = 0;
        if (classroom != null) {
            currentStudents = classroom.getCurrentStudents();
            totalPower = classroom.getTotalPower();
        }

        // Calculate maximum power (all appliances ON)
        int maxPower = 0;
        for (Appliance appliance : appliances) {
            maxPower += appliance.getPowerWatts();
        }

        // Calculate savings based on 8-hour school day
        double currentEnergy = (totalPower * 8.0) / 1000.0; // kWh
        double maxEnergy = (maxPower * 8.0) / 1000.0; // kWh
        double energySaved = maxEnergy - currentEnergy;
        double costSaved = energySaved * 0.12; // $0.12 per kWh
        double co2Saved = energySaved * 0.5; // 0.5 kg CO2 per kWh

        JsonObject response = new JsonObject();
        response.addProperty("currentPower", totalPower);
        response.addProperty("maxPower", maxPower);
        response.addProperty("currentStudents", currentStudents);
        response.addProperty("energyUsed", currentEnergy);
        response.addProperty("energySaved", energySaved);
        response.addProperty("costSaved", costSaved);
        response.addProperty("co2Saved", co2Saved);
        response.addProperty("efficiency", maxPower > 0 ?
                ((maxPower - totalPower) * 100.0 / maxPower) : 0);

        return gson.toJson(response);
    }
}