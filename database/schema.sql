-- Classroom table
CREATE TABLE classroom (
    id SERIAL PRIMARY KEY,
    room_number VARCHAR(50) UNIQUE NOT NULL,
    capacity INT NOT NULL DEFAULT 30,
    current_students INT DEFAULT 0,
    total_power INT DEFAULT 0,
    current_mode VARCHAR(20) DEFAULT 'auto',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Appliances table
CREATE TABLE appliances (
    id SERIAL PRIMARY KEY,
    classroom_id INT NOT NULL REFERENCES classroom(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status BOOLEAN DEFAULT FALSE,
    power_watts INT NOT NULL,
    threshold_students INT,
    auto_mode BOOLEAN DEFAULT TRUE,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Energy log table
CREATE TABLE energy_log (
    id SERIAL PRIMARY KEY,
    classroom_id INT NOT NULL REFERENCES classroom(id) ON DELETE CASCADE,
    log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    students_count INT NOT NULL,
    lights_on BOOLEAN DEFAULT FALSE,
    fans_on BOOLEAN DEFAULT FALSE,
    ac_on BOOLEAN DEFAULT FALSE,
    total_watts INT DEFAULT 0,
    energy_kwh DECIMAL(10,2) DEFAULT 0
);

-- Activity log table
CREATE TABLE activity_log (
    id SERIAL PRIMARY KEY,
    classroom_id INT NOT NULL REFERENCES classroom(id) ON DELETE CASCADE,
    log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activity_type VARCHAR(50),
    details TEXT,
    metadata JSONB DEFAULT '{}'::jsonb
);

-- Daily statistics table
CREATE TABLE daily_stats (
    id SERIAL PRIMARY KEY,
    classroom_id INT NOT NULL REFERENCES classroom(id) ON DELETE CASCADE,
    stat_date DATE NOT NULL,
    avg_students DECIMAL(5,2) DEFAULT 0,
    total_energy_kwh DECIMAL(10,2) DEFAULT 0,
    energy_cost DECIMAL(10,2) DEFAULT 0,
    co2_saved_kg DECIMAL(10,2) DEFAULT 0,
    hours_operation INT DEFAULT 0,
    UNIQUE(classroom_id, stat_date)
);

-- Insert initial classroom
INSERT INTO classroom (room_number, capacity) VALUES ('101', 30);

-- Insert appliances for classroom 1
INSERT INTO appliances (classroom_id, name, type, power_watts, threshold_students) VALUES
(1, 'Main Lights', 'light', 200, 1),
(1, 'Ceiling Fans', 'fan', 150, 2),
(1, 'Air Conditioner', 'ac', 1500, 5);

-- Create indexes
CREATE INDEX idx_energy_log_time ON energy_log(log_time);
CREATE INDEX idx_activity_log_time ON activity_log(log_time);
CREATE INDEX idx_daily_stats_date ON daily_stats(stat_date);
CREATE INDEX idx_appliances_classroom ON appliances(classroom_id);

Grant all privileges on classroom,appliances,energy_log,activity_log,daily_stats to george;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO george;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO george;