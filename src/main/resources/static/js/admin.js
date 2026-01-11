/**
 * Mondial 2030 - Admin Dashboard JavaScript
 */

// ============================================
// API Configuration
// ============================================
const API_BASE = window.API_BASE || window.location.origin;
const API = {
    matches: `${API_BASE}/api/matches`,
    tickets: `${API_BASE}/api/tickets`,
    stades: `${API_BASE}/api/stades`,
    users: `${API_BASE}/api/users`
};

// ============================================
// State
// ============================================
let matches = [];
let tickets = [];
let users = [];
let stadiums = [];

// ============================================
// Initialization
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    checkAdminSession();
    initSidebar();
});

// ============================================
// Admin Authentication
// ============================================
function checkAdminSession() {
    const savedAdmin = localStorage.getItem('adminUser');
    if (!savedAdmin) {
        window.location.href = 'login.html';
        return;
    }
    loadAllData();
}

function adminLogout() {
    localStorage.removeItem('adminUser');
    showToast('Logged out successfully', 'success');
    setTimeout(() => window.location.href = 'login.html', 1000);
}

// ============================================
// Sidebar Navigation
// ============================================
function initSidebar() {
    const links = document.querySelectorAll('.sidebar-link');
    links.forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const section = link.dataset.section;
            showSection(section);
        });
    });
}

function showSection(sectionName) {
    // Update sidebar links
    document.querySelectorAll('.sidebar-link').forEach(link => {
        link.classList.remove('active');
        if (link.dataset.section === sectionName) {
            link.classList.add('active');
        }
    });

    // Show section
    document.querySelectorAll('.admin-section').forEach(section => {
        section.classList.remove('active');
    });
    const targetSection = document.getElementById(`${sectionName}-section`);
    if (targetSection) {
        targetSection.classList.add('active');
    }
}

// ============================================
// Load Data
// ============================================
async function loadAllData() {
    await Promise.all([
        loadMatches(),
        loadTickets(),
        loadUsers(),
        loadStadiums()
    ]);
    updateStats();
}

async function loadMatches() {
    try {
        const response = await fetch(API.matches);
        matches = await response.json();
        renderMatchesTable();
        populateMatchSelects();
    } catch (error) {
        console.error('Error loading matches:', error);
    }
}

async function loadTickets() {
    try {
        const response = await fetch(API.tickets);
        tickets = await response.json();
        renderTicketsTable();
    } catch (error) {
        console.error('Error loading tickets:', error);
    }
}

