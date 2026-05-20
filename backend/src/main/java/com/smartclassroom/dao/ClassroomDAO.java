package com.smartclassroom.dao;

import com.smartclassroom.db.DatabaseConnection;
import com.smartclassroom.models.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassroomDAO {

    public Classroom getClassroom(int id) {
        Classroom classroom = null;
        String sql = "SELECT * FROM classroom WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                classroom = new Classroom();
                classroom.setId(rs.getInt("id"));
                classroom.setRoomNumber(rs.getString("room_number"));
                classroom.setCapacity(rs.getInt("capacity"));
                classroom.setCurrentStudents(rs.getInt("current_students"));
                classroom.setTotalPower(rs.getInt("total_power"));
                classroom.setCurrentMode(rs.getString("current_mode"));
                if (rs.getTimestamp("created_at") != null) {
                    classroom.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting classroom: " + e.getMessage());
        }
        return classroom;
    }

    public List<Appliance> getAppliances(int classroomId) {
        List<Appliance> appliances = new ArrayList<>();
        String sql = "SELECT * FROM appliances WHERE classroom_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Appliance appliance = new Appliance();
                appliance.setId(rs.getInt("id"));
                appliance.setClassroomId(rs.getInt("classroom_id"));
                appliance.setName(rs.getString("name"));
                appliance.setType(rs.getString("type"));
                appliance.setStatus(rs.getBoolean("status"));
                appliance.setPowerWatts(rs.getInt("power_watts"));
                appliance.setThresholdStudents(rs.getInt("threshold_students"));
                appliance.setAutoMode(rs.getBoolean("auto_mode"));
                if (rs.getTimestamp("last_updated") != null) {
                    appliance.setLastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                }
                appliances.add(appliance);
            }
        } catch (SQLException e) {
            System.err.println("Error getting appliances: " + e.getMessage());
        }
        return appliances;
    }

    public boolean updateStudents(int classroomId, int students) {
        String sql = "UPDATE classroom SET current_students = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, students);
            pstmt.setInt(2, classroomId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                applyAutomationRules(classroomId, students);
                logActivity(classroomId, "STUDENT_CHANGE",
                        "Student count updated to " + students);
                calculateTotalPower(classroomId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating students: " + e.getMessage());
        }
        return false;
    }

    private void applyAutomationRules(int classroomId, int students) {
        List<Appliance> appliances = getAppliances(classroomId);

        for (Appliance appliance : appliances) {
            if (appliance.isAutoMode()) {
                boolean shouldBeOn = false;

                if (appliance.getThresholdStudents() != null) {
                    shouldBeOn = students >= appliance.getThresholdStudents();
                }

                if (appliance.isStatus() != shouldBeOn) {
                    updateApplianceStatus(appliance.getId(), shouldBeOn);
                }
            }
        }
    }

    public boolean updateApplianceStatus(int applianceId, boolean status) {
        String sql = "UPDATE appliances SET status = ?, last_updated = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, status);
            pstmt.setInt(2, applianceId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                // Get classroom ID from appliance
                int classroomId = getClassroomIdByAppliance(applianceId);
                if (classroomId > 0) {
                    calculateTotalPower(classroomId);
                    String applianceName = getApplianceName(applianceId);
                    logActivity(classroomId, "APPLIANCE_CHANGE",
                            applianceName + " turned " + (status ? "ON" : "OFF"));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating appliance status: " + e.getMessage());
        }
        return false;
    }

    private int getClassroomIdByAppliance(int applianceId) {
        String sql = "SELECT classroom_id FROM appliances WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("classroom_id");
            }
        } catch (SQLException e) {
            System.err.println("Error getting classroom ID: " + e.getMessage());
        }
        return 0;
    }

    private String getApplianceName(int applianceId) {
        String sql = "SELECT name FROM appliances WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            System.err.println("Error getting appliance name: " + e.getMessage());
        }
        return "Unknown";
    }

    private void calculateTotalPower(int classroomId) {
        String sql = "UPDATE classroom SET total_power = " +
                "(SELECT COALESCE(SUM(power_watts), 0) FROM appliances " +
                "WHERE classroom_id = ? AND status = true) " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            pstmt.setInt(2, classroomId);
            pstmt.executeUpdate();

            // Log energy usage
            logEnergyUsage(classroomId);
        } catch (SQLException e) {
            System.err.println("Error calculating total power: " + e.getMessage());
        }
    }

    private void logEnergyUsage(int classroomId) {
        Classroom classroom = getClassroom(classroomId);
        if (classroom == null) return;

        List<Appliance> appliances = getAppliances(classroomId);
        boolean lightsOn = false, fansOn = false, acOn = false;
        int totalWatts = 0;

        for (Appliance appliance : appliances) {
            if (appliance.isStatus()) {
                totalWatts += appliance.getPowerWatts();
                switch (appliance.getType().toLowerCase()) {
                    case "light": lightsOn = true; break;
                    case "fan": fansOn = true; break;
                    case "ac": acOn = true; break;
                }
            }
        }

        String sql = "INSERT INTO energy_log (classroom_id, students_count, lights_on, " +
                "fans_on, ac_on, total_watts, energy_kwh) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            pstmt.setInt(2, classroom.getCurrentStudents());
            pstmt.setBoolean(3, lightsOn);
            pstmt.setBoolean(4, fansOn);
            pstmt.setBoolean(5, acOn);
            pstmt.setInt(6, totalWatts);
            pstmt.setDouble(7, totalWatts / 1000.0); // Convert to kWh

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error logging energy usage: " + e.getMessage());
        }
    }

    public void logActivity(int classroomId, String activityType, String details) {
        String sql = "INSERT INTO activity_log (classroom_id, activity_type, details) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            pstmt.setString(2, activityType);
            pstmt.setString(3, details);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error logging activity: " + e.getMessage());
        }
    }

    public List<String> getActivityLogs(int classroomId, int limit) {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT log_time, activity_type, details FROM activity_log " +
                "WHERE classroom_id = ? ORDER BY log_time DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            pstmt.setInt(2, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String time = rs.getTimestamp("log_time").toLocalDateTime().toString();
                String type = rs.getString("activity_type");
                String details = rs.getString("details");
                logs.add(time + " - [" + type + "] " + details);
            }
        } catch (SQLException e) {
            System.err.println("Error getting activity logs: " + e.getMessage());
        }
        return logs;
    }

    public List<EnergyLog> getEnergyLogs(int classroomId, int limit) {
        List<EnergyLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM energy_log WHERE classroom_id = ? ORDER BY log_time DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, classroomId);
            pstmt.setInt(2, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EnergyLog log = new EnergyLog();
                log.setId(rs.getInt("id"));
                log.setClassroomId(rs.getInt("classroom_id"));
                log.setLogTime(rs.getTimestamp("log_time").toLocalDateTime());
                log.setStudentsCount(rs.getInt("students_count"));
                log.setLightsOn(rs.getBoolean("lights_on"));
                log.setFansOn(rs.getBoolean("fans_on"));
                log.setAcOn(rs.getBoolean("ac_on"));
                log.setTotalWatts(rs.getInt("total_watts"));
                log.setEnergyKwh(rs.getDouble("energy_kwh"));
                logs.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Error getting energy logs: " + e.getMessage());
        }
        return logs;
    }

    public boolean updateMode(int classroomId, String mode) {
        String sql = "UPDATE classroom SET current_mode = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mode);
            pstmt.setInt(2, classroomId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                logActivity(classroomId, "MODE_CHANGE", "Changed to " + mode + " mode");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating mode: " + e.getMessage());
        }
        return false;
    }

    public boolean toggleAutoMode(int applianceId, boolean autoMode) {
        String sql = "UPDATE appliances SET auto_mode = ?, last_updated = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, autoMode);
            pstmt.setInt(2, applianceId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error toggling auto mode: " + e.getMessage());
        }
        return false;
    }
}