
const token = localStorage.getItem("campuscareToken");
const role = localStorage.getItem("campuscareRole");

if (!token || role !== "ADMIN") {
    window.location.href = "login.html";
}

const headers = {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${token}`
};

// Display admin email
const adminEmail = document.getElementById("adminEmail");

if (adminEmail) {
    adminEmail.textContent =
        localStorage.getItem("campuscareEmail") || "Admin";
}

// Logout
window.logout = function () {
    localStorage.removeItem("campuscareToken");
    localStorage.removeItem("campuscareRole");
    localStorage.removeItem("campuscareEmail");
    localStorage.removeItem("campuscareName");

    window.location.href = "login.html";
};

// Dashboard statistics
async function loadDashboard() {
    try {
        const response = await fetch(`${API_URL}/admin/dashboard`, {
            headers
        });

        if (!response.ok) {
            throw new Error("Unable to load dashboard statistics.");
        }

        const data = await response.json();

        document.getElementById("totalGrievances").textContent =
            data.totalGrievances;

        document.getElementById("submittedGrievances").textContent =
            data.submitted;

        document.getElementById("progressGrievances").textContent =
            data.inProgress;

        document.getElementById("resolvedGrievances").textContent =
            data.resolved;

    } catch (error) {
        console.error(error);
    }
}

// Load analytics
async function loadAnalytics() {
    try {
        const response = await fetch(`${API_URL}/admin/analytics`, {
            headers
        });

        if (!response.ok) {
            throw new Error("Unable to load analytics.");
        }

        const data = await response.json();

        function displayStats(elementId, stats) {
            const container = document.getElementById(elementId);

            if (!container) return;

            container.replaceChildren();

            Object.entries(stats || {}).forEach(([name, count]) => {
                const item = document.createElement("p");

                item.textContent =
                    `${name.replaceAll("_", " ")}: ${count}`;

                container.appendChild(item);
            });
        }

        displayStats("categoryStats", data.categoryStats);
        displayStats("priorityStats", data.priorityStats);
        displayStats("statusStats", data.statusStats);

    } catch (error) {
        console.error(error);
    }
}

// Load officers
let officers = [];

async function loadOfficers() {
    const officerList = document.getElementById("officerList");

    if (!officerList) return;

    officerList.replaceChildren();

    try {
        const response = await fetch(`${API_URL}/admin/officers`, {
            headers
        });

        if (!response.ok) {
            throw new Error("Unable to load officers.");
        }

        officers = await response.json();

        if (officers.length === 0) {
            officerList.textContent = "No officers registered yet.";
            return;
        }

        officers.forEach(officer => {
            const card = document.createElement("div");
            card.className = "officer-card";

            const name = document.createElement("h3");
            name.textContent = officer.fullName;

            const email = document.createElement("p");
            email.textContent = officer.email;

            const roleText = document.createElement("p");
            roleText.textContent = `Role: ${officer.role}`;

            card.append(name, email, roleText);
            officerList.appendChild(card);
        });

    } catch (error) {
        officerList.textContent = error.message;
    }
}

// Load all grievances
async function loadGrievances() {
    const list = document.getElementById("adminGrievanceList");

    if (!list) return;

    list.replaceChildren();

    try {
        const response = await fetch(`${API_URL}/admin/grievances`, {
            headers
        });

        if (!response.ok) {
            throw new Error("Unable to load grievances.");
        }

        const grievances = await response.json();

        if (grievances.length === 0) {
            list.textContent = "No grievances have been submitted.";
            return;
        }

        grievances.forEach(g => {
            const card = document.createElement("div");
            card.className = "admin-grievance-card";

            const title = document.createElement("h3");
            title.textContent = g.subject;

            const number = document.createElement("p");
            number.textContent = `Grievance ID: ${g.grievanceNumber}`;

            const student = document.createElement("p");
            student.textContent =
                `Student: ${g.studentName} (${g.studentEmail})`;

            const category = document.createElement("p");
            category.textContent = `Category: ${g.category}`;

            const status = document.createElement("p");
            status.textContent = `Status: ${g.status}`;

            const priority = document.createElement("p");
            priority.textContent = `Priority: ${g.priority}`;

            const assigned = document.createElement("p");
            assigned.textContent =
                `Assigned Officer: ${g.assignedOfficer}`;

            const description = document.createElement("p");
            description.textContent =
                `Description: ${g.description}`;

            const actions = document.createElement("div");
            actions.className = "admin-actions";

            // Officer selection
            const officerSelect = document.createElement("select");

            const defaultOption = document.createElement("option");
            defaultOption.value = "";
            defaultOption.textContent = "Select Officer";

            officerSelect.appendChild(defaultOption);

            officers.forEach(officer => {
                const option = document.createElement("option");
                option.value = officer.email;
                option.textContent = officer.fullName;

                officerSelect.appendChild(option);
            });

            const assignButton = document.createElement("button");
            assignButton.textContent = "Assign Officer";

            assignButton.addEventListener("click", async () => {
                if (!officerSelect.value) {
                    alert("Please select an officer.");
                    return;
                }

                await assignOfficer(g.id, officerSelect.value);
            });

            // Priority selection
            const prioritySelect = document.createElement("select");

            ["LOW", "MEDIUM", "HIGH", "CRITICAL"].forEach(value => {
                const option = document.createElement("option");

                option.value = value;
                option.textContent = value;

                if (value === g.priority) {
                    option.selected = true;
                }

                prioritySelect.appendChild(option);
            });

            const priorityButton = document.createElement("button");
            priorityButton.textContent = "Update Priority";

            priorityButton.addEventListener("click", async () => {
                await updatePriority(g.id, prioritySelect.value);
            });

            actions.append(
                officerSelect,
                assignButton,
                prioritySelect,
                priorityButton
            );

            card.append(
                title,
                number,
                student,
                category,
                status,
                priority,
                assigned,
                description,
                actions
            );

            list.appendChild(card);
        });

    } catch (error) {
        list.textContent = error.message;
    }
}

// Assign grievance
async function assignOfficer(id, officerEmail) {
    try {
        const response = await fetch(
            `${API_URL}/admin/grievances/${id}/assign`,
            {
                method: "PUT",
                headers,
                body: JSON.stringify({ officerEmail })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Assignment failed.");
        }

        alert(data.message);

        await loadGrievances();
        await loadDashboard();
        await loadAnalytics();

    } catch (error) {
        alert(error.message);
    }
}

// Update priority
async function updatePriority(id, priority) {
    try {
        const response = await fetch(
            `${API_URL}/admin/grievances/${id}/priority`,
            {
                method: "PUT",
                headers,
                body: JSON.stringify({ priority })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Priority update failed.");
        }

        alert(data.message);

        await loadGrievances();
        await loadDashboard();
        await loadAnalytics();

    } catch (error) {
        alert(error.message);
    }
}

// Create officer account
const officerForm = document.getElementById("officerForm");

if (officerForm) {
    officerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const message = document.getElementById("officerMessage");

        const officer = {
            fullName: document.getElementById("officerName").value.trim(),
            email: document.getElementById("officerEmail").value.trim(),
            password: document.getElementById("officerPassword").value
        };

        try {
            const response = await fetch(`${API_URL}/admin/officers`, {
                method: "POST",
                headers,
                body: JSON.stringify(officer)
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "Officer creation failed."
                );
            }

            message.textContent = data.message;
            message.style.color = "green";

            officerForm.reset();

            await loadOfficers();
            await loadGrievances();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// Initialize admin dashboard
async function initializeAdminDashboard() {
    await loadDashboard();
    await loadOfficers();
    await loadGrievances();
    await loadAnalytics();
}

initializeAdminDashboard();

async function loadEscalations() {
    const escalationList = document.getElementById("escalationList");
    const token = localStorage.getItem("campuscareToken");

    try {
        const response = await fetch(`${API_URL}/admin/escalations`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!response.ok) {
            throw new Error("Unable to load delayed grievances.");
        }

        const data = await response.json();

        escalationList.innerHTML = "";

        if (!data.delayedGrievances || data.delayedGrievances.length === 0) {
            escalationList.textContent = "No delayed grievances found. Great work!";
            return;
        }

        const count = document.createElement("p");
        count.textContent = `Total delayed grievances: ${data.totalDelayed}`;
        escalationList.appendChild(count);

        data.delayedGrievances.forEach(grievance => {
            const card = document.createElement("div");
            card.className = "admin-grievance-card";

            const title = document.createElement("h3");
            title.textContent = grievance.subject;

            const details = [
                `Grievance ID: ${grievance.grievanceNumber}`,
                `Status: ${grievance.status}`,
                `Priority: ${grievance.priority}`,
                `Created: ${new Date(grievance.createdAt).toLocaleString()}`
            ];

            card.appendChild(title);

            details.forEach(detail => {
                const p = document.createElement("p");
                p.textContent = detail;
                card.appendChild(p);
            });

            escalationList.appendChild(card);
        });

    } catch (error) {
        escalationList.textContent = error.message;
    }
}
