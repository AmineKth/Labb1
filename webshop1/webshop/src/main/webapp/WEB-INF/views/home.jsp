<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head><title>Webshop - Produkter</title></head>
<body>

<div>
    <c:choose>
        <c:when test="${not empty sessionScope.user}">
            Hej, ${sessionScope.user.fullName} |
            <a href="${pageContext.request.contextPath}/logout">Logga ut</a>
            <c:if test="${sessionScope.isAdmin}">
                | <a href="${pageContext.request.contextPath}/admin/categories">Admin: Kategorier</a>
                | <a href="${pageContext.request.contextPath}/admin/products">Admin: Produkter</a>
            </c:if>
            <c:if test="${sessionScope.isWarehouse}">
                | <a href="${pageContext.request.contextPath}/warehouse/orders">Lager: Beställningar</a>
            </c:if>
        </c:when>
        <c:otherwise>
            <a href="${pageContext.request.contextPath}/login">Logga in</a>
        </c:otherwise>
    </c:choose>
</div>
<hr/>

<c:if test="${not empty sessionScope.flash}">
    <div style="color:red">${sessionScope.flash}</div>
    <c:remove var="flash" scope="session" />
</c:if>

<h2>Produkter</h2>

<c:if test="${empty products}">
    <p>Det finns inga produkter just nu.</p>
</c:if>

<ul>
    <c:forEach var="p" items="${products}">
        <li>
            <strong><c:out value="${p.name}"/></strong>
            — Pris: ${p.price}
            — Lager: ${p.stock}

            <!-- Lägg till i varukorgen -->
            <form method="post" action="${pageContext.request.contextPath}/cart/add" style="display:inline">
                <input type="hidden" name="productId" value="${p.id}">
                <input type="number" name="qty" value="1" min="1" max="${p.stock}">
                <button type="submit">Lägg i varukorgen</button>
            </form>
        </li>
    </c:forEach>
</ul>

<p><a href="${pageContext.request.contextPath}/cart/view">Visa varukorg</a></p>
</body>
</html>
