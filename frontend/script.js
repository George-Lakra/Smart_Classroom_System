class SmartClassroom {
    constructor() {
        this.state = {
            classroomId: 1,
            students: 0,
            maxCapacity: 30,
            appliances: {
                lights: { id: 1, status: false, power: 200, auto: true },
                fans: { id: 2, status: false, power: 150, auto: true },
                ac: { id: 3, status: false, power: 1500, auto: true }
            },
            mode: "auto",
            backendAvailable: true
        };

        this.elements = {
            studentCount: document.getElementById('studentCount'),
            totalStudents: document.getElementById('totalStudents'),
            boardStudents: document.getElementById('boardStudents'),
            footerStudents: document.getElementById('footerStudents'),
            totalPower: document.getElementById('totalPower'),
            currentPower: document.getElementById('currentPower'),
            savings: document.getElementById('savings'),
            energySaved: document.getElementById('energySaved'),
            co2Saved: document.getElementById('co2Saved'),
            powerProgress: document.getElementById('powerProgress'),
            energyMode: document.getElementById('energyMode'),
            lastUpdate: document.getElementById('lastUpdate'),
            uptime: document.getElementById('uptime'),
            studentSlider: document.getElementById('studentSlider'),
            addStudent: document.getElementById('addStudent'),
            removeStudent: document.getElementById('removeStudent'),
            clearAll: document.getElementById('clearAll'),
            clearLog: document.getElementById('clearLog'),
            autoMode: document.getElementById('autoMode'),
            toggleLights: document.getElementById('toggleLights'),
            toggleFans: document.getElementById('toggleFans'),
            toggleAC: document.getElementById('toggleAC'),
            desksArea: document.getElementById('desksArea'),
            emptyMessage: document.getElementById('emptyMessage'),
            logContainer: document.getElementById('logContainer'),
            lightIndicator: document.getElementById('lightIndicator'),
            fanIndicator: document.getElementById('fanIndicator'),
            acIndicator: document.getElementById('acIndicator'),
            boardMode: document.getElementById('boardMode'),
            lightStatus: document.getElementById('lightStatus'),
            fanStatus: document.getElementById('fanStatus'),
            acStatus: document.getElementById('acStatus'),
            light1: document.getElementById('light1'),
            light2: document.getElementById('light2'),
            fan1: document.getElementById('fan1'),
            fan2: document.getElementById('fan2'),
            acUnit: document.getElementById('acUnit'),
            lightRule: document.getElementById('lightRule'),
            fanRule: document.getElementById('fanRule'),
            acRule: document.getElementById('acRule')
        };

        this.init();
    }

    async init() {
        this.bindEvents();
        this.startUptimeCounter();
        
        // Test backend connection
        await this.testBackend();
        
        // Load initial data
        await this.loadFromBackend();
        
        // Start periodic updates
        setInterval(() => this.syncWithBackend(), 30000); // Sync every 30 seconds
    }

    bindEvents() {
        this.elements.addStudent.addEventListener('click', () => this.addStudent());
        this.elements.removeStudent.addEventListener('click', () => this.removeStudent());
        this.elements.clearAll.addEventListener('click', () => this.clearStudents());
        this.elements.clearLog.addEventListener('click', () => this.clearLog());
        this.elements.autoMode.addEventListener('click', () => this.toggleMode());
        
        this.elements.studentSlider.addEventListener('input', (e) => {
            const newCount = parseInt(e.target.value);
            this.state.students = newCount;
            this.updateStudentDisplay();
            this.updateStudentsToBackend(newCount);
        });
        
        this.elements.toggleLights.addEventListener('change', (e) => {
            this.toggleAppliance('lights', e.target.checked, true);
        });
        
        this.elements.toggleFans.addEventListener('change', (e) => {
            this.toggleAppliance('fans', e.target.checked, true);
        });
        
        this.elements.toggleAC.addEventListener('change', (e) => {
            this.toggleAppliance('ac', e.target.checked, true);
        });
    }

    async testBackend() {
        try {
            const response = await fetch('http://localhost:4567/api/health');
            if (response.ok) {
                const data = await response.json();
                console.log("Backend connected:", data);
                this.state.backendAvailable = true;
                this.addLog("Connected to backend server");
            } else {
                throw new Error("Backend not responding");
            }
        } catch (error) {
            console.log("Backend not available:", error.message);
            this.state.backendAvailable = false;
            this.addLog("Running in simulation mode");
        }
    }

    async loadFromBackend() {
        if (!this.state.backendAvailable) return;
        
        try {
            const response = await fetch(`http://localhost:4567/api/classroom/${this.state.classroomId}`);
            const data = await response.json();
            
            if (data.classroom) {
                this.state.students = data.classroom.currentStudents || 0;
                this.state.mode = data.classroom.currentMode || 'auto';
                this.updateStudentDisplay();
                this.updateModeDisplay();
            }
            
            if (data.appliances) {
                data.appliances.forEach(appliance => {
                    const type = this.getApplianceType(appliance.name);
                    if (type && this.state.appliances[type]) {
                        this.state.appliances[type].status = appliance.status;
                        this.state.appliances[type].id = appliance.id;
                        this.updateApplianceVisual(type, appliance.status);
                        this.updateToggleSwitch(type, appliance.status);
                        this.updateStatusIndicators(type, appliance.status);
                    }
                });
            }
            
            if (data.activityLog) {
                this.updateActivityLog(data.activityLog);
            }
            
            // Load energy stats
            await this.loadEnergyStats();
            
        } catch (error) {
            console.log("Error loading from backend:", error.message);
            this.state.backendAvailable = false;
        }
    }

    async syncWithBackend() {
        if (!this.state.backendAvailable) return;
        
        try {
            await this.loadFromBackend();
            this.updateLastUpdateTime();
        } catch (error) {
            console.log("Sync failed:", error.message);
        }
    }

    async updateStudentsToBackend(count) {
        if (!this.state.backendAvailable) {
            this.applyAutomationRules();
            this.updateEnergyStats();
            return;
        }
        
        try {
            const response = await fetch(`http://localhost:4567/api/classroom/${this.state.classroomId}/students`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ students: count })
            });
            
            const data = await response.json();
            if (data.success) {
                this.applyAutomationRules();
                await this.loadEnergyStats();
            }
        } catch (error) {
            console.log("Failed to update students:", error);
            this.state.backendAvailable = false;
            this.applyAutomationRules();
        }
    }

    async toggleAppliance(appliance, status, isManual = false) {
        this.state.appliances[appliance].status = status;
        
        this.updateApplianceVisual(appliance, status);
        this.updateStatusIndicators(appliance, status);
        this.updateEnergyStats();
        this.updateLastUpdateTime();
        
        if (isManual && this.state.backendAvailable) {
            try {
                await fetch(`http://localhost:4567/api/appliance/${this.state.appliances[appliance].id}/toggle`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ status: status })
                });
                await this.loadEnergyStats();
            } catch (error) {
                console.log("Failed to update appliance:", error);
            }
        }
        
        this.addLog(`${this.getApplianceName(appliance)} ${isManual ? 'manually' : 'automatically'} turned ${status ? 'ON' : 'OFF'}`);
    }

    async loadEnergyStats() {
        if (!this.state.backendAvailable) return;
        
        try {
            const response = await fetch(`http://localhost:4567/api/classroom/${this.state.classroomId}/savings`);
            if (response.ok) {
                const data = await response.json();
                if (data) {
                    this.elements.savings.textContent = `$${data.costSaved?.toFixed(2) || '0.00'}`;
                    this.elements.energySaved.textContent = `${data.energySaved?.toFixed(1) || '0.0'} kWh`;
                    this.elements.co2Saved.textContent = `${data.co2Saved?.toFixed(1) || '0.0'} kg CO₂ Reduced`;
                    
                    // Update power progress
                    const maxPower = data.maxPower || 1850;
                    const currentPower = data.currentPower || 0;
                    const percentage = Math.round((currentPower / maxPower) * 100);
                    this.elements.powerProgress.style.width = `${percentage}%`;
                    const progressLabel = this.elements.powerProgress.parentElement.nextElementSibling;
                    if (progressLabel) {
                        progressLabel.textContent = `${percentage}% of capacity`;
                    }
                }
            }
        } catch (error) {
            console.log("Failed to load energy stats:", error);
        }
    }

    updateStudentDisplay() {
        this.elements.studentCount.textContent = this.state.students;
        this.elements.totalStudents.textContent = this.state.students;
        this.elements.boardStudents.textContent = this.state.students;
        this.elements.footerStudents.textContent = this.state.students;
        this.elements.studentSlider.value = this.state.students;
        
        this.elements.desksArea.innerHTML = '';
        
        if (this.state.students === 0) {
            this.elements.emptyMessage.style.display = 'block';
        } else {
            this.elements.emptyMessage.style.display = 'none';
            
            for (let i = 0; i < this.state.students && i < 30; i++) {
                const desk = document.createElement('div');
                desk.className = 'student-desk';
                desk.innerHTML = `
                    <div class="desk-icon"></div>
                    <div class="student-icon" style="animation-delay: ${i * 0.05}s">
                        <div class="student-head"></div>
                        <div class="student-body"></div>
                    </div>
                `;
                this.elements.desksArea.appendChild(desk);
            }
        }
    }

    applyAutomationRules() {
        if (this.state.mode !== "auto") return;
        
        const rules = {
            lights: this.state.students >= 1,
            fans: this.state.students >= 2,
            ac: this.state.students >= 5
        };
        
        Object.keys(rules).forEach(appliance => {
            if (this.state.appliances[appliance].auto && 
                this.state.appliances[appliance].status !== rules[appliance]) {
                this.toggleAppliance(appliance, rules[appliance], false);
            }
        });
    }

    updateApplianceVisual(appliance, status) {
        const elements = {
            lights: [this.elements.light1, this.elements.light2],
            fans: [this.elements.fan1, this.elements.fan2],
            ac: [this.elements.acUnit]
        };
        
        elements[appliance]?.forEach(el => {
            if (el) {
                el.classList.toggle('on', status);
            }
        });
    }

    updateStatusIndicators(appliance, status) {
        const indicators = {
            lights: this.elements.lightIndicator,
            fans: this.elements.fanIndicator,
            ac: this.elements.acIndicator
        };
        
        const statusCards = {
            lights: this.elements.lightStatus,
            fans: this.elements.fanStatus,
            ac: this.elements.acStatus
        };
        
        const indicator = indicators[appliance];
        const statusCard = statusCards[appliance];
        
        if (indicator) {
            const icon = indicator.querySelector('i');
            const text = indicator.querySelector('span');
            icon.style.color = status ? '#2ecc71' : '#e74c3c';
            text.textContent = status ? 'ON' : 'OFF';
            text.style.color = status ? '#2ecc71' : '#e74c3c';
        }
        
        if (statusCard) {
            statusCard.classList.toggle('on', status);
            statusCard.classList.toggle('off', !status);
            statusCard.querySelector('.appliance-state').textContent = status ? 'ON' : 'OFF';
        }
    }

    updateToggleSwitch(appliance, status) {
        const toggles = {
            lights: this.elements.toggleLights,
            fans: this.elements.toggleFans,
            ac: this.elements.toggleAC
        };
        
        const toggle = toggles[appliance];
        if (toggle) {
            toggle.checked = status;
        }
    }

    updateEnergyStats() {
        let totalPower = 0;
        Object.values(this.state.appliances).forEach(appliance => {
            if (appliance.status) totalPower += appliance.power;
        });
        
        this.elements.totalPower.textContent = `${totalPower}W`;
        this.elements.currentPower.textContent = `${totalPower} W`;
    }

    updateLastUpdateTime() {
        const now = new Date();
        this.elements.lastUpdate.textContent = now.toLocaleTimeString([], { 
            hour: '2-digit', 
            minute: '2-digit' 
        });
    }

    async toggleMode() {
        this.state.mode = this.state.mode === "auto" ? "manual" : "auto";
        this.updateModeDisplay();
        
        if (this.state.backendAvailable) {
            try {
                await fetch(`http://localhost:4567/api/classroom/${this.state.classroomId}/mode`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ mode: this.state.mode })
                });
            } catch (error) {
                console.log("Failed to update mode:", error);
            }
        }
        
        this.addLog(`Switched to ${this.state.mode.toUpperCase()} mode`);
    }

    updateModeDisplay() {
        this.elements.energyMode.textContent = this.state.mode.charAt(0).toUpperCase() + this.state.mode.slice(1);
        this.elements.boardMode.textContent = this.state.mode.charAt(0).toUpperCase() + this.state.mode.slice(1);
        
        if (this.state.mode === "auto") {
            this.elements.autoMode.innerHTML = '<i class="fas fa-robot"></i> Auto Mode';
            this.elements.autoMode.classList.remove('btn-secondary');
            this.elements.autoMode.classList.add('btn-primary');
        } else {
            this.elements.autoMode.innerHTML = '<i class="fas fa-user"></i> Manual Mode';
            this.elements.autoMode.classList.remove('btn-primary');
            this.elements.autoMode.classList.add('btn-secondary');
        }
        
        [this.elements.lightRule, this.elements.fanRule, this.elements.acRule].forEach(card => {
            const status = card.querySelector('.rule-status');
            if (this.state.mode === "auto") {
                status.textContent = "Active";
                status.style.background = "#d4edda";
                status.style.color = "#155724";
            } else {
                status.textContent = "Manual";
                status.style.background = "#fff3cd";
                status.style.color = "#856404";
            }
        });
    }

    addLog(message) {
        const time = new Date().toLocaleTimeString([], { 
            hour: '2-digit', 
            minute: '2-digit',
            second: '2-digit' 
        });
        
        const logEntry = document.createElement('div');
        logEntry.className = 'log-entry';
        logEntry.innerHTML = `
            <div class="log-time">${time}</div>
            <div class="log-message">${message}</div>
        `;
        
        this.elements.logContainer.prepend(logEntry);
        
        while (this.elements.logContainer.children.length > 10) {
            this.elements.logContainer.removeChild(this.elements.logContainer.lastChild);
        }
    }

    updateActivityLog(logs) {
        this.elements.logContainer.innerHTML = '';
        
        logs.forEach(log => {
            const logEntry = document.createElement('div');
            logEntry.className = 'log-entry';
            logEntry.innerHTML = `
                <div class="log-time">${log.split(' - ')[0]?.substring(11, 19) || '00:00:00'}</div>
                <div class="log-message">${log.split(' - ')[1] || log}</div>
            `;
            this.elements.logContainer.appendChild(logEntry);
        });
    }

    startUptimeCounter() {
        const start = new Date();
        setInterval(() => {
            const now = new Date();
            const diff = now - start;
            const hours = Math.floor(diff / 3600000);
            const minutes = Math.floor((diff % 3600000) / 60000);
            const seconds = Math.floor((diff % 60000) / 1000);
            this.elements.uptime.textContent = 
                `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
        }, 1000);
    }

    getApplianceType(name) {
        const mapping = {
            'Main Lights': 'lights',
            'Ceiling Fans': 'fans',
            'Air Conditioner': 'ac'
        };
        return mapping[name];
    }

    getApplianceName(appliance) {
        return {
            lights: "Main Lights",
            fans: "Ceiling Fans",
            ac: "Air Conditioner"
        }[appliance];
    }

    async addStudent() {
        if (this.state.students < this.state.maxCapacity) {
            this.state.students++;
            this.updateStudentDisplay();
            await this.updateStudentsToBackend(this.state.students);
            this.addLog(`Student entered the classroom`);
        }
    }

    async removeStudent() {
        if (this.state.students > 0) {
            this.state.students--;
            this.updateStudentDisplay();
            await this.updateStudentsToBackend(this.state.students);
            this.addLog(`Student left the classroom`);
        }
    }

    async clearStudents() {
        if (this.state.students > 0) {
            this.state.students = 0;
            this.updateStudentDisplay();
            await this.updateStudentsToBackend(this.state.students);
            this.addLog(`Cleared all students from classroom`);
        }
    }

    clearLog() {
        this.elements.logContainer.innerHTML = `
            <div class="log-entry">
                <div class="log-time">${new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit', second:'2-digit'})}</div>
                <div class="log-message">Activity log cleared</div>
            </div>
        `;
    }
}

// Initialize application
document.addEventListener('DOMContentLoaded', () => {
    const classroom = new SmartClassroom();
    window.classroom = classroom;
    
    // Add initial log
    setTimeout(() => {
        classroom.addLog("System initialized. Welcome to Smart Classroom!");
        classroom.addLog("Automation rules: Lights(≥1), Fans(≥2), AC(≥5)");
    }, 1000);
    
    // Keyboard shortcuts
    document.addEventListener('keydown', (e) => {
        switch(e.key) {
            case '+':
            case '=':
                if (e.shiftKey || e.key === '+') {
                    classroom.addStudent();
                    e.preventDefault();
                }
                break;
            case '-':
                classroom.removeStudent();
                e.preventDefault();
                break;
            case 'a':
            case 'A':
                if (e.ctrlKey) {
                    classroom.toggleMode();
                    e.preventDefault();
                }
                break;
            case 'l':
            case 'L':
                if (e.ctrlKey) {
                    classroom.clearLog();
                    e.preventDefault();
                }
                break;
            case 'c':
            case 'C':
                if (e.ctrlKey) {
                    classroom.clearStudents();
                    e.preventDefault();
                }
                break;
        }
    });
});