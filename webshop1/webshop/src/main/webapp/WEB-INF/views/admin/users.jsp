<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head><title>Användare</title></head>
<body>

<h2>Användare</h2>

<p><a href="${pageContext.request.contextPath}/admin/users/new">+ Ny användare</a></p>

<table border="1" cellpadding="6" cellspacing="0">
    <tr>
        <th>ID</th>
        <th>Användarnamn</th>
        <th>Fullständigt namn</th>
        <th>E-post</th>
        <th>Aktiv</th>
        <th>Roller</th>
        <th>Åtgärder</th>
    </tr>

    <c:forEach var="u" items="${list}">
        <tr>
            <td>${u.id}</td>
            <td><c:out value="${u.username}"/></td>
            <td><c:out value="${u.fullName}"/></td>
            <td><c:out value="${u.email}"/></td>
            <td>${u.active}</td>
            <td>
                <c:forEach var="r" items="${u.roles}">
                    <span>[<c:out value="${r}"/>]</span>
                </c:forEach>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/admin/users/edit?id=${u.id}">Redigera</a> |
                <form method="post" action="${pageContext.request.contextPath}/admin/users/delete"
                      style="display:inline" onsubmit="return confirm('Vill du ta bort den här användaren?')">
                    <input type="hidden" name="id" value="${u.id}"/>
                    <button type="submit">Ta bort</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

<p>
    <a href="${pageContext.request.contextPath}/admin/products">Produkter</a> |
    <a href="${pageContext.request.contextPath}/admin/categories">Kategorier</a> |
    <a href="${pageContext.request.contextPath}/home">Startsida</a>
</p>

</body>
</html>
