<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.synth.model.*" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean isAdmin = (u != null && "ADMIN".equals(u.getRole()));
    List<Terrain> terrains = (List<Terrain>) request.getAttribute("terrains");
    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    String selectedId = request.getParameter("terrainId");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Réservations - FootSynth</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="bg-reservations">
    <jsp:include page="header.jsp" />
    <div class="container">
        <div class="card">
            <h2>Nouvelle Réservation</h2>
            <% if (request.getAttribute("erreur") != null) { %>
                <p class="alert-err"><%= request.getAttribute("erreur") %></p>
            <% } %>

            <% if (terrains == null || terrains.isEmpty()) { %>
                <p class="alert-err">Aucun terrain n'est disponible à la réservation pour le moment.</p>
            <% } else { %>
            <form method="post" action="<%= request.getContextPath() %>/reservations" class="inline-form">
                <select name="idTerrain" required>
                    <% for (Terrain t : terrains) { %>
                        <option value="<%= t.getId() %>" <%= String.valueOf(t.getId()).equals(selectedId) ? "selected" : "" %>>
                            <%= t.getNom() %> - <%= t.getFormatJeu() %> (<%= String.format("%.0f", t.getTarifHoraire()) %> Ar/h)
                        </option>
                    <% } %>
                </select>
                <input type="date" name="dateRes" required>
                <input type="time" name="heureDebut" required>
                <input type="time" name="heureFin" required>
                <button type="submit" class="btn">Confirmer</button>
            </form>
            <% } %>
        </div>

        <h2><%= isAdmin ? "Planning Global des Réservations" : "Mes Réservations" %></h2>
        <table>
            <thead>
                <tr>
                    <% if (isAdmin) { %><th>Client</th><% } %>
                    <th>Terrain</th>
                    <th>Date</th>
                    <th>Créneau</th>
                    <th>Total</th>
                    <th>Statut</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <% if (reservations != null) for (Reservation r : reservations) { %>
                <tr>
                    <% if (isAdmin) { %><td><%= r.getNomClient() %></td><% } %>
                    <td><%= r.getNomTerrain() %></td>
                    <td><%= r.getDateRes() %></td>
                    <td><%= r.getHeureDebut() %> - <%= r.getHeureFin() %></td>
                    <td><%= String.format("%.0f", r.getMontantTotal()) %> Ar</td>
                    <td><%= r.getStatut() %></td>
                    <td>
                        <% if (!"ANNULEE".equals(r.getStatut())) { %>
                            <a href="<%= request.getContextPath() %>/reservations?action=annuler&id=<%= r.getId() %>" 
                               class="btn-del" 
                               onclick="return confirm('Annuler cette réservation ?');">Annuler</a>
                        <% } %>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</body>
</html>
