const API_URL = "http://localhost:8080/api";

function logoutUser() {
    localStorage.removeItem("campuscareToken");
    localStorage.removeItem("campuscareRole");
    localStorage.removeItem("campuscareEmail");
    localStorage.removeItem("campuscareName");

    window.location.href = "login.html";
}