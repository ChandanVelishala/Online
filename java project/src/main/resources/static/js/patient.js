const API_URL = window.location.origin;
let token = localStorage.getItem('token');
let currentTab = 'appointments';

if (!token) {
    window.location.href = '/patient-login.html';
}

document.getElementById('welcomeText').textContent = `Welcome, ${localStorage.getItem('name')}`;

// Load all data
loadAppointments();
loadPrescriptions();
loadMedications();
loadLabTests();
loadBills();
loadDoctors();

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
    const tabs = ['appointmentsTab', 'prescriptionsTab', 'medicationsTab', 'labTestsTab', 'billsTab'];
    tabs.forEach(t => document.getElementById(t).classList.add('hidden'));
    document.getElementById(tab + 'Tab').classList.remove('hidden');

    // Update button styles
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.className = 'btn btn-outline tab-btn';
    });
    event.target.className = 'btn btn-primary tab-btn';
}

async function loadDoctors() {
    try {
        const response = await fetch(`${API_URL}/api/patient/doctors`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const doctors = await response.json();
            const select = document.getElementById('doctorSelect');
            select.innerHTML = '<option value="">Choose a doctor</option>' +
                doctors.map(doc => `<option value="${doc.id}">${doc.name} - ${doc.specialization}</option>`).join('');
        }
    } catch (error) {
        console.error('Error loading doctors');
    }
}

async function loadAppointments() {
    try {
        const response = await fetch(`${API_URL}/api/patient/appointments`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const appointments = await response.json();
            document.getElementById('appointmentCount').textContent = appointments.length;
            displayAppointments(appointments);
        }
    } catch (error) {
        showAlert('Error loading appointments', 'error');
    }
}

function displayAppointments(appointments) {
    const tbody = document.getElementById('appointmentsTableBody');

    if (appointments.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center">No appointments found</td></tr>';
        return;
    }

    tbody.innerHTML = appointments.map(apt => `
        <tr>
            <td>${apt.doctor ? 'Dr. ' + apt.doctor.name : 'Not Assigned'}</td>
            <td>${apt.doctor ? apt.doctor.specialization : 'N/A'}</td>
            <td>${apt.appointmentDate}</td>
            <td>${apt.appointmentTime}</td>
            <td><span class="badge badge-${apt.status.toLowerCase()}">${apt.status}</span></td>
        </tr>
    `).join('');
}

async function loadPrescriptions() {
    try {
        const response = await fetch(`${API_URL}/api/patient/prescriptions`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const prescriptions = await response.json();
            document.getElementById('prescriptionCount').textContent = prescriptions.length;
            displayPrescriptions(prescriptions);
        }
    } catch (error) {
        showAlert('Error loading prescriptions', 'error');
    }
}

function displayPrescriptions(prescriptions) {
    const container = document.getElementById('prescriptionsContainer');

    if (prescriptions.length === 0) {
        container.innerHTML = '<p class="text-center" style="color: var(--text-secondary);">No prescriptions found</p>';
        return;
    }

    container.innerHTML = prescriptions.map(presc => `
        <div class="glass-card mb-3">
            <div class="flex" style="justify-content: space-between; margin-bottom: 1rem;">
                <div>
                    <h3 style="font-size: 1.2rem; margin-bottom: 0.5rem;">Prescription by Dr. ${presc.doctor.name}</h3>
                    <p style="color: var(--text-secondary); font-size: 0.9rem;">${presc.prescriptionDate}</p>
                </div>
            </div>
            <p style="margin-bottom: 1rem;"><strong>Notes:</strong> ${presc.notes || 'N/A'}</p>
            <h4 style="margin-bottom: 0.5rem;">Medications:</h4>
            <ul style="list-style: none; padding: 0;">
                ${presc.medications.map(med => `
                    <li style="padding: 0.5rem; background: rgba(255,255,255,0.03); margin-bottom: 0.5rem; border-radius: 8px;">
                        <strong>${med.name}</strong> - ${med.dosage}, ${med.frequency}, for ${med.duration} days
                    </li>
                `).join('')}
            </ul>
        </div>
    `).join('');
}

