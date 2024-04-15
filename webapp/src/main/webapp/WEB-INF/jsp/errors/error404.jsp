<%@page contentType="text/html;charset=UTF-8"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error-404</title>
</head>
<body>
    <div class="imagen-con-borde">
        <c:url var="404-error" value="/media/404-error.png" />
        <img src="${404-error}" alt="Error 404.">
    </div>
    <div>
        <h3>La página solicitada no se ha encontrado. Lamentamos los inconvenientes</h3>
        <c:url var="goBack" value="/showDish"/>
        <a href="${goBack}">
            <button class="button">Volver al Inicio</button>
        </a>
    </div>

</body>
</html>
