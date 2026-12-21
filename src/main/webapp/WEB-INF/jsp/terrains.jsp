<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.synth.model.*" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    boolean isAdmin = (u != null && "ADMIN".equals(u.getRole()));
    List<Terrain> terrains = (List<Terrain>) request.getAttribute("terrains");

   
    String editIdStr = request.getParameter("editId");
    Terrain terrainEdit = null;
    if (isAdmin && editIdStr != null && !editIdStr.isEmpty() && terrains != null) {
        int editId = Integer.parseInt(editIdStr);
        for (Terrain item : terrains) {
            if (item.getId() == editId) {
                terrainEdit = item;
                break;
            }
        }
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Nos Terrains Synthétiques</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="bg-terrains">
    <jsp:include page="header.jsp" />
    <div class="container">
        <h1>Nos Terrains Synthétiques</h1>

        <% if (isAdmin) { %>
        <div class="card">
            
            <h3><%= (terrainEdit != null) ? "Modifier le terrain : " + terrainEdit.getNom() : "Ajouter un terrain (Admin)" %></h3>
            <form method="post" action="<%= request.getContextPath() %>/terrains" enctype="multipart/form-data" class="inline-form">
                <% if (terrainEdit != null) { %>
                    <input type="hidden" name="action" value="modifier">
                    <input type="hidden" name="id" value="<%= terrainEdit.getId() %>">
                <% } %>

                <input type="text" name="nom" placeholder="Nom du terrain" 
                       value="<%= (terrainEdit != null) ? terrainEdit.getNom() : "" %>" required>
                
                <input type="text" name="formatJeu" placeholder="Format (ex: Foot à 5)" 
                       value="<%= (terrainEdit != null) ? terrainEdit.getFormatJeu() : "" %>" required>
                
                <input type="number" step="1000" name="tarifHoraire" placeholder="Tarif / heure (Ar)" 
                       value="<%= (terrainEdit != null) ? String.format("%.0f", terrainEdit.getTarifHoraire()) : "" %>" required>
                
                <select name="statut">
                    <option value="DISPONIBLE" <%= (terrainEdit != null && "DISPONIBLE".equals(terrainEdit.getStatut())) ? "selected" : "" %>>Disponible</option>
                    <option value="MAINTENANCE" <%= (terrainEdit != null && "MAINTENANCE".equals(terrainEdit.getStatut())) ? "selected" : "" %>>En maintenance</option>
                    <option value="INDISPONIBLE" <%= (terrainEdit != null && "INDISPONIBLE".equals(terrainEdit.getStatut())) ? "selected" : "" %>>Indisponible</option>
                </select>

                <input type="file" name="photo" accept="image/*">

                <button type="submit" class="btn"><%= (terrainEdit != null) ? "Enregistrer" : "Ajouter" %></button>
                <% if (terrainEdit != null) { %>
                    <a href="<%= request.getContextPath() %>/terrains" class="btn-del">Annuler</a>
                <% } %>
            </form>
        </div>
        <% } %>

        <table>
            <thead>
                <tr>
                    <th>Photo</th>
                    <th>Nom</th>
                    <th>Format</th>
                    <th>Tarif / Heure</th>
                    <th>Statut</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <% if (terrains != null) for (Terrain t : terrains) { %>
                <tr>
                    <td>
                        <img src="<%= request.getContextPath() %>/uploads/<%= t.getPhoto() %>" 
                             alt="<%= t.getNom() %>" 
                             style="width: 90px; height: 60px; object-fit: cover; border-radius: 6px;">
                    </td>
                    <td><%= t.getNom() %></td>
                    <td><%= t.getFormatJeu() %></td>
                    <td><%= String.format("%.0f", t.getTarifHoraire()) %> Ar</td>
                    
                    <td>
                        <% if (isAdmin) { %>
                        <form method="post" action="<%= request.getContextPath() %>/terrains" style="display:inline;">
                            <input type="hidden" name="action" value="changerStatut">
                            <input type="hidden" name="id" value="<%= t.getId() %>">
                            <select name="statut" onchange="this.form.submit()">
                                <option value="DISPONIBLE" <%= "DISPONIBLE".equals(t.getStatut()) ? "selected" : "" %>>DISPONIBLE</option>
                                <option value="MAINTENANCE" <%= "MAINTENANCE".equals(t.getStatut()) ? "selected" : "" %>>MAINTENANCE</option>
                                <option value="INDISPONIBLE" <%= "INDISPONIBLE".equals(t.getStatut()) ? "selected" : "" %>>INDISPONIBLE</option>
                            </select>
                        </form>
                        <% } else { %>
                            <span class="badge"><%= t.getStatut() %></span>
                        <% } %>
                    </td>

                    <td>
                        <% if ("DISPONIBLE".equals(t.getStatut())) { %>
                            <a href="<%= request.getContextPath() %>/reservations?terrainId=<%= t.getId() %>" class="btn">Réserver</a>
                        <% } else { %>
                            <span style="color: #888; font-style: italic;">Indisponible</span>
                        <% } %>

                       
                        <% if (isAdmin) { %>
                            <a href="<%= request.getContextPath() %>/terrains?editId=<%= t.getId() %>" class="btn">Modifier</a>
                            <a href="<%= request.getContextPath() %>/terrains?action=supprimer&id=<%= t.getId() %>" 
                               class="btn-del" 
                               onclick="return confirm('Supprimer ce terrain ?');">Supprimer</a>
                        <% } %>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</body>
</html>
