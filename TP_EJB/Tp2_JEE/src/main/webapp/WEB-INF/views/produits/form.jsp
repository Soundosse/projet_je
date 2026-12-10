<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Produit</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
  <h1>${empty produit.id ? 'Nouveau produit' : 'Modifier le produit'}</h1>

  <form method="post" action="${ctx}/produits">

    <%-- id caché seulement en modification --%>
    <c:if test="${not empty produit.id}">
      <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    <p>Nom :<br>
      <input type="text" name="nom" value="<c:out value='${produit.nom}'/>">
      <c:if test="${not empty erreurs.nom}"><br><span class="erreur">${erreurs.nom}</span></c:if>
    </p>

    <p>Description :<br>
      <input type="text" name="description" size="50" value="<c:out value='${produit.description}'/>">
      <c:if test="${not empty erreurs.description}"><br><span class="erreur">${erreurs.description}</span></c:if>
    </p>

    <p>Prix :<br>
      <%-- si le prix est faux, on remet ce que l'utilisateur a tapé --%>
      <input type="text" name="prix"
             value="<c:out value='${not empty erreurs.prix ? param.prix : produit.prix}'/>">
      <c:if test="${not empty erreurs.prix}"><br><span class="erreur">${erreurs.prix}</span></c:if>
    </p>

    <p>Stock :<br>
      <input type="text" name="stock"
             value="<c:out value='${not empty erreurs.stock ? param.stock : produit.stock}'/>">
      <c:if test="${not empty erreurs.stock}"><br><span class="erreur">${erreurs.stock}</span></c:if>
    </p>

    <p><button type="submit">Enregistrer</button>
       <a href="${ctx}/produits">Annuler</a></p>
  </form>
</body>
</html>
