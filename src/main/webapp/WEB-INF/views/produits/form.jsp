
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>
</head>
<body>

<h1>Produit</h1>

<form method="post"
      action="${pageContext.request.contextPath}/produits">

    <input type="hidden" name="action" value="enregistrer">

    <c:if test="${not empty produit}">
        <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    <label>Nom :</label>
    <input type="text" name="nom"
           value="<c:out value='${produit.nom}'/>" required>
    <br><br>

    <label>Description :</label>
    <input type="text" name="description"
           value="<c:out value='${produit.description}'/>">
    <br><br>

    <label>Prix :</label>
    <input type="number" name="prix" step="0.01"
           min="0.01" value="${produit.prix}" required>
    <br><br>

    <label>Stock :</label>
    <input type="number" name="stock" min="0"
           value="${produit.stock}" required>
    <br><br>

    <button type="submit">Enregistrer</button>
</form>

<a href="${pageContext.request.contextPath}/produits">
    Retour
</a>

</body>
</html>
