


// STUDENT REGISTRATION
const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;
        const message = document.getElementById("registerMessage");

        if (password !== confirmPassword) {
            message.textContent = "Passwords do not match.";
            message.style.color = "red";
            return;
        }

        try {
            const response = await fetch(`${API_URL}/auth/register`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ fullName, email, password })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Registration failed.");
            }

            message.textContent = "Registration successful! Please login.";
            message.style.color = "green";

            registerForm.reset();

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}

// LOGIN FOR ALL ROLES
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const selectedRole = document.getElementById("role").value;
        const message = document.getElementById("loginMessage");

        try {
            const response = await fetch(`${API_URL}/auth/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || "Invalid email or password.");
            }

            if (!data.token || !data.role) {
                throw new Error("Invalid login response from server.");
            }

            // Verify selected role against actual database role
            if (selectedRole !== data.role) {
                throw new Error(
                    `This account belongs to the ${data.role} role. Please select the correct role.`
                );
            }

            localStorage.setItem("campuscareToken", data.token);
            localStorage.setItem("campuscareRole", data.role);
            localStorage.setItem("campuscareEmail", data.email);
            localStorage.setItem("campuscareName", data.fullName);

            message.textContent = "Login successful!";
            message.style.color = "green";

            if (data.role === "ADMIN") {
                window.location.href = "admin-dashboard.html";
            } else if (data.role === "OFFICER") {
                window.location.href = "officer-dashboard.html";
            } else if (data.role === "STUDENT") {
                window.location.href = "student-dashboard.html";
            } else {
                throw new Error("Unknown account role.");
            }

        } catch (error) {
            message.textContent = error.message;
            message.style.color = "red";
        }
    });
}
