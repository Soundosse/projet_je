<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Produits</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>Catalogue de produits</h1>

  <jsp:include page="/WEB-INF/views/flash.jsp"/>

  <%-- Recherche + tri --%>
  <form method="get" action="${ctx}/produits">
    <input type="text" name="q" placeholder="Rechercher par nom" value="<c:out value='${param.q}'/>">
    <select name="tri">
      <option value="nom"       ${param.tri == 'nom' ? 'selected' : ''}>Nom</option>
      <option value="prix"      ${param.tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
      <option value="prix_desc" ${param.tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
      <option value="stock"     ${param.tri == 'stock' ? 'selected' : ''}>Stock</option>
    </select>
    <button type="submit">Rechercher</button>
  </form>

  <p><a href="${ctx}/produits?action=new">Ajouter un produit</a></p>

  <c:if test="${empty produits}">
    <p>Aucun produit</p>
  </c:if>

  <c:if test="${not empty produits}">
    <table>
      <tr><th>Nom</th><th>Description</th><th>Prix</th><th>Stock</th><th>Actions</th></tr>

      <c:forEach var="p" items="${produits}">
        <tr>
          <td><c:out value="${p.nom}"/></td>
          <td><c:out value="${p.description}"/></td>
          <td><fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
          <td style="${p.stock == 0 ? 'color:red' : ''}">${p.stock}</td>
          <td>
            <a href="${ctx}/produits?action=edit&id=${p.id}">Éditer</a>

            <form class="inline" method="post" action="${ctx}/produits?action=delete"
                  onsubmit="return confirm('Supprimer ce produit ?');">
              <input type="hidden" name="id" value="${p.id}">
              <button type="submit">Supprimer</button>
            </form>

            <form class="inline" method="post" action="${ctx}/ventes">
              <input type="hidden" name="produitId" value="${p.id}">
              <input type="number" name="quantite" value="1" min="1" style="width:50px">
              <button type="submit">Vendre</button>
            </form>

            <form class="inline" method="post" action="${ctx}/panier">
              <input type="hidden" name="action" value="ajouter">
              <input type="hidden" name="produitId" value="${p.id}">
              <input type="hidden" name="quantite" value="1">
              <button type="submit">Au panier</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>
  </c:if>

  <p><a href="${ctx}/panier">Voir le panier</a></p>
  <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>
