<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<html>

<head>
    <!--
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    -->
    <c:url var="loginCssUrl" value="/css/login.css" />
    <link href="${loginCssUrl}" rel="stylesheet"/>
    <title>LunchBox</title>

    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.1.3/css/bootstrap.min.css" integrity="sha384-MCw98/SFnGE8fJT3GXwEOngsV7Zt27NXFoaoApmYm81iuXoPkFOJwJ8ERdknLPMO" crossorigin="anonymous">

    <link rel="stylesheet" href="https://use.fontawesome.com/releases/v5.3.1/css/all.css" integrity="sha384-mzrmE5qonljUremFsqc01SB46JvROS7bZs3IO2EmfFsd15uHvIt+Y8vEf7N7fWAU" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
<div class="container">
    <div class="d-flex justify-content-center h-100">
        <div class="card">
            <div class="card-header">
                <h3>Iniciar Sesión</h3>
            </div>
            <div class="card-body">
                <c:url value="/loginUser" var="login"/>
                <form:form action="${login}" method="post" modelAttribute="loginForm">
                        <div class="row">
                            <label for="mail" class="form-label">
                                <div class="input-group-prepend">
                                    <span class="input-group-text"><i class="fas fa-envelope"></i></span>
                                    <form:input path="mail" placeholder="Mail" type="text" class="form-control"/>
                                </div>

                            </label>
                            <form:errors path="mail" element="p" cssClass="error"/>
                        </div>

                        <div class="row">
                            <label for="password" class="form-label">
                                <div class="input-group-prepend">
                                    <span class="input-group-text"><i class="fas fa-key"></i></span>
                                    <form:input path="password" placeholder="Contraseña" type="password" class="form-control"/>
                                </div>
                            </label>
                            <form:errors path="password" element="p" cssClass="error"/>
                        </div>

                    <div class="row">
                        <div class="position-relative">
                            <div class="position-absolute top-50 start-50 translate-middle">
                                <input type="submit" class="button" value="Enviar">
                            </div>
                        </div>
                    </div>
                </form:form>
            </div>
            <div class="card-footer">
                <div class="d-flex justify-content-center links">
                    <c:url var="register" value="/register"/>
                    <a href="${register}">
                        No tienes una cuenta? Registrate gratis!
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>

