<<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<html>
<head>
    <title>Kategorier</title>
</head>
<body>
<h2>Kategorier</h2>

<p><a href="${pageContext.request.contextPath}/admin/categories/new">+ Ny kategori</a></p>

<table border="1" cellpadding="6" cellspacing="0">
    <tr>
        <th>ID</th>
        <th>Namn</th>
        <th>Åtgärder</th>
    </tr>

    <c:forEach var="x" items="${list}">
        <tr>
            <td>${x.id}</td>
            <td><c:out value="${x.name}"/></td>
            <td>
                <a href="${pageContext.request.contextPath}/admin/categories/edit?id=${x.id}">Redigera</a>
                |
                <form method="post"
                      action="${pageContext.request.contextPath}/admin/categories/delete"
                      style="display:inline"
                      onsubmit="return confirm('Vill du ta bort den?')">
                    <input type="hidden" name="id" value="${x.id}">
                    <button type="submit">Ta bort</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

<p><a href="${pageContext.request.contextPath}/home">Startsida</a></p>
</body>
</html>
