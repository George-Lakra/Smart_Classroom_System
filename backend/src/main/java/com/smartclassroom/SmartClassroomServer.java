package com.smartclassroom;

import com.smartclassroom.config.LocalDateTimeAdapter;
import com.smartclassroom.controller.SmartClassroomController;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.GsonBuilder;

import java.time.LocalDateTime;

import static spark.Spark.*;

public class SmartClassroomServer {
    private static final int PORT = 4567;
    private static SmartClassroomController controller;
    private static Gson gson;

    public static void main(String[] args) {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();

        controller = new SmartClassroomController(gson);

        port(PORT);

        // Enable CORS
        before((request, response) -> {
            response.header("Access-Control-Allow-Origin", "*");
            response.header("Access-Control-Request-Method", "*");
            response.header("Access-Control-Allow-Headers", "*");
            response.type("application/json");
        });

        options("/*", (request, response) -> {
            return "OK";
        });

        // Routes

        // Health check
        get("/api/health", (req, res) -> {
            JsonObject response = new JsonObject();
            response.addProperty("status", "OK");
            response.addProperty("service", "Smart Classroom Energy Management System");
            return gson.toJson(response);
        });

        // Get classroom state
        get("/api/classroom/:id", (req, res) -> {
            try {
                int classroomId = Integer.parseInt(req.params(":id"));
                return controller.getClassroomState(classroomId);
            } catch (NumberFormatException e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", "Invalid classroom ID");
                return gson.toJson(error);
            }
        });

        // Update student count
        post("/api/classroom/:id/students", (req, res) -> {
            try {
                int classroomId = Integer.parseInt(req.params(":id"));
                JsonObject body = gson.fromJson(req.body(), JsonObject.class);
                if (body == null || !body.has("students")) {
                    JsonObject error = new JsonObject();
                    error.addProperty("error", "Missing students field");
                    return gson.toJson(error);
                }
                int students = body.get("students").getAsInt();
                return controller.updateStudentCount(classroomId, students);
            } catch (Exception e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", e.getMessage());
                return gson.toJson(error);
            }
        });

        // Toggle appliance
        post("/api/appliance/:id/toggle", (req, res) -> {
            try {
                int applianceId = Integer.parseInt(req.params(":id"));
                JsonObject body = gson.fromJson(req.body(), JsonObject.class);
                if (body == null || !body.has("status")) {
                    JsonObject error = new JsonObject();
                    error.addProperty("error", "Missing status field");
                    return gson.toJson(error);
                }
                boolean status = body.get("status").getAsBoolean();
                return controller.toggleAppliance(applianceId, status);
            } catch (Exception e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", e.getMessage());
                return gson.toJson(error);
            }
        });

        // Toggle auto mode
        post("/api/appliance/:id/automode", (req, res) -> {
            try {
                int applianceId = Integer.parseInt(req.params(":id"));
                JsonObject body = gson.fromJson(req.body(), JsonObject.class);
                if (body == null || !body.has("autoMode")) {
                    JsonObject error = new JsonObject();
                    error.addProperty("error", "Missing autoMode field");
                    return gson.toJson(error);
                }
                boolean autoMode = body.get("autoMode").getAsBoolean();
                return controller.toggleAutoMode(applianceId, autoMode);
            } catch (Exception e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", e.getMessage());
                return gson.toJson(error);
            }
        });

        // Change mode
        post("/api/classroom/:id/mode", (req, res) -> {
            try {
                int classroomId = Integer.parseInt(req.params(":id"));
                JsonObject body = gson.fromJson(req.body(), JsonObject.class);
                if (body == null || !body.has("mode")) {
                    JsonObject error = new JsonObject();
                    error.addProperty("error", "Missing mode field");
                    return gson.toJson(error);
                }
                String mode = body.get("mode").getAsString();
                return controller.changeMode(classroomId, mode);
            } catch (Exception e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", e.getMessage());
                return gson.toJson(error);
            }
        });

        // Get energy stats
        get("/api/classroom/:id/energy", (req, res) -> {
            try {
                int classroomId = Integer.parseInt(req.params(":id"));
                return controller.getEnergyStats(classroomId);
            } catch (NumberFormatException e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", "Invalid classroom ID");
                return gson.toJson(error);
            }
        });

        // Calculate savings
        get("/api/classroom/:id/savings", (req, res) -> {
            try {
                int classroomId = Integer.parseInt(req.params(":id"));
                return controller.calculateSavings(classroomId);
            } catch (NumberFormatException e) {
                JsonObject error = new JsonObject();
                error.addProperty("error", "Invalid classroom ID");
                return gson.toJson(error);
            }
        });

        // Default route
        get("/", (req, res) -> {
            JsonObject response = new JsonObject();
            response.addProperty("message", "Smart Classroom Energy Management System API");
            response.addProperty("version", "1.0");
            response.addProperty("status", "Running");
            return gson.toJson(response);
        });

        System.out.println("==================================================");
        System.out.println("Smart Classroom Server started on port " + PORT);
        System.out.println("==================================================");
        System.out.println("API Endpoints:");
        System.out.println("  GET  /                           - Welcome page");
        System.out.println("  GET  /api/health                 - Health check");
        System.out.println("  GET  /api/classroom/1            - Get classroom state");
        System.out.println("  POST /api/classroom/1/students   - Update student count");
        System.out.println("  POST /api/appliance/{id}/toggle  - Toggle appliance");
        System.out.println("  POST /api/appliance/{id}/automode - Toggle auto mode");
        System.out.println("  POST /api/classroom/1/mode       - Change mode");
        System.out.println("  GET  /api/classroom/1/energy     - Get energy stats");
        System.out.println("  GET  /api/classroom/1/savings    - Calculate savings");
        System.out.println("==================================================");
    }
}