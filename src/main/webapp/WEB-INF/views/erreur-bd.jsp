
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur de base de données</title>
</head>
<body>

<h1>Erreur de base de données</h1>

<p>
    Une erreur est survenue lors de l'accès à la base de données.
</p>

<p>
    Vérifiez que MySQL est démarré et que les paramètres de connexion
    sont corrects.
</p>

<a href="${pageContext.request.contextPath}/produits">
    Réessayer
</a>

</body>
</html>
