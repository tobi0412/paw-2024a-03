<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

<head>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <%@ include file="favicon.jsp" %>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
<div class="container">
    <h1 class="title"> <b>LunchBox</b></h1>
    <h3 class="subtitle">El sitio para comprar comida sana y casera, como si fuera de la abuela.</h3>
    <c:url var="createDishURL" value="/dish/createDish" />
    <a href="${createDishURL}">
        <button class="button">Soy Cocinero</button>
    </a>
    <c:url var="showDishURL" value="/showDish" />
    <a href="${showDishURL}">
        <button class="button">Soy Comprador</button>
    </a>
</div>
</body>
</html>

