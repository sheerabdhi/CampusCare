const API_URL = "https://campuscare-backend-yvnm.onrender.com/api";
function logoutUser() {
    localStorage.removeItem("campuscareToken");
    localStorage.removeItem("campuscareRole");
    localStorage.removeItem("campuscareEmail");
    localStorage.removeItem("campuscareName");

    window.location.href = "login.html";
}