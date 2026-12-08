
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Catalogue des produits</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container large">

    <h1>Catalogue de produits</h1>

    <!-- Message flash -->
    <c:if test="${not empty flash}">
        <div class="success">
            <c:out value="${flash}"/>
        </div>
    </c:if>

    <!-- Ajouter un produit -->
    <div class="actions">

        <a href="${pageContext.request.contextPath}/produits?action=new"
           class="button">
            + Ajouter un produit
        </a>

        <a href="${pageContext.request.contextPath}/dashboard"
           class="button secondary">
            Retour au tableau de bord
        </a>

    </div>

    <!-- Recherche BONUS -->
    <form method="get"
          action="${pageContext.request.contextPath}/produits"
          class="search-form">

        <input type="text"
               name="q"
               placeholder="Rechercher un produit..."
               value="<c:out value='${q}'/>">

        <button type="submit">Rechercher</button>

        <a href="${pageContext.request.contextPath}/produits">
            Réinitialiser
        </a>

    </form>

    <!-- Si aucun produit -->
    <c:if test="${empty produits}">

        <p class="info">Aucun produit trouvé.</p>

    </c:if>

    <!-- Tableau -->
    <c:if test="${not empty produits}">

        <table>

            <thead>

            <tr>
                <th>ID</th>
                <th>Nom</th>
                <th>Description</th>
                <th>Prix</th>
                <th>Stock</th>
                <th>Actions</th>
            </tr>

            </thead>

            <tbody>

            <c:forEach var="produit" items="${produits}">

                <tr>

                    <td>
                        <c:out value="${produit.id}"/>
                    </td>

                    <td>
                        <c:out value="${produit.nom}"/>
                    </td>

                    <td>
                        <c:out value="${produit.description}"/>
                    </td>

                    <td>

                        <fmt:formatNumber
                                value="${produit.prix}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/>

                        DH

                    </td>

                    <td>

                        <c:choose>

                            <c:when test="${produit.stock == 0}">

                                <span class="stock-zero">
                                    0
                                </span>

                            </c:when>

                            <c:otherwise>

                                <c:out value="${produit.stock}"/>

                            </c:otherwise>

                        </c:choose>

                    </td>

                    <td>

                        <!-- Modifier -->
                        <a href="${pageContext.request.contextPath}/produits?action=edit&id=${produit.id}"
                           class="edit-link">
                            Éditer
                        </a>

                        <!-- Supprimer -->
                        <form method="post"
                              action="${pageContext.request.contextPath}/produits"
                              class="inline-form"
                              onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?');">

                            <input type="hidden"
                                   name="action"
                                   value="delete">

                            <input type="hidden"
                                   name="id"
                                   value="${produit.id}">

                            <button type="submit"
                                    class="delete-button">
                                Supprimer
                            </button>

                        </form>

                    </td>

                </tr>

            </c:forEach>

            </tbody>

        </table>

    </c:if>

</div>

</body>
</html>