async function loadMedications() {
    try {
        const response = await fetch(`${API_URL}/api/patient/medications`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const medications = await response.json();
            displayMedications(medications);
        }
    } catch (error) {
        showAlert('Error loading medications', 'error');
    }
}

function displayMedications(medications) {
    const tbody = document.getElementById('medicationsTableBody');

    if (medications.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">No medications found</td></tr>';
        return;
    }

    tbody.innerHTML = medications.map(med => `
        <tr>
            <td>${med.name}</td>
            <td>${med.dosage}</td>
            <td>${med.frequency}</td>
            <td>${med.duration} days</td>
        </tr>
    `).join('');
}

async function loadLabTests() {
    try {
        const response = await fetch(`${API_URL}/api/patient/lab-tests`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const tests = await response.json();
            document.getElementById('labTestCount').textContent = tests.length;
            displayLabTests(tests);
        }
    } catch (error) {
        showAlert('Error loading lab tests', 'error');
    }
}

function displayLabTests(tests) {
    const tbody = document.getElementById('labTestsTableBody');

    if (tests.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center">No lab tests found</td></tr>';
        return;
    }

    tbody.innerHTML = tests.map(test => `
        <tr>
            <td>${test.testName}</td>
            <td>Dr. ${test.doctor.name}</td>
            <td>${test.requestDate}</td>
            <td><span class="badge badge-${test.status.toLowerCase()}">${test.status}</span></td>
            <td>${test.status === 'COMPLETED' ? test.results : 'Pending'}</td>
        </tr>
    `).join('');
}

async function loadBills() {
    try {
        const response = await fetch(`${API_URL}/api/patient/bills`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const bills = await response.json();
            document.getElementById('billCount').textContent = bills.length;
            displayBills(bills);
        }
    } catch (error) {
        showAlert('Error loading bills', 'error');
    }
}

function displayBills(bills) {
    const tbody = document.getElementById('billsTableBody');

    if (bills.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center">No bills found</td></tr>';
        return;
    }

    tbody.innerHTML = bills.map(bill => `
        <tr>
            <td>${bill.billType}</td>
            <td>$${bill.amount}</td>
            <td>${bill.billDate}</td>
            <td><span class="badge badge-${bill.status.toLowerCase()}">${bill.status}</span></td>
            <td>
                <button onclick="downloadBill(${bill.id})" class="btn btn-primary" style="padding: 0.5rem 1rem;">
                    📥 Download PDF
                </button>
            </td>
        </tr>
    `).join('');
}

function showBookAppointmentModal() {
    document.getElementById('appointmentModal').classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

document.getElementById('appointmentForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const formData = {
        doctorId: parseInt(document.getElementById('doctorSelect').value),
        appointmentDate: document.getElementById('appointmentDate').value,
        appointmentTime: document.getElementById('appointmentTime').value,
        description: document.getElementById('appointmentDesc').value
    };

    try {
        const response = await fetch(`${API_URL}/api/patient/appointments`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(formData)
        });

        if (response.ok) {
            showAlert('Appointment booked successfully! Waiting for admin confirmation.', 'success');
            closeModal('appointmentModal');
            document.getElementById('appointmentForm').reset();
            loadAppointments();
        } else {
            showAlert('Error booking appointment', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

async function downloadBill(billId) {
    try {
        const response = await fetch(`${API_URL}/api/patient/bills/${billId}/pdf`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `bill_${billId}.pdf`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            a.remove();
            showAlert('Bill downloaded successfully', 'success');
        } else {
            showAlert('Error downloading bill', 'error');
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

// Set minimum date to today for appointment booking
const today = new Date().toISOString().split('T')[0];
document.getElementById('appointmentDate').setAttribute('min', today);
