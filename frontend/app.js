const GATEWAY_URL = 'http://localhost:8080';

// Global State
let currentUser = null;
let currentToken = null;
let currentRole = null;

let currentPage = 0;
const pageSize = 6;
let currentQuery = '';
let currentCategory = '';
let currentRating = '';
let currentAppDetailsId = null;

// Initialization
document.addEventListener('DOMContentLoaded', () => {
    // Check session storage for token
    const savedToken = sessionStorage.getItem('token');
    const savedRole = sessionStorage.getItem('role');
    
    if (savedToken && savedRole) {
        currentToken = savedToken;
        currentRole = savedRole;
        loadProfileAndEnter();
    } else {
        showAuthScreen();
    }
});

// Auth Tab Switches
function switchAuthTab(tab) {
    const isRegister = (tab === 'register');
    document.getElementById('tab-login').classList.toggle('active', !isRegister);
    document.getElementById('tab-register').classList.toggle('active', isRegister);
    
    document.getElementById('email-group').style.display = isRegister ? 'flex' : 'none';
    document.getElementById('auth-submit-btn').innerHTML = isRegister ? 'Create Account <i class="fa-solid fa-user-plus"></i>' : 'Sign In <i class="fa-solid fa-arrow-right-to-bracket"></i>';
    document.getElementById('auth-message').innerText = '';
}

// Handle login or register
async function handleAuthSubmit(event) {
    event.preventDefault();
    document.getElementById('auth-message').innerText = '';
    
    const username = document.getElementById('auth-username').value;
    const email = document.getElementById('auth-email').value;
    const password = document.getElementById('auth-password').value;
    const role = document.getElementById('auth-role').value;
    
    const isRegister = !document.getElementById('tab-login').classList.contains('active');
    
    showLoader();
    try {
        if (isRegister) {
            // Register flow
            const regEndpoint = role === 'OWNER' ? `${GATEWAY_URL}/api/owners/register` : `${GATEWAY_URL}/api/users/register`;
            const response = await fetch(regEndpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password, email })
            });
            
            if (!response.ok) {
                const err = await response.json();
                throw new Error(err.message || 'Registration failed.');
            }
            
            // Switch to login tab on success
            switchAuthTab('login');
            document.getElementById('auth-username').value = username;
            document.getElementById('auth-password').value = '';
            document.getElementById('auth-message').style.color = 'var(--success)';
            document.getElementById('auth-message').innerText = 'Registration successful! Please login.';
        } else {
            // Login flow
            const loginEndpoint = role === 'OWNER' ? `${GATEWAY_URL}/api/owners/login` : `${GATEWAY_URL}/api/users/login`;
            const response = await fetch(loginEndpoint, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });
            
            if (!response.ok) {
                throw new Error('Invalid username or password.');
            }
            
            const data = await response.json();
            currentToken = data.token;
            currentRole = data.role;
            
            sessionStorage.setItem('token', currentToken);
            sessionStorage.setItem('role', currentRole);
            
            loadProfileAndEnter();
        }
    } catch (e) {
        document.getElementById('auth-message').style.color = 'var(--danger)';
        document.getElementById('auth-message').innerText = e.message;
    } finally {
        hideLoader();
    }
}