async function loadUsers() {
    try {
        const response = await fetch(API.users);
        users = await response.json();
        renderUsersTable();
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

async function loadStadiums() {
    try {
        const response = await fetch(API.stades);
        stadiums = await response.json();
        renderStadiumsGrid();
        populateStadiumSelect();
    } catch (error) {
        console.error('Error loading stadiums:', error);
    }
}

// ============================================
// Update Stats
// ============================================
function updateStats() {
    document.getElementById('statMatches').textContent = matches.length;
    document.getElementById('statTickets').textContent = tickets.length;
    document.getElementById('statUsers').textContent = users.length;
    document.getElementById('statStadiums').textContent = stadiums.length;
}

// ============================================
// Render Tables
// ============================================
function renderMatchesTable() {
    const tbody = document.getElementById('matchesTableBody');

    if (matches.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" style="text-align: center; color: var(--text-muted);">No matches yet. Click "Add Match" to create one.</td></tr>';
        return;
    }

    tbody.innerHTML = matches.map(match => {
        const date = match.dateHeure ? formatDate(match.dateHeure) : 'TBD';
        const stadium = match.stade ? match.stade.nom : 'TBD';
        const price = match.prixBase ? `€${match.prixBase}` : 'TBD';
        const status = match.statut || 'PREVU';
        const statusClass = status.toLowerCase().replace('_', '-');

        return `
            <tr>
                <td>${match.id}</td>
                <td><strong>${match.equipeDomicile}</strong></td>
                <td><strong>${match.equipeExterieur}</strong></td>
                <td>${date}</td>
                <td>${stadium}</td>
                <td>${price}</td>
                <td><span class="status-badge ${statusClass}">${status}</span></td>
                <td>
                    <div class="table-actions">
                        <button class="table-btn delete" onclick="deleteMatch(${match.id})" title="Delete">🗑️</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function renderTicketsTable() {
    const tbody = document.getElementById('ticketsTableBody');

    if (tickets.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted);">No tickets yet. Add matches first, then create tickets.</td></tr>';
        return;
    }

    tbody.innerHTML = tickets.map(ticket => {
        const matchInfo = ticket.match
            ? `${ticket.match.equipeDomicile} vs ${ticket.match.equipeExterieur}`
            : 'N/A';

        return `
            <tr>
                <td>${ticket.id}</td>
                <td>${matchInfo}</td>
                <td><strong>${ticket.category}</strong></td>
                <td>€${ticket.price}</td>
                <td>${ticket.availableQuantity}</td>
                <td>${ticket.totalQuantity}</td>
                <td>
                    <div class="table-actions">
                        <button class="table-btn delete" onclick="deleteTicket(${ticket.id})" title="Delete">🗑️</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function renderUsersTable() {
    const tbody = document.getElementById('usersTableBody');

    if (users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" style="text-align: center; color: var(--text-muted);">No registered users yet.</td></tr>';
        return;
    }

    tbody.innerHTML = users.map(user => {
        const created = user.createdAt ? formatDate(user.createdAt) : 'N/A';

        return `
            <tr>
                <td>${user.id}</td>
                <td><strong>${user.name}</strong></td>
                <td>${user.email}</td>
                <td>${user.phoneNumber || 'N/A'}</td>
                <td>${created}</td>
            </tr>
        `;
    }).join('');
}

function renderStadiumsGrid() {
    const grid = document.getElementById('adminStadiumsGrid');

    grid.innerHTML = stadiums.map(stadium => {
        const capacity = stadium.capaciteTotale
            ? stadium.capaciteTotale.toLocaleString()
            : 'N/A';

        return `
            <div class="card stadium-card">
                <div class="stadium-card-bg"></div>
                <div class="stadium-card-content">
                    <div class="stadium-name">${stadium.nom}</div>
                    <div class="stadium-location">
                        📍 ${stadium.ville}, ${stadium.pays}
                    </div>
                    <div class="stadium-capacity">
                        🏟️ Capacity: ${capacity}
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

// ============================================
// Populate Selects
// ============================================
function populateStadiumSelect() {
    const select = document.getElementById('matchStadium');
    select.innerHTML = '<option value="">Select Stadium</option>' +
        stadiums.map(s => `<option value="${s.id}">${s.nom} - ${s.ville} (${s.capaciteTotale ? s.capaciteTotale.toLocaleString() : 'N/A'} seats)</option>`).join('');
}

function populateMatchSelects() {
    const select = document.getElementById('ticketMatch');

    if (matches.length === 0) {
        select.innerHTML = '<option value="">No matches available</option>';
        return;
    }

    select.innerHTML = '<option value="">Select Match</option>' +
        matches.map(m => {
            const stadium = m.stade ? m.stade.nom : 'No stadium';
            return `<option value="${m.id}" data-stadium-id="${m.stade ? m.stade.id : ''}">${m.equipeDomicile} vs ${m.equipeExterieur} (${stadium})</option>`;
        }).join('');
}

// ============================================
// Update Seats Info when match is selected
// ============================================
function updateSeatsInfo() {
    const select = document.getElementById('ticketMatch');
    const matchId = select.value;
    const infoBox = document.getElementById('seatsInfoBox');
    const quantityHint = document.getElementById('quantityHint');

    if (!matchId) {
        infoBox.style.display = 'none';
        quantityHint.textContent = '';
        return;
    }

    const match = matches.find(m => m.id == matchId);
    if (!match || !match.stade) {
        infoBox.style.display = 'none';
        quantityHint.textContent = 'No stadium assigned to this match';
        return;
    }

    const stadium = stadiums.find(s => s.id === match.stade.id);
    const stadiumCapacity = stadium ? (stadium.capaciteTotale || 0) : 0;

    // Calculate already allocated tickets for this match
    const matchTickets = tickets.filter(t => t.match && t.match.id == matchId);
    const allocatedSeats = matchTickets.reduce((sum, t) => sum + (t.totalQuantity || 0), 0);
    const availableSeats = Math.max(0, stadiumCapacity - allocatedSeats);

    // Update info box
    document.getElementById('stadiumCapacity').textContent = stadiumCapacity.toLocaleString();
    document.getElementById('allocatedTickets').textContent = allocatedSeats.toLocaleString();
    document.getElementById('availableSeats').textContent = availableSeats.toLocaleString();

    // Update quantity hint
    if (availableSeats > 0) {
        quantityHint.textContent = `Max available: ${availableSeats.toLocaleString()} seats`;
        document.getElementById('ticketQuantity').max = availableSeats;
    } else {
        quantityHint.textContent = '⚠️ No seats available! Stadium is fully allocated.';
        quantityHint.style.color = 'var(--accent-red)';
    }

    infoBox.style.display = 'block';
}

// ============================================
// Modal Functions
// ============================================
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = '';
    }
}

function openAddMatchModal() {
    populateStadiumSelect();
    document.getElementById('addMatchForm').reset();
    openModal('addMatchModal');
}

function openAddTicketModal() {
    populateMatchSelects();
    document.getElementById('addTicketForm').reset();
    document.getElementById('seatsInfoBox').style.display = 'none';
    document.getElementById('quantityHint').textContent = '';

    if (matches.length === 0) {
        showToast('Please create a match first', 'error');
        return;
    }

    openModal('addTicketModal');
}

// Close modals on overlay click
document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
            overlay.classList.remove('active');
            document.body.style.overflow = '';
        }
    });
});

// ============================================
// CRUD Operations
// ============================================
async function handleAddMatch(event) {
    event.preventDefault();

    const home = document.getElementById('matchHome').value;
    const away = document.getElementById('matchAway').value;
    const dateTime = document.getElementById('matchDate').value;
    const stadiumId = document.getElementById('matchStadium').value;
    const price = document.getElementById('matchPrice').value;

    try {
        const formData = new URLSearchParams();
        formData.append('equipeDomicile', home);
        formData.append('equipeExterieur', away);
        formData.append('dateHeure', dateTime);
        if (stadiumId) formData.append('stadeId', stadiumId);
        formData.append('prixBase', price);

        const response = await fetch(`${API_BASE}/api/matches`, {
            method: 'POST',
            body: formData
        });

        if (response.ok) {
            closeModal('addMatchModal');
            showToast('Match created successfully!', 'success');
            await loadMatches();
            updateStats();
        } else {
            const error = await response.json();
            showToast(error.error || 'Failed to create match', 'error');
        }
    } catch (error) {
        showToast('Connection error. Please try again.', 'error');
    }
}

async function handleAddTicket(event) {
    event.preventDefault();

    const matchId = document.getElementById('ticketMatch').value;
    const category = document.getElementById('ticketCategory').value;
    const price = document.getElementById('ticketPrice').value;
    const quantity = parseInt(document.getElementById('ticketQuantity').value);

    // Validate against available seats
    const match = matches.find(m => m.id == matchId);
    if (match && match.stade) {
        const stadium = stadiums.find(s => s.id === match.stade.id);
        const stadiumCapacity = stadium ? (stadium.capaciteTotale || 0) : 0;
        const matchTickets = tickets.filter(t => t.match && t.match.id == matchId);
        const allocatedSeats = matchTickets.reduce((sum, t) => sum + (t.totalQuantity || 0), 0);
        const availableSeats = stadiumCapacity - allocatedSeats;

        if (quantity > availableSeats) {
            showToast(`Cannot allocate ${quantity} seats. Only ${availableSeats} available.`, 'error');
            return;
        }
    }

    try {
        const formData = new URLSearchParams();
        formData.append('matchId', matchId);
        formData.append('category', category);
        formData.append('price', price);
        formData.append('quantity', quantity);

        const response = await fetch(`${API_BASE}/api/tickets`, {
            method: 'POST',
            body: formData
        });

        if (response.ok) {
            closeModal('addTicketModal');
            showToast('Tickets created successfully!', 'success');
            await loadTickets();
            updateStats();
        } else {
            const error = await response.json();
            showToast(error.error || 'Failed to create tickets', 'error');
        }
    } catch (error) {
        showToast('Connection error. Please try again.', 'error');
    }
}

async function deleteMatch(id) {
    if (!confirm('Are you sure you want to delete this match? All associated tickets will also be deleted.')) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/api/matches/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            showToast('Match deleted successfully', 'success');
            await loadMatches();
            await loadTickets();
            updateStats();
        } else {
            showToast('Failed to delete match', 'error');
        }
    } catch (error) {
        showToast('Connection error', 'error');
    }
}

async function deleteTicket(id) {
    if (!confirm('Are you sure you want to delete this ticket allocation?')) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/api/tickets/${id}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            showToast('Ticket deleted successfully', 'success');
            await loadTickets();
            updateStats();
        } else {
            showToast('Failed to delete ticket', 'error');
        }
    } catch (error) {
        showToast('Connection error', 'error');
    }
}

// ============================================
// Utility Functions
// ============================================
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    toast.innerHTML = `
        <div class="toast-icon">${type === 'success' ? '✓' : '!'}</div>
        <div class="toast-message">${message}</div>
        <button class="toast-close" onclick="this.parentElement.remove()">×</button>
    `;

    container.appendChild(toast);

    setTimeout(() => {
        if (toast.parentElement) {
            toast.style.animation = 'slideInRight 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }
    }, 5000);
}
