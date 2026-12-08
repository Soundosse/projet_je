
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container">

    <!-- Titre dynamique -->
    <h1>

        <c:choose>

            <c:when test="${empty produit.id}">
                Nouveau produit
            </c:when>

            <c:otherwise>
                Modifier le produit
            </c:otherwise>

        </c:choose>

    </h1>

    <form method="post"
          action="${pageContext.request.contextPath}/produits">

        <!-- ID caché seulement en modification -->
        <c:if test="${not empty produit.id}">

            <input type="hidden"
                   name="id"
                   value="${produit.id}">

        </c:if>

        <!-- NOM -->
        <label>Nom du produit :</label>

        <input type="text"
               name="nom"
               value="<c:out value='${produit.nom}'/>"
               minlength="2"
               maxlength="50"
               required>

        <c:if test="${not empty erreurs.nom}">
            <p class="error">
                <c:out value="${erreurs.nom}"/>
            </p>
        </c:if>

        <!-- DESCRIPTION -->
        <label>Description :</label>

        <textarea name="description"
                  maxlength="255"><c:out value="${produit.description}"/></textarea>

        <c:if test="${not empty erreurs.description}">
            <p class="error">
                <c:out value="${erreurs.description}"/>
            </p>
        </c:if>

        <!-- PRIX -->
        <label>Prix :</label>

        <input type="number"
               name="prix"
               step="0.01"
               min="0.01"
               value="${produit.prix}"
               required>

        <c:if test="${not empty erreurs.prix}">
            <p class="error">
                <c:out value="${erreurs.prix}"/>
            </p>
        </c:if>

        <!-- STOCK -->
        <label>Stock :</label>

        <input type="number"
               name="stock"
               min="0"
               step="1"
               value="${produit.stock}">

        <c:if test="${not empty erreurs.stock}">
            <p class="error">
                <c:out value="${erreurs.stock}"/>
            </p>
        </c:if>

        <button type="submit">

            <c:choose>

                <c:when test="${empty produit.id}">
                    Ajouter
                </c:when>

                <c:otherwise>
                    Enregistrer les modifications
                </c:otherwise>

            </c:choose>

        </button>

    </form>

    <a href="${pageContext.request.contextPath}/produits">
        Retour à la liste
    </a>

</div>

</body>
</html>
