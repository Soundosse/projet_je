<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Tableau de bord</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>Bienvenue <c:out value="${user}"/></h1>
  <jsp:include page="/WEB-INF/views/flash.jsp"/>

  <p><a href="${ctx}/produits">Gestion des produits</a></p>
  <p><a href="${ctx}/panier">Mon panier</a></p>
  <p><a href="${ctx}/logout">Déconnexion</a></p>
</body>
</html>
