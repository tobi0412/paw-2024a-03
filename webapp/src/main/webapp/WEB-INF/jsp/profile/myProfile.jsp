<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<html>
<head>
    <title>Mi Perfil</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container-createDish">
    <h2>Mi Perfil</h2>
    <c:if test="${currentUser.is_chef == true}">
        <span class="badge rounded-pill text-center d-block mx-auto mb-2" style="width: fit-content; background-color: #fd0101">CHEF</span>
        <div style="max-width: 100%; height: 120px; overflow: hidden;">
            <c:url value="/getImage/${currentUser.fk_image}" var="imageUrl" />
            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
        </div>
    </c:if>
    <div class="row">
        <h6> <b>Nombre: </b> ${currentUser.name}</h6>
    </div>
    <div class="row">
        <h6><b>Mail: </b>${currentUser.email}</h6>
    </div>
    <div class="row">
        <h6><b>Telefono: </b>${currentUser.phone_number}</h6>
    </div>
    <c:if test="${currentUser.is_chef == true}">
        <div class="row">
            <h6> <b>Descripcion: </b> ${currentUser.description}</h6>
        </div>
        <div class="row">
            <h6><b>Direccion: </b>${currentUser.address}</h6>
        </div>
    </c:if>
        <div class="row text-center">
            <div class="position-relative">
                <c:url value="/profile/changePassword" var="changePassword" />
                <a href="${changePassword}">
                    <button class="button2">Cambiar Contraseña</button>
                </a>
            </div>
        </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
