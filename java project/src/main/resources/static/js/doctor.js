const API_URL = window.location.origin;
let token = localStorage.getItem('token');
let medicationCount = 0;

if (!token) {
    window.location.href = '/staff-login.html';
}

document.getElementById('welcomeText').textContent = `Welcome, Dr. ${localStorage.getItem('name')}`;

loadAppointments();

function getHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
}

function logout() {
    localStorage.clear();
    window.location.href = '/index.html';
}

async function loadAppointments() {
    try {
        const response = await fetch(`${API_URL}/api/doctor/appointments`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const appointments = await response.json();
            displayAppointments(appointments);
        }
    } catch (error) {
        showAlert('Error loading appointments', 'error');
    }
}

function displayAppointments(appointments) {
    const tbody = document.getElementById('appointmentsTableBody');

    if (appointments.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">No appointments found</td></tr>';
        return;
    }

    tbody.innerHTML = appointments.map(apt => `
        <tr>
            <td>${apt.patient.name}</td>
            <td>${apt.appointmentDate}</td>
            <td>${apt.appointmentTime}</td>
            <td>${apt.description || 'N/A'}</td>
            <td><span class="badge badge-${apt.status.toLowerCase()}">${apt.status}</span></td>
            <td>
                <div class="flex gap-1">
                    <button onclick="showPrescriptionModal(${apt.patient.id})" class="btn btn-success" style="padding: 0.5rem 1rem;">Prescription</button>
                    <button onclick="showLabTestModal(${apt.patient.id})" class="btn btn-primary" style="padding: 0.5rem  1rem;">Lab Test</button>
                    ${apt.status !== 'COMPLETED' ?
            `<button onclick="completeAppointment(${apt.id})" class="btn btn-outline" style="padding: 0.5rem 1rem;">Complete</button>` : ''}
                </div>
            </td>
        </tr>
    `).join('');
}

function showPrescriptionModal(patientId) {
    document.getElementById('prescPatientId').value = patientId;
    document.getElementById('medicationsContainer').innerHTML = '';
    medicationCount = 0;
    addMedicationField();
    document.getElementById('prescriptionModal').classList.add('active');
}

function showLabTestModal(patientId) {
    document.getElementById('labPatientId').value = patientId;
    document.getElementById('labTestModal').classList.add('active');
}

function addMedicationField() {
    medicationCount++;
    const container = document.getElementById('medicationsContainer');
    const medDiv = document.createElement('div');
    medDiv.className = 'glass-card mb-2';
    medDiv.innerHTML = `
        <h4 style="margin-bottom: 1rem;">Medication ${medicationCount}</h4>
        <div class="grid grid-2">
            <div class="input-group">
                <label>Medicine Name</label>
                <input type="text" class="input-field med-name" required>
            </div>
            <div class="input-group">
                <label>Dosage</label>
                <input type="text" class="input-field med-dosage" placeholder="e.g., 500mg" required>
            </div>
        </div>
        <div class="grid grid-2">
            <div class="input-group">
                <label>Frequency</label>
                <input type="text" class="input-field med-frequency" placeholder="e.g., Twice daily" required>
            </div>
            <div class="input-group">
                <label>Duration (days)</label>
                <input type="number" class="input-field med-duration" required>
            </div>
        </div>
    `;
    container.appendChild(medDiv);
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

document.getElementById('prescriptionForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const medications = [];
    document.querySelectorAll('#medicationsContainer .glass-card').forEach(div => {
        medications.push({
            name: div.querySelector('.med-name').value,
            dosage: div.querySelector('.med-dosage').value,
            frequency: div.querySelector('.med-frequency').value,
            duration: parseInt(div.querySelector('.med-duration').value)
        });
    });

    const prescData = {
        patientId: parseInt(document.getElementById('prescPatientId').value),
        notes: document.getElementById('prescNotes').value,
        medications: medications
    };

    try {
        const response = await fetch(`${API_URL}/api/doctor/prescriptions`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(prescData)
        });

        if (response.ok) {
            showAlert('Prescription added successfully', 'success');
            closeModal('prescriptionModal');
            document.getElementById('prescriptionForm').reset();
        } else {
            showAlert('Error adding prescription', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

document.getElementById('labTestForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const labData = {
        patientId: parseInt(document.getElementById('labPatientId').value),
        testName: document.getElementById('testName').value
    };

    try {
        const response = await fetch(`${API_URL}/api/doctor/lab-tests`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(labData)
        });

        if (response.ok) {
            showAlert('Lab test requested successfully', 'success');
            closeModal('labTestModal');
            document.getElementById('labTestForm').reset();
        } else {
            showAlert('Error requesting lab test', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

async function completeAppointment(id) {
    try {
        const response = await fetch(`${API_URL}/api/doctor/appointments/${id}/complete`, {
            method: 'PUT',
            headers: getHeaders()
        });

        if (response.ok) {
            showAlert('Appointment marked as completed', 'success');
            loadAppointments();
        } else {
            showAlert('Error completing appointment', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
}

function showAlert(message, type) {
    const container = document.getElementById('alert-container');
    container.innerHTML = `<div class="alert alert-${type}">${message}</div>`;
    setTimeout(() => {
        container.innerHTML = '';
    }, 5000);
}
