<%@page contentType="text/html;charset=UTF-8"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error-404</title>
</head>
<body>
<div class="imagen-con-borde">
    <c:url var="405-error" value="/media/405-error.png" />
    <img src="${405-error}" alt="Error 405.">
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
