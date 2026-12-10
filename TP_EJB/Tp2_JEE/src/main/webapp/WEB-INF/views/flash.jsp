<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Message affiché une seule fois puis supprimé de la session --%>
<c:if test="${not empty sessionScope.flash}">
  <p class="ok"><c:out value="${sessionScope.flash}"/></p>
  <c:remove var="flash" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashErreur}">
  <p class="erreur"><c:out value="${sessionScope.flashErreur}"/></p>
  <c:remove var="flashErreur" scope="session"/>
</c:if>
