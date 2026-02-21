const API_URL = window.location.origin;
let token = localStorage.getItem('token');

if (!token) {
    window.location.href = '/staff-login.html';
}

document.getElementById('welcomeText').textContent = `Welcome, ${localStorage.getItem('name')}`;

loadTests();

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

async function loadTests() {
    try {
        const response = await fetch(`${API_URL}/api/lab/tests`, {
            headers: getHeaders()
        });

        if (response.ok) {
            const tests = await response.json();
            displayTests(tests);
        }
    } catch (error) {
        showAlert('Error loading tests', 'error');
    }
}

function displayTests(tests) {
    const tbody = document.getElementById('testsTableBody');

    if (tests.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">No test requests found</td></tr>';
        return;
    }

    tbody.innerHTML = tests.map(test => `
        <tr>
            <td>${test.patient.name}</td>
            <td>${test.testName}</td>
            <td>Dr. ${test.doctor.name}</td>
            <td>${test.requestDate}</td>
            <td><span class="badge badge-${test.status.toLowerCase()}">${test.status}</span></td>
            <td>
                <div class="flex gap-1">
                    ${test.status !== 'COMPLETED' ?
            `<button onclick="showResultsModal(${test.id})" class="btn btn-success" style="padding: 0.5rem 1rem;">Upload</button>` :
            `<button onclick="showBillModal(${test.id})" class="btn btn-warning" style="padding: 0.5rem 1rem;">Bill</button>`
        }
                </div>
            </td>
        </tr>
    `).join('');
}

function showResultsModal(testId) {
    document.getElementById('testId').value = testId;
    document.getElementById('resultsModal').classList.add('active');
}

function showBillModal(testId) {
    document.getElementById('billTestId').value = testId;
    document.getElementById('billModal').classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

document.getElementById('resultsForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const testId = document.getElementById('testId').value;
    const results = document.getElementById('results').value;
    const file = document.getElementById('resultFile').files[0];

    const formData = new FormData();
    formData.append('results', results);
    if (file) {
        formData.append('file', file);
    }

    try {
        const response = await fetch(`${API_URL}/api/lab/tests/${testId}/results`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });

        if (response.ok) {
            showAlert('Results uploaded successfully', 'success');
            closeModal('resultsModal');
            document.getElementById('resultsForm').reset();
            loadTests();
        } else {
            showAlert('Error uploading results', 'error');
        }
    } catch (error) {
        showAlert('Connection error', 'error');
    }
});

document.getElementById('billForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const testId = document.getElementById('billTestId').value;
    const billData = {
        amount: parseFloat(document.getElementById('billAmount').value),
        description: document.getElementById('billDescription').value
    };

    try {
        const response = await fetch(`${API_URL}/api/lab/tests/${testId}/bill`, {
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

function showAlert(message, type) {
    const container = document.getElementById('alert-container');
    container.innerHTML = `<div class="alert alert-${type}">${message}</div>`;
    setTimeout(() => {
        container.innerHTML = '';
    }, 5000);
}
