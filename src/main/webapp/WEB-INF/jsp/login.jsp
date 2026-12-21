<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Connexion - FootSynth</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="bg-auth">
    <jsp:include page="header.jsp" />
    <div class="container grid-2">
        <div class="card">
            <h2>Connexion</h2>
            <% if (request.getAttribute("erreur") != null) { %>
                <p class="alert-err"><%= request.getAttribute("erreur") %></p>
            <% } %>
            <% if (request.getAttribute("succes") != null) { %>
                <p class="alert-ok"><%= request.getAttribute("succes") %></p>
            <% } %>
            <form method="post" action="<%= request.getContextPath() %>/auth">
                <input type="hidden" name="action" value="login">
                <label>Email</label><input type="email" name="email" required>
                <label>Mot de passe</label><input type="password" name="motDePasse" required>
                <button type="submit" class="btn">Se connecter</button>
            </form>
        
        <div class="card">
         <h2>Inscription Client</h2>
          <form method="post" action="<%= request.getContextPath() %>/auth">
            <input type="hidden" name="action" value="register">
            <label>Nom complet</label><input type="text" name="nom" required>
            <label>Email</label><input type="email" name="email" required>
            <label>Téléphone</label><input type="text" name="telephone" required>
            <label>Mot de passe</label><input type="password" name="motDePasse" required>
            <button type="submit" class="btn">Créer un compte</button>
          </form>
         </div>
        </div>
       </div>
    </body>
 </html>
