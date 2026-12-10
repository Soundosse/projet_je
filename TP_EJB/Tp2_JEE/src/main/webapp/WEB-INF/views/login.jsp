<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Connexion</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>Connexion</h1>

  <c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
  </c:if>

  <form method="post" action="${ctx}/login">
    <p>Login : <input type="text" name="login" value="<c:out value='${login}'/>"></p>
    <p>Mot de passe : <input type="password" name="password"></p>
    <p><button type="submit">Se connecter</button></p>
  </form>
</body>
</html>
