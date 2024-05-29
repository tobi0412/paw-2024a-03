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

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">


    <link rel="stylesheet" href="https://use.fontawesome.com/releases/v5.3.1/css/all.css" integrity="sha384-mzrmE5qonljUremFsqc01SB46JvROS7bZs3IO2EmfFsd15uHvIt+Y8vEf7N7fWAU" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>

<body>
    <div class="imagen-con-borde">
        <c:url var="landingImg" value="/media/landingPhoto.png" />
        <img src="${landingImg}" alt="Imagen de la landing page" style="width:100%; height:100%; object-fit: cover;">
    </div>
    <div class="container">
        <spring:message code="main.login.login" var="login"/>
        <div class="d-flex justify-content-center h-100">
            <div class="card">
                <div class="card-header">
                    <h3>${login}</h3>
                </div>
                <div class="card-body">
                    <c:url value="/login" var="login"/>
                    <form action="${login}" method="post" >

                        <div class="row">
                            <label id="errorLabel" class="form-lable" style="color: red; display: none">
                                <spring:message code="main.login.error" var="error"/>
                                <span>${error}</span>
                            </label>
                        </div>
                        <div class="row">
                            <label class="form-label">
                                <div class="input-group-prepend">
                                    <spring:message code="main.login.email" var="mail"/>
                                    <input name="mail" placeholder="${mail}" type="text" class="form-control"/>
                                </div>
                            </label>
                        </div>

                        <div class="row">
                            <label class="form-label">
                                <div class="input-group">
                                    <spring:message code="main.login.password" var="password"/>
                                    <input name="password" id="passwordInput" placeholder="${password}" type="password" class="form-control"/>
                                    <button type="button" id="showPasswordBtn" class="btn btn-outline-secondary"><i class="fas fa-eye"></i></button>
                                </div>
                            </label>
                        </div>
                        <label>
                            <input type="checkbox" name="rememberme" />
                            <spring:message code="main.login.remember"/>
                        </label>
                        <div class="row">
                            <div class="d-flex justify-content-center">
                                <spring:message code="main.login.login" var="login1"/>
                                <input type="submit" class="button2" style="width:min-content; padding: 10px 20px; font-size: 16px; font-weight: bold; color: #fff; background-color: #ff0101; border: none; border-radius: 5px; cursor: pointer; transition: background-color 0.3s ease;" value="${login1}">
                            </div>
                        </div>
                    </form>

                </div>
                <div class="card-footer">
                    <div class="d-flex justify-content-center links">
                        <c:url var="register" value="/register"/>
                        <a href="${register}">
                            <spring:message code="main.login.register"/>

                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        // Mostrar/ocultar contraseña
        var passwordInput = document.getElementById("passwordInput");
        var showPasswordBtn = document.getElementById("showPasswordBtn");

        passwordInput.type = "password"; // Por defecto, la contraseña está oculta

        showPasswordBtn.addEventListener("click", function() {
            if (passwordInput.type === "password") {
                passwordInput.type = "text"; // Si está oculta, mostrarla
            } else {
                passwordInput.type = "password"; // Si está visible, ocultarla
            }
        });

        // Mostrar mensaje de error si la URL contiene ?error
        var urlParams = new URLSearchParams(window.location.search);
        if (urlParams.has('error')) {
            var errorLabel = document.getElementById("errorLabel");
            errorLabel.style.display = "block";
        }
    });
</script>
</body>
</html>
