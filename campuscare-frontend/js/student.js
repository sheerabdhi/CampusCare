
const token = localStorage.getItem("campuscareToken");
const role = localStorage.getItem("campuscareRole");

if (!token || role !== "STUDENT") {
    window.location.href = "login.html";
}

const headers = {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${token}`
};

// Display student email
const studentEmail = document.getElementById("studentEmail");

if (studentEmail) {
    studentEmail.textContent =
        localStorage.getItem("campuscareEmail") || "Student";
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
function updateStatistics(grievances) {
    document.getElementById("totalGrievances").textContent =
        grievances.length;

    document.getElementById("submittedGrievances").textContent =
        grievances.filter(g => g.status === "SUBMITTED").length;

    document.getElementById("progressGrievances").textContent =
        grievances.filter(g => g.status === "IN_PROGRESS").length;

    document.getElementById("resolvedGrievances").textContent =
        grievances.filter(g => g.status === "RESOLVED").length;
}


async function loadEvidence(grievanceId, card) {
    try {
        const response = await fetch(
            `${API_URL}/evidence/${grievanceId}`,
            { headers }
        );

        if (!response.ok) return;

        const evidenceList = await response.json();

        if (evidenceList.length === 0) return;

        const section = document.createElement("div");
        section.className = "officer-response";

        const heading = document.createElement("strong");
        heading.textContent = "Attached Evidence";

        section.appendChild(heading);

        evidenceList.forEach(file => {
            const item = document.createElement("p");

            item.textContent =
                `${file.filename} | ${(file.size / 1024).toFixed(2)} KB`;

            section.appendChild(item);
        });

        card.appendChild(section);

    } catch (error) {
        console.error("Unable to load evidence:", error);
    }
}

// Display grievances
function displayGrievances(grievances) {
    const grievanceList = document.getElementById("grievanceList");
    grievanceList.replaceChildren();

    if (grievances.length === 0) {
        const emptyMessage = document.createElement("p");
        emptyMessage.textContent =
            "You have not submitted any grievances yet.";

        grievanceList.appendChild(emptyMessage);
        return;
        
    }

    grievances.forEach(g => {
        const card = document.createElement("div");
        card.className = "grievance-item";

        const title = document.createElement("h3");
        title.textContent = g.subject;

        const number = document.createElement("p");
        number.textContent = `Grievance ID: ${g.grievanceNumber}`;

        const category = document.createElement("p");
        category.textContent = `Category: ${g.category}`;

        const priority = document.createElement("p");
        priority.textContent = `Priority: ${g.priority}`;

        const status = document.createElement("span");
        status.className = "status-badge";

        if (g.status === "RESOLVED") {
            status.classList.add("resolved");
        } else if (g.status === "IN_PROGRESS") {
            status.classList.add("in-progress");
        } else if (g.status === "REJECTED") {
            status.classList.add("rejected");
        }

        status.textContent = g.status.replaceAll("_", " ");

        const description = document.createElement("p");
        description.textContent = `Description: ${g.description}`;

        const created = document.createElement("p");
        created.textContent = `Submitted: ${g.createdAt}`;

        card.append(
            title,
            number,
            category,
            priority,
            status,
            description,
            created
        );

        // Officer response
        if (g.officerResponse) {
            const responseBox = document.createElement("div");
            responseBox.className = "officer-response";
            responseBox.textContent =
                `Officer Response: ${g.officerResponse}`;

            card.appendChild(responseBox);
        }

        // Reopen resolved grievance
        if (g.status === "RESOLVED") {
            const reopenButton = document.createElement("button");
            reopenButton.className = "auth-button";
            reopenButton.textContent = "Request Reopening";

            reopenButton.addEventListener("click", async () => {
                const confirmed = confirm(
                    "Do you want to reopen this grievance?"
                );

                if (confirmed) {
                    await reopenGrievance(g.id);
                }
            });

            card.appendChild(reopenButton);
        }

        grievanceList.appendChild(card);
        loadEvidence(g.id, card);
    });
}

// Load student grievances
async function loadGrievances() {
    try {
        const response = await fetch(`${API_URL}/grievances`, {
            method: "GET",
            headers
        });

        if (response.status === 401 || response.status === 403) {
            logout();
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load grievances.");
        }

        const grievances = await response.json();

        updateStatistics(grievances);
        displayGrievances(grievances);

    } catch (error) {
        document.getElementById("grievanceList").textContent =
            error.message;
    }
}

// Reopen grievance
async function reopenGrievance(id) {
    try {
        const response = await fetch(
            `${API_URL}/grievances/${id}/reopen`,
            {
                method: "PUT",
                headers
            }
        );

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Unable to reopen grievance.");
        }

        alert(data.message);
        await loadGrievances();

    } catch (error) {
        alert(error.message);
    }
}

// Submit grievance and upload optional evidence
const grievanceForm = document.getElementById("grievanceForm");

if (grievanceForm) {
    grievanceForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const message = document.getElementById("grievanceMessage");
        const submitButton = grievanceForm.querySelector(
            'button[type="submit"]'
        );

        const fileInput = document.getElementById("evidenceFile");
        const selectedFile = fileInput?.files[0] || null;

        const grievance = {
            subject: document.getElementById("subject").value.trim(),
            category: document.getElementById("category").value,
            description: document.getElementById("description").value.trim()
        };

        if (selectedFile && selectedFile.size > 10 * 1024 * 1024) {
            message.textContent = "Evidence file must not exceed 10 MB.";
            message.style.color = "red";
            return;
        }

        try {
            if (submitButton) submitButton.disabled = true;

            // Submit grievance
            const response = await fetch(`${API_URL}/grievances`, {
                method: "POST",
                headers,
                body: JSON.stringify(grievance)
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(
                    data.message || "Grievance submission failed."
                );
            }

            let successMessage =
                `Grievance submitted successfully! ID: ${data.grievanceNumber}`;

            // Upload optional evidence
            if (selectedFile) {
                const formData = new FormData();
                formData.append("file", selectedFile);

                const uploadResponse = await fetch(
                    `${API_URL}/evidence/${data.id}/upload`,
                    {
                        method: "POST",
                        headers: {
                            "Authorization": `Bearer ${token}`
                        },
                        body: formData
                    }
                );

                const uploadData = await uploadResponse.json();

                if (!uploadResponse.ok) {
                    throw new Error(
                        `Grievance submitted, but evidence upload failed: ${
                            uploadData.message || "Upload failed"
                        }. Your grievance ID is ${data.grievanceNumber}.`
                    );
                }

                successMessage += " Evidence uploaded successfully.";
            }

            message.textContent = successMessage;
            message.style.color = "green";

            grievanceForm.reset();

            await loadGrievances();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";

        } finally {
            if (submitButton) submitButton.disabled = false;
        }
    });
}

// Initialize dashboard
loadGrievances();
