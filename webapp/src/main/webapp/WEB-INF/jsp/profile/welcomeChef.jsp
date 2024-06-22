<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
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
    <spring:message code="main.welcomeChef.welcome" var="welcome"/>
    <spring:message code="main.welcomeChef.msg" var="msg"/>
    <spring:message code="main.welcomeChef.login" var="loginMsg"/>

    <div class="d-flex justify-content-center h-100">
<%--        <h1>exito</h1>--%>
<%--        <div class="card">--%>
<%--            <div class="card-header">--%>
<%--                <h3>${welcome}</h3>--%>
<%--            </div>--%>
<%--            <div class="card-body">--%>
<%--                <h5>${msg}</h5>--%>
<%--                <br/>--%>
<%--                <c:url var="login" value="/logout"/>--%>
<%--                <a href="${login}">--%>
<%--                    <button type="button" class="w-100 button">--%>
<%--                        ${loginMsg}--%>
<%--                    </button>--%>
<%--                </a>--%>
<%--            </div>--%>
<%--        </div>--%>
        <c:url var="goHome" value="/"/>
        <a href="${goHome}">
            <button type="button" class="w-100 button">
                <spring:message code="profile.myOrders.backToHome"/>
            </button>
        </a>
    </div>
</div>


</body>
</html>
