/**
 * Mondial 2030 - World Cup Ticketing Application
 * Frontend JavaScript
 */

// ============================================
// API Configuration
// ============================================
const API_BASE = window.location.origin;
const API = {
    matches: `${API_BASE}/api/matches`,
    tickets: `${API_BASE}/api/tickets`,
    stades: `${API_BASE}/api/stades`,
    users: `${API_BASE}/api/users`,
    login: `${API_BASE}/api/auth/login`,
    register: `${API_BASE}/api/auth/register`,
    purchase: `${API_BASE}/api/tickets/purchase`
};

// ============================================
// State Management
// ============================================
let currentUser = null;
let matches = [];
let stadiums = [];
let tickets = [];

// ============================================
// Country Flag Emojis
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
// Initialization
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    initNavbar();
    loadAllData();
    checkSession();
    animateCounters();
});

function loadAllData() {
    loadStadiums();
    loadMatches();
    loadTickets();
}

// ============================================
// Navbar Functionality
// ============================================
function initNavbar() {
    const navbar = document.getElementById('navbar');

    // Scroll effect
    window.addEventListener('scroll', () => {
        if (window.scrollY > 50) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    });

    // Active link highlight
    const sections = document.querySelectorAll('section[id]');
    window.addEventListener('scroll', () => {
        const scrollY = window.pageYOffset;
        sections.forEach(section => {
            const sectionHeight = section.offsetHeight;
            const sectionTop = section.offsetTop - 100;
            const sectionId = section.getAttribute('id');
            const navLink = document.querySelector(`.nav-links a[href="#${sectionId}"]`);

            if (navLink && scrollY > sectionTop && scrollY <= sectionTop + sectionHeight) {
                document.querySelectorAll('.nav-links a').forEach(a => a.classList.remove('active'));
                navLink.classList.add('active');
            }
        });
    });
}

function toggleNav() {
    const navLinks = document.getElementById('navLinks');
    navLinks.classList.toggle('active');
}

function scrollToSection(sectionId) {
    const section = document.getElementById(sectionId);
    if (section) {
        section.scrollIntoView({ behavior: 'smooth' });
    }
}

