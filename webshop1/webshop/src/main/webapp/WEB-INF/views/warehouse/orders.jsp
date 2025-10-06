<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Lager - Ordrar</title>
</head>
<body>

<h2>Lager - Ordrar (Status: ${status})</h2>

<p>
    Visa:
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=CREATED">CREATED</a> |
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=PACKED">PACKED</a> |
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=SHIPPED">SHIPPED</a>
</p>

<table border="1" cellpadding="6" cellspacing="0">
    <tr>
        <th>ID</th>
        <th>Användare</th>
        <th>Totalt</th>
        <th>Skapad</th>
        <th>Status</th>
        <th>Åtgärd</th>
    </tr>

    <c:forEach var="o" items="${list}">
        <tr>
            <td>${o.id}</td>
            <td>${o.userId}</td>
            <td>${o.total}</td>
            <td>${o.createdAt}</td>
            <td>${o.status}</td>
            <td>
                <!-- Endast när status = CREATED visas Pack-knappen -->
                <c:if test="${status == 'CREATED'}">
                    <form method="post" action="${pageContext.request.contextPath}/warehouse/pack" style="display:inline">
                        <input type="hidden" name="id" value="${o.id}">
                        <button type="submit">Pack</button>
                    </form>
                </c:if>

                <c:if test="${status == 'PACKED'}">
                    <form method="post" action="${pageContext.request.contextPath}/warehouse/ship" style="display:inline">
                        <input type="hidden" name="id" value="${o.id}">
                        <button type="submit">Ship</button>
                    </form>
                </c:if>

            </td>
        </tr>
    </c:forEach>
</table>

<p><a href="${pageContext.request.contextPath}/home">Startsida</a></p>
</body>
</html>
