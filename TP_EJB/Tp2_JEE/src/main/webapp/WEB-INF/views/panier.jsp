<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Panier</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>Mon panier</h1>

  <jsp:include page="/WEB-INF/views/flash.jsp"/>

  <c:if test="${empty lignes}">
    <p>Le panier est vide.</p>
  </c:if>

  <c:if test="${not empty lignes}">
    <table>
      <tr><th>Produit</th><th>Prix</th><th>Quantité</th><th>Sous-total</th><th></th></tr>

      <c:forEach var="l" items="${lignes}">
        <tr>
          <td><c:out value="${l.produit.nom}"/></td>
          <td><fmt:formatNumber value="${l.produit.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
          <td>${l.quantite}</td>
          <td><fmt:formatNumber value="${l.sousTotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
          <td>
            <form method="post" action="${ctx}/panier">
              <input type="hidden" name="action" value="retirer">
              <input type="hidden" name="produitId" value="${l.produit.id}">
              <button type="submit">Retirer</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>

    <p><b>Total : <fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2"/></b></p>

    <form method="post" action="${ctx}/panier">
      <input type="hidden" name="action" value="commander">
      <button type="submit">Commander</button>
    </form>
  </c:if>

  <p><a href="${ctx}/produits">Continuer mes achats</a></p>
  <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>