// Fetch Profile and render correct panel
async function loadProfileAndEnter() {
    try {
        const profileEndpoint = currentRole === 'OWNER' ? `${GATEWAY_URL}/api/owners/profile` : `${GATEWAY_URL}/api/users/profile`;
        const response = await fetch(profileEndpoint, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        
        if (!response.ok) {
            throw new Error('Session expired');
        }
        
        currentUser = await response.json();
        
        // Render user metadata
        document.getElementById('user-display-name').innerText = currentUser.username;
        document.getElementById('user-display-email').innerText = currentUser.email;
        document.getElementById('avatar-letter').innerText = currentUser.username.charAt(0).toUpperCase();
        document.getElementById('user-role-badge').innerText = currentRole;
        
        // Show correct dashboard panel
        document.getElementById('auth-container').style.display = 'none';
        document.getElementById('dashboard-container').style.display = 'flex';
        
        if (currentRole === 'OWNER') {
            document.getElementById('panel-user').style.display = 'none';
            document.getElementById('panel-owner').style.display = 'block';
            loadOwnerApps();
        } else {
            document.getElementById('panel-user').style.display = 'block';
            document.getElementById('panel-owner').style.display = 'none';
            loadCatalogApps();
            loadHighlights();
        }
        
        refreshNotifications();
        
    } catch (e) {
        handleLogout();
    }
}

function showAuthScreen() {
    document.getElementById('auth-container').style.display = 'flex';
    document.getElementById('dashboard-container').style.display = 'none';
    currentUser = null;
    currentToken = null;
    currentRole = null;
}

function handleLogout() {
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('role');
    showAuthScreen();
}

// Toggle Dark Mode
function toggleTheme() {
    const html = document.documentElement;
    const currentTheme = html.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
    html.setAttribute('data-theme', newTheme);
}

// Refresh Notifications list
async function refreshNotifications() {
    if (!currentUser) return;
    try {
        const notifEndpoint = currentRole === 'OWNER' ? `${GATEWAY_URL}/api/owners/notifications` : `${GATEWAY_URL}/api/users/notifications`;
        const response = await fetch(notifEndpoint, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        
        if (!response.ok) return;
        const list = await response.json();
        
        document.getElementById('notif-count').innerText = list.length;
        const container = document.getElementById('notification-list');
        
        if (list.length === 0) {
            container.innerHTML = `<p class="empty-state">No new alerts.</p>`;
            return;
        }
        
        container.innerHTML = list.map(n => `
            <div class="notif-item">
                <p>${n.message}</p>
                <span class="notif-time">${formatDate(n.sentAt)}</span>
            </div>
        `).join('');
        
    } catch (e) {
        console.error("Could not fetch notifications", e);
    }
}

function toggleNotificationPanel() {
    const panel = document.getElementById('notification-panel');
    panel.style.display = panel.style.display === 'block' ? 'none' : 'block';
}

// Consumer App Catalog APIs
async function loadCatalogApps() {
    try {
        let endpoint = `${GATEWAY_URL}/api/users/apps?page=${currentPage}&size=${pageSize}`;
        
        if (currentQuery) {
            endpoint = `${GATEWAY_URL}/api/users/apps/search?name=${encodeURIComponent(currentQuery)}&page=${currentPage}&size=${pageSize}`;
        } else if (currentCategory) {
            endpoint = `${GATEWAY_URL}/api/users/apps/category/${encodeURIComponent(currentCategory)}?page=${currentPage}&size=${pageSize}`;
        } else if (currentRating) {
            endpoint = `${GATEWAY_URL}/api/users/apps/rating/${encodeURIComponent(currentRating)}?page=${currentPage}&size=${pageSize}`;
        }
        
        const response = await fetch(endpoint, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        
        if (!response.ok) return;
        const pageData = await response.json();
        
        const apps = pageData.content || [];
        const grid = document.getElementById('catalog-app-grid');
        
        if (apps.length === 0) {
            grid.innerHTML = `<div class="empty-state" style="grid-column: 1/-1;">No apps found matching criteria.</div>`;
            document.getElementById('prev-page-btn').disabled = true;
            document.getElementById('next-page-btn').disabled = true;
            return;
        }
        
        grid.innerHTML = apps.map(app => `
            <div class="app-card" onclick="viewAppDetails(${app.id})">
                <div class="app-card-header">
                    <div class="app-logo"><i class="fa-solid fa-cube"></i></div>
                    <div class="app-card-meta">
                        <h4>${app.name}</h4>
                        <span class="category-pill">${app.category}</span>
                    </div>
                </div>
                <p class="app-card-body">${app.description || 'No description provided.'}</p>
                <div class="app-card-footer">
                    <span class="app-card-rating">★ ${app.rating ? app.rating.toFixed(1) : '0.0'}</span>
                    <span class="app-card-downloads">${app.downloadCount || 0} installs</span>
                </div>
            </div>
        `).join('');
        
        document.getElementById('page-indicator').innerText = `Page ${currentPage + 1}`;
        document.getElementById('prev-page-btn').disabled = pageData.first;
        document.getElementById('next-page-btn').disabled = pageData.last;
        
    } catch (e) {
        console.error("Could not fetch apps", e);
    }
}

async function loadHighlights() {
    try {
        const [trendingRes, recentRes] = await Promise.all([
            fetch(`${GATEWAY_URL}/api/users/apps/trending`, { headers: { 'Authorization': `Bearer ${currentToken}` } }),
            fetch(`${GATEWAY_URL}/api/users/apps/recent`, { headers: { 'Authorization': `Bearer ${currentToken}` } })
        ]);
        
        if (trendingRes.ok) {
            const list = await trendingRes.json();
            document.getElementById('trending-list').innerHTML = list.map(app => `
                <div class="mini-app-item" onclick="viewAppDetails(${app.id})">
                    <div class="mini-app-left">
                        <div class="mini-app-logo"><i class="fa-solid fa-fire"></i></div>
                        <div>
                            <div class="mini-app-title">${app.name}</div>
                            <div class="mini-app-category">${app.category}</div>
                        </div>
                    </div>
                    <div class="mini-app-right">${app.downloadCount} installs</div>
                </div>
            `).join('') || '<p class="empty-state">No installs yet.</p>';
        }
        
        if (recentRes.ok) {
            const list = await recentRes.json();
            document.getElementById('recent-list').innerHTML = list.map(app => `
                <div class="mini-app-item" onclick="viewAppDetails(${app.id})">
                    <div class="mini-app-left">
                        <div class="mini-app-logo"><i class="fa-solid fa-upload"></i></div>
                        <div>
                            <div class="mini-app-title">${app.name}</div>
                            <div class="mini-app-category">${app.category}</div>
                        </div>
                    </div>
                    <div class="mini-app-right">v${app.version}</div>
                </div>
            `).join('') || '<p class="empty-state">No releases yet.</p>';
        }
    } catch (e) {
        console.error("Error highlighting", e);
    }
}

// Catalog Browsing Utilities
function changePage(direction) {
    currentPage += direction;
    loadCatalogApps();
}

function triggerSearch() {
    currentQuery = document.getElementById('app-search-input').value;
    currentCategory = '';
    currentRating = '';
    currentPage = 0;
    loadCatalogApps();
}

function handleSearchSuggestions() {
    const val = document.getElementById('app-search-input').value;
    if (val === '') {
        currentQuery = '';
        loadCatalogApps();
    }
}

function applyCategoryFilter() {
    currentCategory = document.getElementById('category-filter').value;
    currentQuery = '';
    currentRating = '';
    currentPage = 0;
    loadCatalogApps();
}

function applyRatingFilter() {
    currentRating = document.getElementById('rating-filter').value;
    currentQuery = '';
    currentCategory = '';
    currentPage = 0;
    loadCatalogApps();
}

// App Detail Modal Actions
async function viewAppDetails(appId) {
    currentAppDetailsId = appId;
    try {
        const endpoint = currentRole === 'OWNER' ? `${GATEWAY_URL}/api/owners/apps/${appId}` : `${GATEWAY_URL}/api/users/apps/${appId}`;
        const response = await fetch(endpoint, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) return;
        const app = await response.json();
        
        document.getElementById('modal-title').innerText = app.name;
        document.getElementById('modal-category').innerText = app.category;
        document.getElementById('modal-rating-val').innerText = app.rating ? app.rating.toFixed(1) : '0.0';
        document.getElementById('modal-rating-stars').innerText = getStarsString(app.rating);
        document.getElementById('modal-version').innerText = app.version;
        document.getElementById('modal-downloads').innerText = app.downloadCount || 0;
        document.getElementById('modal-desc-text').innerText = app.description || 'No description.';
        
        // Hide review form if OWNER, otherwise show
        document.getElementById('write-review-form').style.display = currentRole === 'USER' ? 'block' : 'none';
        
        // Render Download install button
        const footer = document.getElementById('modal-action-footer');
        if (currentRole === 'USER') {
            footer.innerHTML = `<button class="download-action-btn" onclick="triggerDownload(${app.id})"><i class="fa-solid fa-cloud-arrow-down"></i> Install Application</button>`;
        } else {
            footer.innerHTML = ``;
        }

        // Fetch reviews
        loadReviewsList(appId);
        
        document.getElementById('app-modal').style.display = 'flex';
        
    } catch (e) {
        console.error(e);
    }
}

function closeAppModal() {
    document.getElementById('app-modal').style.display = 'none';
}

async function triggerDownload(appId) {
    try {
        const response = await fetch(`${GATEWAY_URL}/api/users/apps/${appId}/download`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        
        if (!response.ok) throw new Error('Download failed');
        const updatedApp = await response.json();
        
        document.getElementById('modal-downloads').innerText = updatedApp.downloadCount;
        alert(`Successfully installed '${updatedApp.name}' v${updatedApp.version}!`);
        
        loadCatalogApps();
        loadHighlights();
        refreshNotifications();
        
    } catch (e) {
        alert(e.message);
    }
}

async function loadReviewsList(appId) {
    try {
        const endpoint = currentRole === 'OWNER' ? `${GATEWAY_URL}/api/owners/apps/${appId}/reviews` : `${GATEWAY_URL}/api/users/apps/${appId}/reviews`;
        const response = await fetch(endpoint, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) return;
        const reviews = await response.json();
        
        const container = document.getElementById('modal-reviews-list');
        if (reviews.length === 0) {
            container.innerHTML = `<p class="empty-state">No feedback reviews yet. Be the first to share your thoughts!</p>`;
            return;
        }
        
        container.innerHTML = reviews.map(r => `
            <div class="review-item">
                <div class="review-item-header">
                    <span class="review-user"><i class="fa-regular fa-circle-user"></i> ${r.username}</span>
                    <div>
                        <span class="review-stars">${getStarsString(r.rating)}</span>
                        ${currentRole === 'OWNER' ? `<button class="action-btn-sm btn-delete" style="margin-left:10px; padding: 2px 6px;" onclick="deleteReview(${r.id})"><i class="fa-regular fa-trash-can"></i></button>` : ''}
                    </div>
                </div>
                <p class="review-text">${r.comment}</p>
            </div>
        `).join('');
        
    } catch (e) {
        console.error(e);
    }
}

async function deleteReview(reviewId) {
    if (!confirm('Are you sure you want to delete this review?')) return;
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/reviews/${reviewId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) throw new Error('Failed to delete review.');
        
        loadReviewsList(currentAppDetailsId);
        alert('Review deleted successfully.');
    } catch (e) {
        alert(e.message);
    }
}

async function handleReviewSubmit(event) {
    event.preventDefault();
    const comment = document.getElementById('review-comment').value;
    
    let ratingVal = 5;
    const checkedStar = document.querySelector('input[name="review-rating"]:checked');
    if (checkedStar) {
        ratingVal = parseInt(checkedStar.value);
    }
    
    try {
        const response = await fetch(`${GATEWAY_URL}/api/users/apps/${currentAppDetailsId}/review`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${currentToken}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ rating: ratingVal, comment: comment })
        });
        
        if (!response.ok) throw new Error('Could not submit review');
        
        document.getElementById('review-comment').value = '';
        if (checkedStar) checkedStar.checked = false;
        
        // Refresh
        loadReviewsList(currentAppDetailsId);
        
        // Refresh stars in header modal
        const detailsResponse = await fetch(`${GATEWAY_URL}/api/users/apps/${currentAppDetailsId}`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (detailsResponse.ok) {
            const app = await detailsResponse.json();
            document.getElementById('modal-rating-val').innerText = app.rating ? app.rating.toFixed(1) : '0.0';
            document.getElementById('modal-rating-stars').innerText = getStarsString(app.rating);
        }
        
        loadCatalogApps();
        
    } catch (e) {
        alert(e.message);
    }
}

// Developer Portal actions (Owner role only)
async function loadOwnerApps() {
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/apps`, {
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) return;
        const apps = await response.json();
        
        const grid = document.getElementById('owner-app-grid');
        if (apps.length === 0) {
            grid.innerHTML = `<div class="empty-state" style="grid-column: 1/-1;">You have not published any applications yet. Click 'Register New App' above.</div>`;
            return;
        }
        
        grid.innerHTML = apps.map(app => `
            <div class="owner-app-card">
                <div class="app-card-header">
                    <div class="app-logo"><i class="fa-solid fa-cube"></i></div>
                    <div class="app-card-meta">
                        <h4>${app.name}</h4>
                        <span class="category-pill">${app.category}</span>
                    </div>
                </div>
                <div style="font-size: 0.82rem; margin: 10px 0; color: var(--text-muted);">
                    <p>Current Version: <strong>v${app.version}</strong></p>
                    <p>Downloads count: <strong>${app.downloadCount || 0}</strong></p>
                    <p>Current rating: <strong>★ ${app.rating ? app.rating.toFixed(1) : '0.0'}</strong></p>
                    <p>Visibility status: <span class="badge" style="background-color: ${app.visibility ? 'var(--success)' : 'var(--danger)'};">${app.visibility ? 'PUBLIC' : 'RESTRICTED'}</span></p>
                </div>
                <div class="owner-app-actions">
                    <button class="action-btn-sm btn-edit" onclick="openEditAppModal(${JSON.stringify(app).replace(/"/g, '&quot;')})"><i class="fa-regular fa-pen-to-square"></i> Edit Info</button>
                    <button class="action-btn-sm btn-announce" onclick="openAnnounceModal(${app.id})"><i class="fa-solid fa-bullhorn"></i> Push Update</button>
                    <button class="action-btn-sm btn-toggle-vis" onclick="toggleAppVisibility(${app.id}, ${app.visibility})"><i class="fa-regular fa-eye-slash"></i> Toggle View</button>
                    <button class="action-btn-sm btn-delete" onclick="deleteApp(${app.id})"><i class="fa-regular fa-trash-can"></i> Delete</button>
                    <button class="action-btn-sm btn-reviews" onclick="viewAppDetails(${app.id})"><i class="fa-regular fa-comments"></i> View Feedback</button>
                </div>
            </div>
        `).join('');
        
        loadGlobalReviews(apps);
        
    } catch (e) {
        console.error(e);
    }
}

// Dev Publish App Form modal togglers
function openAddAppModal() {
    document.getElementById('dev-app-id').value = '';
    document.getElementById('dev-app-name').value = '';
    document.getElementById('dev-app-category').value = 'Games';
    document.getElementById('dev-app-version').value = '1.0.0';
    document.getElementById('dev-app-desc').value = '';
    document.getElementById('dev-app-visibility').checked = true;
    
    document.getElementById('dev-modal-title').innerText = 'Publish Application';
    document.getElementById('dev-form-submit-btn').innerHTML = 'Publish <i class="fa-regular fa-paper-plane"></i>';
    
    document.getElementById('dev-app-modal').style.display = 'flex';
}

function openEditAppModal(app) {
    document.getElementById('dev-app-id').value = app.id;
    document.getElementById('dev-app-name').value = app.name;
    document.getElementById('dev-app-category').value = app.category;
    document.getElementById('dev-app-version').value = app.version;
    document.getElementById('dev-app-desc').value = app.description || '';
    document.getElementById('dev-app-visibility').checked = app.visibility;
    
    document.getElementById('dev-modal-title').innerText = 'Modify App details';
    document.getElementById('dev-form-submit-btn').innerHTML = 'Save Changes <i class="fa-regular fa-floppy-disk"></i>';
    
    document.getElementById('dev-app-modal').style.display = 'flex';
}

function closeDevAppModal() {
    document.getElementById('dev-app-modal').style.display = 'none';
}

async function handleDevAppSubmit(event) {
    event.preventDefault();
    const id = document.getElementById('dev-app-id').value;
    const name = document.getElementById('dev-app-name').value;
    const category = document.getElementById('dev-app-category').value;
    const version = document.getElementById('dev-app-version').value;
    const description = document.getElementById('dev-app-desc').value;
    const visibility = document.getElementById('dev-app-visibility').checked;
    
    const payload = { name, category, version, description, visibility };
    
    showLoader();
    try {
        let response;
        if (id) {
            // Edit info
            response = await fetch(`${GATEWAY_URL}/api/owners/apps/${id}`, {
                method: 'PUT',
                headers: {
                    'Authorization': `Bearer ${currentToken}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            });
        } else {
            // Create brand new
            response = await fetch(`${GATEWAY_URL}/api/owners/apps`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${currentToken}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            });
        }
        
        if (!response.ok) throw new Error('Operation failed.');
        
        closeDevAppModal();
        loadOwnerApps();
        refreshNotifications();
        
    } catch (e) {
        alert(e.message);
    } finally {
        hideLoader();
    }
}

