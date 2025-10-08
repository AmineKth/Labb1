<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="sv">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${errorTitle != null ? errorTitle : 'Fel inträffade'}"/></title>
    <style>
        body {
            font-family: system-ui, sans-serif;
            background: #fafafa;
            color: #333;
            margin: 0;
            padding: 2rem;
        }
        .error-box {
            max-width: 500px;
            margin: 4rem auto;
            background: #fff;
            padding: 2rem;
            border-radius: 10px;
            box-shadow: 0 3px 8px rgba(0,0,0,0.1);
            text-align: center;
        }
        h1 { color: #c0392b; }
        a {
            color: #2c3e50;
            text-decoration: none;
            font-weight: bold;
        }
        a:hover { text-decoration: underline; }
    </style>
</head>
<body>
<div class="error-box">
    <h1><c:out value="${statusCode != null ? statusCode : 500}"/></h1>
    <p><c:out value="${errorMessage != null ? errorMessage : 'Ett oväntat fel inträffade.'}"/></p>
    <p><a href="${pageContext.request.contextPath}/home">Tillbaka till startsidan</a></p>
</div>
</body>
</html>
