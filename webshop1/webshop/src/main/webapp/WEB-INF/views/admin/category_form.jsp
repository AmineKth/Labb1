<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<html>
<head>
    <title>Kategori</title>
</head>
<body>

<h2>
    <c:if test="${empty cat}">Ny</c:if>
    <c:if test="${not empty cat}">Redigera</c:if>
    kategori
</h2>

<form method="post" action="${pageContext.request.contextPath}/admin/categories/save">

    <!-- Om i redigeringsläge, inkludera befintligt kategori-ID som dolt fält -->
    <c:if test="${not empty cat}">
        <input type="hidden" name="id" value="${cat.id}">
    </c:if>

    <p>Namn:
        <input type="text" name="name" value="${cat.name}" required>
    </p>

    <p>
        <button type="submit">Spara</button>
        <a href="${pageContext.request.contextPath}/admin/categories">Avbryt</a>
    </p>

</form>
</body>
</html>
