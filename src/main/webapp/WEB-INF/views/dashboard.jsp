
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Dashboard</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container">

    <h1>Tableau de bord</h1>

    <h2>
        Bienvenue
        <c:out value="${user}"/> !
    </h2>

    <p>Vous êtes connecté à votre espace personnel.</p>

    <div class="actions">

        <a href="${pageContext.request.contextPath}/produits"
           class="button">
            Gérer les produits
        </a>

        <a href="${pageContext.request.contextPath}/logout"
           class="button danger">
            Déconnexion
        </a>

    </div>

</div>

</body>
</html>