async function toggleAppVisibility(appId, currentVisibility) {
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/apps/${appId}/visibility?visible=${!currentVisibility}`, {
            method: 'PUT',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) throw new Error('Visibility toggle failed.');
        loadOwnerApps();
    } catch (e) {
        alert(e.message);
    }
}

async function deleteApp(appId) {
    if (!confirm('Are you absolutely sure you want to delete this application? This is non-reversible.')) return;
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/apps/${appId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) throw new Error('Deletion failed.');
        loadOwnerApps();
    } catch (e) {
        alert(e.message);
    }
}

// Announcements Form triggers
function openAnnounceModal(appId) {
    document.getElementById('announce-app-id').value = appId;
    document.getElementById('announce-version').value = '';
    document.getElementById('announce-msg').value = '';
    document.getElementById('announce-modal').style.display = 'flex';
}

function closeAnnounceModal() {
    document.getElementById('announce-modal').style.display = 'none';
}

async function handleAnnounceSubmit(event) {
    event.preventDefault();
    const appId = document.getElementById('announce-app-id').value;
    const version = document.getElementById('announce-version').value;
    const message = document.getElementById('announce-msg').value;
    
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/apps/${appId}/announce`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${currentToken}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ version, message })
        });
        
        if (!response.ok) throw new Error('Broadcast failed.');
        closeAnnounceModal();
        alert('Announcement broadcasted successfully to all store users!');
        loadOwnerApps();
        refreshNotifications();
        
    } catch (e) {
        alert(e.message);
    }
}

