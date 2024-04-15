<%@page contentType="text/html;charset=UTF-8"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error-500</title>
</head>
<body>
<div class="imagen-con-borde">
    <c:url var="500-error" value="/media/500-error.png" />
    <img src="${500-error}" alt="Error 500.">
</div>
<div>
    <h3>Hemos tenido un problema con nuestros servidores. Lamentamos los inconvenientes.</h3>
    <c:url var="goBack" value="/showDish"/>
    <a href="${goBack}">
        <button class="button">Volver al Inicio</button>
    </a>
</div>

</body>
</html>
