<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>


<html>

<head>
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>

    <title>LunchBox</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
<body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">

<div class="container-createDish">
    <h2>Registrarse</h2>
    <c:url value="/register" var="create"/>
    <form:form action="${create}" method="post" modelAttribute="userForm">
        <div class="row">
            <label for="first_name" class="form-label">
                Nombre:
                <form:input path="first_name" placeholder="Nombre" type="text" class="form-control"/>
            </label>
            <form:errors path="first_name" element="p" cssClass="error"/>
        </div>

        <div class="row">
            <label for="last_name" class="form-label">
                Apellido:
                <form:input path="last_name" placeholder="Apellido" type="text" class="form-control"/>
            </label>
            <form:errors path="last_name" element="p" cssClass="error"/>
        </div>


        <div class="row">
            <label for="mail">Mail:
                <form:input path="mail" placeholder="Mail" type="text"/>
            </label>
            <form:errors path="mail" element="p" cssClass="error"/>
        </div>


        <div class="row">
                <label for="phone">Teléfono:
                    <form:input path="phone" placeholder="Telefono" type="text"/>
                </label>
                <form:errors path="phone" element="p" cssClass="error"/>
        </div>

        <div class="row">
            <label for="phone">Contraseña:
                <form:input path="password" placeholder="Contraseña" type="password" class="form-control"/>
            </label>
            <form:errors path="password" element="p" cssClass="error"/>
        </div>

        <div class="row">
            <label for="phone">Repetir contraseña:
                <form:input path="repeatPassword" placeholder="Repetir contraseña" type="password" class="form-control"/>
            </label>
            <form:errors path="repeatPassword" element="p" cssClass="error"/>
        </div>

        <br/>
        <br/>
        <br/>

        <div class="row">
            <div class="position-relative">
                <div class="position-absolute top-50 start-50 translate-middle">
                    <input type="submit" class="button" value="Enviar">
                </div>
            </div>
        </div>
    </form:form>
</div>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>