// ============================================
// API Functions
// ============================================
async function fetchAPI(url, options = {}) {
    try {
        const response = await fetch(url, {
            ...options,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                ...options.headers
            }
        });
        return await response.json();
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ============================================
// Load Stadiums
// ============================================
async function loadStadiums() {
    const grid = document.getElementById('stadiumsGrid');

    try {
        const data = await fetchAPI(API.stades);
        stadiums = data;

        if (stadiums.length === 0) {
            grid.innerHTML = '<p style="text-align: center; color: var(--text-secondary);">No stadiums available</p>';
            return;
        }

        grid.innerHTML = stadiums.map(stadium => createStadiumCard(stadium)).join('');
        document.getElementById('stadiumCount').textContent = stadiums.length;
    } catch (error) {
        grid.innerHTML = '<p style="text-align: center; color: var(--accent-red);">Failed to load stadiums</p>';
    }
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
// Load Matches
// ============================================
async function loadMatches() {
    const grid = document.getElementById('matchesGrid');

    try {
        const data = await fetchAPI(API.matches);
        matches = data;

        if (matches.length === 0) {
            grid.innerHTML = `
                <div style="text-align: center; padding: 3rem; grid-column: 1/-1;">
                    <p style="color: var(--text-secondary); font-size: 1.2rem; margin-bottom: 1rem;">
                        No matches scheduled yet
                    </p>
                    <p style="color: var(--text-muted);">
                        Check back later for upcoming World Cup 2030 matches!
                    </p>
                </div>
            `;
            return;
        }

        grid.innerHTML = matches.map(match => createMatchCard(match)).join('');
        document.getElementById('matchCount').textContent = matches.length;
    } catch (error) {
        grid.innerHTML = '<p style="text-align: center; color: var(--accent-red);">Failed to load matches</p>';
    }
}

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
                <button class="btn btn-primary btn-sm" onclick="viewMatchTickets(${match.id})">
                    Get Tickets
                </button>
            </div>
        </div>
    `;
}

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

// ============================================
// Load Tickets
// ============================================
async function loadTickets() {
    const grid = document.getElementById('ticketsGrid');

    try {
        const data = await fetchAPI(API.tickets);
        tickets = data;

        if (tickets.length === 0) {
            grid.innerHTML = `
                <div style="text-align: center; padding: 3rem; grid-column: 1/-1;">
                    <p style="color: var(--text-secondary); font-size: 1.2rem; margin-bottom: 1rem;">
                        No tickets available yet
                    </p>
                    <p style="color: var(--text-muted);">
                        Tickets will be available once matches are scheduled
                    </p>
                </div>
            `;
            return;
        }

        grid.innerHTML = tickets.map(ticket => createTicketCard(ticket)).join('');
    } catch (error) {
        grid.innerHTML = '<p style="text-align: center; color: var(--accent-red);">Failed to load tickets</p>';
    }
}

function createTicketCard(ticket) {
    const categoryClass = ticket.category.toLowerCase().includes('vip') ? 'vip' :
        ticket.category.toLowerCase().includes('premium') ? 'premium' : '';
    const available = ticket.availableQuantity || 0;
    const availableClass = available < 10 ? 'low' : '';
    const matchInfo = ticket.match ? `${ticket.match.equipeDomicile} vs ${ticket.match.equipeExterieur}` : 'Match TBD';

    return `
        <div class="ticket-card">
            <div class="ticket-category ${categoryClass}">${ticket.category}</div>
            <div class="ticket-body">
                <div class="ticket-price">€${ticket.price} <span>per ticket</span></div>
                <div class="ticket-info">
                    <div>🎮 ${matchInfo}</div>
                    <div class="ticket-available ${availableClass}">
                        🎫 ${available} tickets available
                    </div>
                </div>
                <button class="btn btn-primary" style="width: 100%;" 
                        onclick="openPurchaseModal(${ticket.id})"
                        ${available === 0 ? 'disabled' : ''}>
                    ${available === 0 ? 'Sold Out' : 'Buy Now'}
                </button>
            </div>
        </div>
    `;
}

// ============================================
// View Match Tickets
// ============================================
async function viewMatchTickets(matchId) {
    try {
        const response = await fetchAPI(`${API.matches}/${matchId}/tickets`);
        if (response.length === 0) {
            showToast('No tickets available for this match yet', 'error');
            return;
        }

        // Scroll to tickets section
        scrollToSection('tickets');

        // Filter tickets for this match
        const grid = document.getElementById('ticketsGrid');
        grid.innerHTML = response.map(ticket => createTicketCard(ticket)).join('');

        showToast('Showing tickets for selected match', 'success');
    } catch (error) {
        showToast('Failed to load match tickets', 'error');
    }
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

function switchModal(fromId, toId) {
    closeModal(fromId);
    setTimeout(() => openModal(toId), 300);
}

// Close modal on overlay click
document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
            overlay.classList.remove('active');
            document.body.style.overflow = '';
        }
    });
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
// Purchase Modal
// ============================================
function openPurchaseModal(ticketId) {
    if (!currentUser) {
        showToast('Please login to purchase tickets', 'error');
        openModal('loginModal');
        return;
    }

    const ticket = tickets.find(t => t.id === ticketId);
    if (!ticket) {
        showToast('Ticket not found', 'error');
        return;
    }

    const matchInfo = ticket.match ? `${ticket.match.equipeDomicile} vs ${ticket.match.equipeExterieur}` : 'Match';

    const modalBody = document.getElementById('purchaseModalBody');
    modalBody.innerHTML = `
        <div style="margin-bottom: 1.5rem;">
            <h4 style="margin-bottom: 0.5rem;">${ticket.category} Ticket</h4>
            <p style="color: var(--text-secondary);">${matchInfo}</p>
        </div>
        
        <div style="background: var(--bg-glass); padding: 1rem; border-radius: var(--radius-md); margin-bottom: 1.5rem;">
            <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                <span>Price per ticket</span>
                <span style="color: var(--accent-gold);">€${ticket.price}</span>
            </div>
            <div style="display: flex; justify-content: space-between;">
                <span>Available</span>
                <span>${ticket.availableQuantity} tickets</span>
            </div>
        </div>
        
        <form onsubmit="handlePurchase(event, ${ticket.id}, ${ticket.price})">
            <div class="form-group">
                <label class="form-label" for="purchaseQuantity">Quantity</label>
                <input type="number" id="purchaseQuantity" class="form-input" 
                       min="1" max="${ticket.availableQuantity}" value="1" required
                       onchange="updateTotal(${ticket.price})">
            </div>
            
            <div style="background: linear-gradient(135deg, var(--primary), var(--primary-dark)); 
                        padding: 1rem; border-radius: var(--radius-md); margin-bottom: 1rem; text-align: center;">
                <div style="font-size: 0.9rem; color: rgba(0,0,0,0.7);">Total Amount</div>
                <div style="font-size: 1.75rem; font-weight: 800; color: var(--bg-dark);" id="purchaseTotal">
                    €${ticket.price}
                </div>
            </div>
            
            <button type="submit" class="btn btn-gold" style="width: 100%;">
                🎫 Confirm Purchase
            </button>
        </form>
    `;

    openModal('purchaseModal');
}

function updateTotal(price) {
    const quantity = parseInt(document.getElementById('purchaseQuantity').value) || 1;
    const total = (price * quantity).toFixed(2);
    document.getElementById('purchaseTotal').textContent = `€${total}`;
}

// ============================================
// Authentication Handlers
// ============================================
async function handleLogin(event) {
    event.preventDefault();

    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const formData = new URLSearchParams();
        formData.append('email', email);
        formData.append('password', password);

        const response = await fetch(API.login, {
            method: 'POST',
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            currentUser = data.data;
            localStorage.setItem('user', JSON.stringify(currentUser));
            updateAuthUI();
            closeModal('loginModal');
            showToast(`Welcome back, ${currentUser.name}!`, 'success');
        } else {
            showToast(data.error || 'Login failed', 'error');
        }
    } catch (error) {
        showToast('Connection error. Please try again.', 'error');
    }
}

async function handleRegister(event) {
    event.preventDefault();

    const name = document.getElementById('registerName').value;
    const email = document.getElementById('registerEmail').value;
    const phoneNumber = document.getElementById('registerPhone').value;
    const password = document.getElementById('registerPassword').value;

    try {
        const formData = new URLSearchParams();
        formData.append('name', name);
        formData.append('email', email);
        formData.append('phoneNumber', phoneNumber);
        formData.append('password', password);

        const response = await fetch(API.register, {
            method: 'POST',
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            currentUser = data.data;
            localStorage.setItem('user', JSON.stringify(currentUser));
            updateAuthUI();
            closeModal('registerModal');
            showToast(`Welcome, ${currentUser.name}!`, 'success');
        } else {
            showToast(data.error || 'Registration failed', 'error');
        }
    } catch (error) {
        showToast('Connection error. Please try again.', 'error');
    }
}

async function handlePurchase(event, ticketId, price) {
    event.preventDefault();

    const quantity = parseInt(document.getElementById('purchaseQuantity').value);

    try {
        const formData = new URLSearchParams();
        formData.append('userId', currentUser.id);
        formData.append('ticketId', ticketId);
        formData.append('quantity', quantity);

        const response = await fetch(API.purchase, {
            method: 'POST',
            body: formData
        });

        const data = await response.json();

        if (data.success) {
            closeModal('purchaseModal');
            showToast('Purchase successful! Check your email for tickets.', 'success');
            loadTickets(); // Refresh tickets
        } else {
            showToast(data.error || 'Purchase failed', 'error');
        }
    } catch (error) {
        showToast('Connection error. Please try again.', 'error');
    }
}

function logout() {
    currentUser = null;
    localStorage.removeItem('user');
    updateAuthUI();
    showToast('You have been logged out', 'success');
}

function checkSession() {
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
        try {
            currentUser = JSON.parse(savedUser);
            updateAuthUI();
        } catch (e) {
            localStorage.removeItem('user');
        }
    }
}

function updateAuthUI() {
    const authDiv = document.getElementById('navAuth');

    if (currentUser) {
        authDiv.innerHTML = `
            <span style="color: var(--text-secondary); margin-right: 0.5rem;">
                👋 ${currentUser.name}
            </span>
            <button class="btn btn-secondary btn-sm" onclick="logout()">Logout</button>
        `;
    } else {
        authDiv.innerHTML = `
            <button class="btn btn-secondary" onclick="openModal('loginModal')">Login</button>
            <button class="btn btn-primary" onclick="openModal('registerModal')">Sign Up</button>
        `;
    }
}

// ============================================
// Toast Notifications
// ============================================
function showToast(message, type = 'success') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    toast.innerHTML = `
        <div class="toast-icon">${type === 'success' ? '✓' : '!'}</div>
        <div class="toast-message">${message}</div>
        <button class="toast-close" onclick="this.parentElement.remove()">×</button>
    `;

    container.appendChild(toast);

    // Auto remove after 5 seconds
    setTimeout(() => {
        if (toast.parentElement) {
            toast.style.animation = 'slideInRight 0.3s ease reverse';
            setTimeout(() => toast.remove(), 300);
        }
    }, 5000);
}

// ============================================
// Animate Counters
// ============================================
function animateCounters() {
    const counters = document.querySelectorAll('.stat-number');

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const target = parseInt(entry.target.textContent);
                animateValue(entry.target, 0, target, 2000);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.5 });

    counters.forEach(counter => observer.observe(counter));
}

function animateValue(element, start, end, duration) {
    const range = end - start;
    const startTime = performance.now();

    function update(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);

        // Easing function
        const easeOut = 1 - Math.pow(1 - progress, 3);
        const current = Math.floor(start + range * easeOut);

        element.textContent = current;

        if (progress < 1) {
            requestAnimationFrame(update);
        }
    }

    requestAnimationFrame(update);
}

// ============================================
// Utility Functions
// ============================================
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}
