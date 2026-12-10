<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Erreur</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>Erreur de base de données</h1>
  <p class="erreur">Un problème est survenu avec la base de données. Réessayez plus tard.</p>
  <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>
