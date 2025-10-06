<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!--
=============================================================================
warehouse/orders.jsp — Orderlista/packningssida för lagret (WAREHOUSE)
=============================================================================

Syfte
-----
• Lagerpersonal ska kunna se ordrar beroende på status (CREATED / PACKED / SHIPPED).
• Ordrar med status CREATED ska kunna ändras till PACKED via knappen "Pack".

Koppling till uppgiften (Vilken del?)
-------------------------------------
• Betyg 5:
- "Lagerpersonal ska kunna titta på ordrar och 'packa' dem." → Pack-knappen.
- Rollavgränsning (endast WAREHOUSE-roll) — denna sida ska skyddas via RoleFilter.
• Betyg 4:
- Statusuppdateringen (PACKED) sker på serversidan inom en transaktion
(WarehouseController → OrderDaoJdbc.updateStatus(tx,...)).

MVC-sammanhang
--------------
Controller: WarehouseController
- GET  /warehouse/orders?status=CREATED|PACKED|SHIPPED → hämtar listan (list, status)
- POST /warehouse/pack (id) → ändrar orderstatus till PACKED (transaktion)
View: Denna JSP (orders.jsp)
Model: Order (id, userId, total, createdAt, status)

Tekniska anteckningar
---------------------
• UTF-8 anges för att säkerställa stöd för svenska/andra språk.
• "status" och "list" sätts som request-attribut av controllern.
• När status = CREATED visas en "Pack"-knapp, annars inte.
• "Pack"-formuläret skickar POST till /warehouse/pack med id-parametern.
• URL:er byggs via ${pageContext.request.contextPath} för att vara stabila oavsett root-path.
• JSTL fmt-taglib kan senare användas för datum/talformattering.

Säkerhet
--------
• Denna sida ska endast vara tillgänglig för WAREHOUSE-rollen (RoleFilter).
• POST-förfrågningar (Pack) kan utökas med CSRF-skydd (token).
• 403-sidor/omdirigeringar kan anpassas via RoleFilter eller error-page.

Förslag på vidareutveckling
---------------------------
• Orderdetaljer i popup eller separat sida (artiklar, adress, anteckningar).
• Övergång till SHIPPED efter packning samt fält för spårningsnummer.
• Paginering/sortering/filtrering (datumintervall, användare, belopp).
• Möjlighet till flerval och massåtgärder för packning.
=============================================================================
-->

<html>
<head>
    <title>Lager - Ordrar</title>
</head>
<body>

<h2>Lager - Ordrar (Status: ${status})</h2>

<!-- Statusfilter -->
<p>
    Visa:
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=CREATED">CREATED</a> |
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=PACKED">PACKED</a> |
    <a href="${pageContext.request.contextPath}/warehouse/orders?status=SHIPPED">SHIPPED</a>
</p>

<!-- Ordertabell -->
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
