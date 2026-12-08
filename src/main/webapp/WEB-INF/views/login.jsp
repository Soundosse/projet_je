
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Connexion</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container">

    <h1>Connexion</h1>

    <p>Bienvenue sur notre application de gestion de produits.</p>

    <!-- Message d'erreur -->
    <c:if test="${not empty erreur}">
        <div class="error">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <!-- Formulaire -->
    <form method="post"
          action="${pageContext.request.contextPath}/login">

        <label>Nom d'utilisateur :</label>

        <input type="text"
               name="username"
               value="<c:out value='${username}'/>"
               required>

        <label>Mot de passe :</label>

        <input type="password"
               name="password"
               required>

        <button type="submit">Se connecter</button>

    </form>

    <p class="info">
        Identifiants de test : admin / password
    </p>

</div>

</body>
</html>
