


const token = localStorage.getItem("campuscareToken");
const role = localStorage.getItem("campuscareRole");

if (!token || role !== "OFFICER") {
    window.location.href = "login.html";
}

const headers = {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${token}`
};

// Display officer email
document.getElementById("officerEmail").textContent =
    localStorage.getItem("campuscareEmail") || "Officer";

// Logout
window.logout = function () {
    localStorage.removeItem("campuscareToken");
    localStorage.removeItem("campuscareRole");
    localStorage.removeItem("campuscareEmail");
    window.location.href = "login.html";
};

// Load assigned grievances
async function loadAssignedGrievances() {
    const list = document.getElementById("officerGrievanceList");
    list.replaceChildren();

    try {
        const response = await fetch(`${API_URL}/officer/grievances`, {
            headers
        });

        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load assigned grievances.");
        }

        const grievances = await response.json();

        // Update statistics
        document.getElementById("totalAssigned").textContent =
            grievances.length;

        document.getElementById("officerSubmitted").textContent =
            grievances.filter(g => g.status === "SUBMITTED").length;

        document.getElementById("officerProgress").textContent =
            grievances.filter(g => g.status === "IN_PROGRESS").length;

        document.getElementById("officerResolved").textContent =
            grievances.filter(g => g.status === "RESOLVED").length;

        if (grievances.length === 0) {
            list.textContent = "No grievances have been assigned to you yet.";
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
            student.textContent = `Student: ${g.studentName}`;

            const category = document.createElement("p");
            category.textContent = `Category: ${g.category}`;

            const priority = document.createElement("p");
            priority.textContent = `Priority: ${g.priority}`;

            const description = document.createElement("p");
            description.textContent = `Description: ${g.description}`;

            const statusText = document.createElement("p");
            statusText.textContent = `Current Status: ${g.status}`;

            // Status selection
            const statusLabel = document.createElement("label");
            statusLabel.textContent = "Update Status";

            const statusSelect = document.createElement("select");

            ["SUBMITTED", "IN_PROGRESS", "RESOLVED", "REJECTED"]
                .forEach(status => {
                    const option = document.createElement("option");
                    option.value = status;
                    option.textContent = status.replaceAll("_", " ");
                    if (status === g.status) option.selected = true;
                    statusSelect.appendChild(option);
                });

            // Public response
            const responseLabel = document.createElement("label");
            responseLabel.textContent = "Response to Student";

            const responseInput = document.createElement("textarea");
            responseInput.maxLength = 2000;
            responseInput.rows = 3;
            responseInput.placeholder = "Enter your response...";
            responseInput.value = g.officerResponse || "";

            // Private notes
            const notesLabel = document.createElement("label");
            notesLabel.textContent = "Internal Investigation Notes";

            const notesInput = document.createElement("textarea");
            notesInput.maxLength = 2000;
            notesInput.rows = 3;
            notesInput.placeholder = "Private notes for investigation...";
            notesInput.value = g.internalNotes || "";

            const updateButton = document.createElement("button");
            updateButton.className = "auth-button";
            updateButton.textContent = "Save Updates";

            updateButton.addEventListener("click", async () => {
                await updateGrievance(
                    g.id,
                    statusSelect.value,
                    responseInput.value.trim(),
                    notesInput.value.trim()
                );
            });

            card.append(
                title,
                number,
                student,
                category,
                priority,
                description,
                statusText,
                statusLabel,
                statusSelect,
                responseLabel,
                responseInput,
                notesLabel,
                notesInput,
                updateButton
            );

            list.appendChild(card);
        });

    } catch (error) {
        list.textContent = error.message;
    }
}

// Update grievance
async function updateGrievance(id, status, officerResponse, internalNotes) {
    try {
        const response = await fetch(
            `${API_URL}/officer/grievances/${id}/update`,
            {
                method: "PUT",
                headers,
                body: JSON.stringify({
                    status,
                    officerResponse,
                    internalNotes
                })
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Unable to update grievance.");
        }

        alert(data.message);

        await loadAssignedGrievances();

    } catch (error) {
        alert(error.message);
    }
}

// Initialize dashboard
loadAssignedGrievances();
