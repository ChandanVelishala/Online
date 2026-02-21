const API_URL = window.location.origin;
let token = localStorage.getItem('token');
let currentTab = 'doctors';

// Check authentication
if (!token) {
    window.location.href = '/staff-login.html';
}

// Set welcome text
document.getElementById('welcomeText').textContent = `Welcome, ${localStorage.getItem('name')}`;

// Load initial data
loadDoctors();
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

function showTab(tab) {
    currentTab = tab;
    document.getElementById('doctorsTab').classList.add('hidden');
    document.getElementById('appointmentsTab').classList.add('hidden');

    if (tab === 'doctors') {
        document.getElementById('doctorsTab').classList.remove('hidden');
        loadDoctors();
    } else {
        document.getElementById('appointmentsTab').classList.remove('hidden');
        loadAppointments();
    }
}

async function loadDoctors() {
    try {
        const response = await fetch(`${API_URL}/api/admin/doctors`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const doctors = await response.json();
            displayDoctors(doctors);
        }
    } catch (error) {
        showAlert('Error loading doctors', 'error');
    }
}

function displayDoctors(doctors) {
    const tbody = document.getElementById('doctorsTableBody');

    if (doctors.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center">No doctors found</td></tr>';
        return;
    }

    tbody.innerHTML = doctors.map(doctor => `
        <tr>
            <td>${doctor.name}</td>
            <td>${doctor.specialization}</td>
            <td>${doctor.phone}</td>
            <td>${doctor.user.email}</td>
            <td>
                <button onclick="deleteDoctor(${doctor.id})" class="btn btn-outline" style="padding: 0.5rem 1rem;">Delete</button>
            </td>
        </tr>
    `).join('');
}

async function loadAppointments() {
    try {
        const response = await fetch(`${API_URL}/api/admin/appointments`, {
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
            <td><span class="badge badge-${apt.status.toLowerCase()}">${apt.status}</span></td>
            <td>${apt.doctor ? apt.doctor.name : 'Not Assigned'}</td>
            <td>
                ${apt.status === 'PENDING' ?
            `<button onclick="showAssignModal(${apt.id})" class="btn btn-primary" style="padding: 0.5rem 1rem;">Assign</button>` :
            `<button onclick="showBillModal(${apt.id})" class="btn btn-warning" style="padding: 0.5rem 1rem;">Bill</button>`
        }
            </td>
        </tr>
    `).join('');
}

function showAddDoctorModal() {
    document.getElementById('addDoctorModal').classList.add('active');
}

async function showAssignModal(appointmentId) {
    document.getElementById('assignAppointmentId').value = appointmentId;

    // Load doctors into select
    try {
        const response = await fetch(`${API_URL}/api/admin/doctors`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const doctors = await response.json();
            const select = document.getElementById('assignDoctorSelect');
            select.innerHTML = '<option value="">Choose a doctor</option>' +
                doctors.map(doc => `<option value="${doc.id}">${doc.name} - ${doc.specialization}</option>`).join('');
        }
    } catch (error) {
        showAlert('Error loading doctors', 'error');
    }

    document.getElementById('assignDoctorModal').classList.add('active');
}

function showBillModal(appointmentId) {
    document.getElementById('billAppointmentId').value = appointmentId;
    document.getElementById('billModal').classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

document.getElementById('addDoctorForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = {
        username: document.getElementById('docUsername').value,
        password: document.getElementById('docPassword').value,
        email: document.getElementById('docEmail').value,
        role: 'DOCTOR',
        name: document.getElementById('docName').value,
        phone: document.getElementById('docPhone').value,
        specialization: document.getElementById('docSpecialization').value
    };

    try {
        const response = await fetch(`${API_URL}/api/admin/doctors`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(formData)
        });

        if (response.ok) {
            showAlert('Doctor added successfully', 'success');
            closeModal('addDoctorModal');
            document.getElementById('addDoctorForm').reset();
            loadDoctors();
        } else {
            showAlert('Error adding doctor', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

document.getElementById('assignDoctorForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const appointmentId = document.getElementById('assignAppointmentId').value;
    const doctorId = document.getElementById('assignDoctorSelect').value;

    try {
        const response = await fetch(`${API_URL}/api/admin/appointments/${appointmentId}/assign?doctorId=${doctorId}`, {
            method: 'POST',
            headers: getHeaders()
        });

        if (response.ok) {
            showAlert('Doctor assigned successfully', 'success');
            closeModal('assignDoctorModal');
            loadAppointments();
        } else {
            showAlert('Error assigning doctor', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

document.getElementById('billForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const appointmentId = document.getElementById('billAppointmentId').value;
    const billData = {
        amount: parseFloat(document.getElementById('billAmount').value),
        description: document.getElementById('billDescription').value
    };

    try {
        const response = await fetch(`${API_URL}/api/admin/appointments/${appointmentId}/bill`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(billData)
        });

        if (response.ok) {
            showAlert('Bill generated successfully', 'success');
            closeModal('billModal');
            document.getElementById('billForm').reset();
        } else {
            showAlert('Error generating bill', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

async function deleteDoctor(id) {
    if (!confirm('Are you sure you want to delete this doctor?')) return;

    try {
        const response = await fetch(`${API_URL}/api/admin/doctors/${id}`, {
            method: 'DELETE',
            headers: getHeaders()
        });

        if (response.ok) {
            showAlert('Doctor deleted successfully', 'success');
            loadDoctors();
        } else {
            showAlert('Error deleting doctor', 'error');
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
