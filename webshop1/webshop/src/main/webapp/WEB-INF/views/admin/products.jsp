<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Produkter</title>
</head>
<body>

<h2>Produkter</h2>

<p><a href="${pageContext.request.contextPath}/admin/products/new">+ Ny produkt</a></p>

<table border="1" cellpadding="6" cellspacing="0">
    <tr>
        <th>ID</th>
        <th>Namn</th>
        <th>Pris</th>
        <th>Lager</th>
        <th>Aktiv</th>
        <th>Åtgärder</th>
    </tr>

    <c:forEach var="p" items="${list}">
        <tr>
            <td>${p.id}</td>
            <td><c:out value="${p.name}"/></td>
            <td>${p.price}</td>
            <td>${p.stock}</td>
            <td>${p.active}</td>
            <td>
                <a href="${pageContext.request.contextPath}/admin/products/edit?id=${p.id}">Redigera</a> |

                <form method="post"
                      action="${pageContext.request.contextPath}/admin/products/delete"
                      style="display:inline"
                      onsubmit="return confirm('Ta bort?')">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit">Ta bort</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

<p>
    <a href="${pageContext.request.contextPath}/admin/categories">Kategorier</a> |
    <a href="${pageContext.request.contextPath}/home">Startsida</a>
</p>

</body>
</html>
