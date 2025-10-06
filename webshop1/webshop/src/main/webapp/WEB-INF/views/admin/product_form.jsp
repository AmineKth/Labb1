<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Produkt</title>
</head>
<body>

<h2>
    <c:if test="${empty p}">Ny</c:if>
    <c:if test="${not empty p}">Redigera</c:if>
    produkt
</h2>

<form method="post" action="${pageContext.request.contextPath}/admin/products/save">
    <!-- Dolt ID vid redigering -->
    <c:if test="${not empty p}">
        <input type="hidden" name="id" value="${p.id}">
    </c:if>

    <p>Namn:
        <input type="text" name="name" value="${p.name}" required>
    </p>

    <p>Beskrivning:
        <textarea name="description" rows="4" cols="40">${p.description}</textarea>
    </p>

    <p>Pris:
        <input type="number" step="0.01" name="price" value="${p.price}" required>
    </p>

    <p>Lager:
        <input type="number" name="stock" value="${p.stock}" required>
    </p>

    <p>Kategori:
        <select name="categoryId">
            <option value="">— Ingen vald —</option>
            <c:forEach var="c" items="${cats}">
                <option value="${c.id}"
                        <c:if test="${not empty p && p.categoryId == c.id}">selected</c:if>>
                    <c:out value="${c.name}"/>
                </option>
            </c:forEach>
        </select>
    </p>

    <p>Aktiv:
        <input type="checkbox" name="active"
               <c:if test="${empty p || p.active}">checked</c:if> >
    </p>

    <p>
        <button type="submit">Spara</button>
        <a href="${pageContext.request.contextPath}/admin/products">Avbryt</a>
    </p>
</form>

</body>
</html>
