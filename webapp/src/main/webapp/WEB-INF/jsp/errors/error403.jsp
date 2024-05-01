<%@page contentType="text/html;charset=UTF-8"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error-403</title>
</head>
<body>
<div class="imagen-con-borde">
    <c:url var="error" value="/media/403-error.png" />
    <img src="${error}" alt="Error 403.">
</div>
<div>
    <h3>La página a la que ha intentado acceder es privada. Lamentamos los inconvenientes.</h3>
    <c:url var="goBack" value="/showDish"/>
    <a href="${goBack}">
        <button class="button">Volver al Inicio</button>
    </a>
</div>

</body>
</html>
