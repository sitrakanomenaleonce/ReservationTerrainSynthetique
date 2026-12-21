<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.synth.model.Utilisateur" %>
<% Utilisateur user = (Utilisateur) session.getAttribute("utilisateur"); %>
<nav class="navbar">
    <div class="brand"><a href="<%= request.getContextPath() %>/terrains">FootSynth Arena</a></div>
    <div class="nav-links">
        <a href="<%= request.getContextPath() %>/terrains">Terrains</a>
        <% if (user != null) { %>
            <a href="<%= request.getContextPath() %>/reservations">
                <%= "ADMIN".equals(user.getRole()) ? "Toutes les réservations" : "Mes réservations" %>
            </a>
            <span class="badge"><%= user.getNom() %> (<%= user.getRole() %>)</span>
            <a href="<%= request.getContextPath() %>/auth?action=logout" class="btn-out">Déconnexion</a>
        <% } else { %>
            <a href="<%= request.getContextPath() %>/auth" class="btn-in">Connexion / Inscription</a>
        <% } %>
    </div>
</nav>
