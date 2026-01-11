/**
 * Mondial 2030 - Common JavaScript
 * Shared functionality across all pages
 */

// ============================================
// API Configuration
// ============================================
const API_BASE = window.API_BASE || window.location.origin;
const API = {
    matches: `${API_BASE}/api/matches`,
    tickets: `${API_BASE}/api/tickets`,
    stades: `${API_BASE}/api/stades`,
    users: `${API_BASE}/api/users`,
    login: `${API_BASE}/api/login`,
    register: `${API_BASE}/api/register`,
    purchase: `${API_BASE}/api/purchase`
};

// ============================================
// Country Flags
// ============================================
const countryFlags = {
    'Morocco': '🇲🇦',
    'Spain': '🇪🇸',
    'Portugal': '🇵🇹',
    'Brazil': '🇧🇷',
    'Argentina': '🇦🇷',
    'France': '🇫🇷',
    'Germany': '🇩🇪',
    'England': '🏴󠁧󠁢󠁥󠁮󠁧󠁿',
    'Italy': '🇮🇹',
    'Netherlands': '🇳🇱',
    'Belgium': '🇧🇪',
    'USA': '🇺🇸',
    'Mexico': '🇲🇽',
    'Japan': '🇯🇵',
    'South Korea': '🇰🇷',
    'Australia': '🇦🇺',
    'default': '🏳️'
};

function getFlag(country) {
    return countryFlags[country] || countryFlags['default'];
}

// ============================================
// API Functions
// ============================================
async function fetchAPI(url, options = {}) {
    try {
        const response = await fetch(url, options);
        return await response.json();
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ============================================
// User Session
// ============================================
function getCurrentUser() {
    const saved = localStorage.getItem('user');
    if (saved) {
        try {
            return JSON.parse(saved);
        } catch (e) {
            localStorage.removeItem('user');
        }
    }
    return null;
}

function logout() {
    localStorage.removeItem('user');
    showToast('You have been logged out', 'success');
    updateAuthUI();
}

function updateAuthUI() {
    const authDiv = document.getElementById('navAuth');
    const navLinks = document.getElementById('navLinks');
    if (!authDiv) return;

    const currentUser = getCurrentUser();

    // Handle My Tickets link in navigation
    if (navLinks) {
        let myTicketsLink = document.getElementById('myTicketsNav');

        if (currentUser) {
            // Add My Tickets link if not exists
            if (!myTicketsLink) {
                const li = document.createElement('li');
                li.id = 'myTicketsNav';
                li.innerHTML = '<a href="my-tickets.html">My Tickets</a>';
                navLinks.appendChild(li);
            }
        } else {
            // Remove My Tickets link if exists
            if (myTicketsLink) {
                myTicketsLink.remove();
            }
        }
    }

    // Update auth buttons
    if (currentUser) {
        authDiv.innerHTML = `
            <span style="color: var(--text-secondary); margin-right: 0.5rem;">
                👋 ${currentUser.name}
            </span>
            <button class="btn btn-secondary btn-sm" onclick="logout()">Logout</button>
        `;
    } else {
        authDiv.innerHTML = `
            <a href="login.html" class="btn btn-secondary">Login</a>
            <a href="login.html" class="btn btn-primary">Sign Up</a>
        `;
    }
}

// ============================================
// Navigation
// ============================================
function toggleNav() {
    const navLinks = document.getElementById('navLinks');
    navLinks.classList.toggle('active');
}

// Navbar scroll effect
document.addEventListener('scroll', () => {
    const navbar = document.getElementById('navbar');
    if (navbar) {
        if (window.scrollY > 50) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    }
});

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

// Close modal on overlay click
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal-overlay')) {
        e.target.classList.remove('active');
        document.body.style.overflow = '';
    }
});

// Close modal on Escape key
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal-overlay.active').forEach(modal => {
            modal.classList.remove('active');
        });
        document.body.style.overflow = '';
    }
});

// ============================================
// Toast Notifications
// ============================================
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

// ============================================
// Card Creators
// ============================================
function createMatchCard(match) {
    const homeFlag = getFlag(match.equipeDomicile);
    const awayFlag = getFlag(match.equipeExterieur);
    const date = match.dateHeure ? formatDate(match.dateHeure) : 'TBD';
    const stadium = match.stade ? match.stade.nom : 'TBD';
    const price = match.prixBase ? `€${match.prixBase}` : 'TBD';
    const status = match.statut || 'PREVU';

    const statusClass = status === 'EN_COURS' ? 'live' : status === 'TERMINE' ? 'completed' : 'upcoming';
    const statusText = status === 'EN_COURS' ? 'LIVE' : status === 'TERMINE' ? 'Completed' : 'Upcoming';

    return `
        <div class="card match-card">
            <div class="match-header">
                <div class="match-date">📅 ${date}</div>
                <span class="match-status ${statusClass}">${statusText}</span>
            </div>
            <div class="match-teams">
                <div class="team">
                    <div class="team-flag">${homeFlag}</div>
                    <div class="team-name">${match.equipeDomicile}</div>
                </div>
                <div class="match-vs">VS</div>
                <div class="team">
                    <div class="team-flag">${awayFlag}</div>
                    <div class="team-name">${match.equipeExterieur}</div>
                </div>
            </div>
            <div class="match-venue">
                🏟️ ${stadium}
            </div>
            <div class="match-footer">
                <div class="match-price">${price} <span>from</span></div>
                <a href="tickets.html" class="btn btn-primary btn-sm">
                    Get Tickets
                </a>
            </div>
        </div>
    `;
}

function createStadiumCard(stadium) {
    const flag = getFlag(stadium.pays);
    const capacity = stadium.capaciteTotale ? stadium.capaciteTotale.toLocaleString() : 'N/A';

    return `
        <div class="card stadium-card">
            <div class="stadium-card-bg"></div>
            <div class="stadium-card-content">
                <div class="stadium-name">${stadium.nom}</div>
                <div class="stadium-location">
                    ${flag} ${stadium.ville}, ${stadium.pays}
                </div>
                <div class="stadium-capacity">
                    🏟️ Capacity: ${capacity}
                </div>
            </div>
        </div>
    `;
}

// ============================================
// Utility Functions
// ============================================
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        weekday: 'short',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}