// Helper Utilities
function getStarsString(rating) {
    if (!rating) return '☆☆☆☆☆';
    const activeStars = Math.round(rating);
    let str = '';
    for (let i = 0; i < 5; i++) {
        str += i < activeStars ? '★' : '☆';
    }
    return str;
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    try {
        const d = new Date(dateStr);
        return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } catch (e) {
        return dateStr;
    }
}

let loaderTimeout = null;
function showLoader() {
    const loader = document.getElementById('global-loader');
    if(loader) {
        if (loaderTimeout) clearTimeout(loaderTimeout);
        loader.style.display = 'flex';
    }
}

function hideLoader() {
    const loader = document.getElementById('global-loader');
    if(loader) {
        loaderTimeout = setTimeout(() => {
            loader.style.display = 'none';
        }, 600); // 600ms delay to ensure loader is visible to user
    }
}

async function loadGlobalReviews(apps) {
    if (!apps || apps.length === 0) return;
    
    try {
        const allReviews = [];
        for (const app of apps) {
            const response = await fetch(`${GATEWAY_URL}/api/owners/apps/${app.id}/reviews`, {
                headers: { 'Authorization': `Bearer ${currentToken}` }
            });
            if (response.ok) {
                const appReviews = await response.json();
                appReviews.forEach(r => {
                    r.appName = app.name;
                    r.appId = app.id;
                    allReviews.push(r);
                });
            }
        }
        
        const container = document.getElementById('global-reviews-list');
        if (allReviews.length === 0) {
            container.innerHTML = `<p class="empty-state">No feedback available yet.</p>`;
            return;
        }
        
        container.innerHTML = allReviews.map(r => `
            <div class="review-item">
                <div class="review-item-header">
                    <span class="review-user"><i class="fa-regular fa-circle-user"></i> ${r.username} <span style="color:var(--text-muted); font-size: 0.75rem;">on ${r.appName}</span></span>
                    <div>
                        <span class="review-stars">${getStarsString(r.rating)}</span>
                        <button class="action-btn-sm btn-delete" style="margin-left:10px; padding: 2px 6px;" onclick="deleteGlobalReview(${r.id})"><i class="fa-regular fa-trash-can"></i></button>
                    </div>
                </div>
                <p class="review-text">${r.comment}</p>
            </div>
        `).join('');
        
    } catch (e) {
        console.error("Error loading global reviews", e);
    }
}

async function deleteGlobalReview(reviewId) {
    if (!confirm('Are you sure you want to delete this review?')) return;
    try {
        const response = await fetch(`${GATEWAY_URL}/api/owners/reviews/${reviewId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${currentToken}` }
        });
        if (!response.ok) throw new Error('Failed to delete review.');
        
        loadOwnerApps(); 
        alert('Review deleted successfully.');
    } catch (e) {
        alert(e.message);
    }
}
