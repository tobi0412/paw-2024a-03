<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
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
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .error {
            color: red;
            margin-top: 10px;
        }
        .button2 {
            width: min-content;
            padding: 10px 20px;
            font-size: 16px;
            font-weight: bold;
            color: #fff;
            background-color: #ff0101;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            transition: background-color 0.3s ease;
        }
        .button2:hover {
            background-color: #d10000;
        }
        .card {
            width: 100%;
            max-width: 400px;
            height: 100%;
            max-height: 600px;
            margin: 20px;
        }
    </style>
</head>

<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page" style="width:100%; height:100%; object-fit: cover;">
</div>
<div class="container mt-5">
    <div class="d-flex justify-content-center">
        <div class="card">
            <div class="card-header">
                <h3 class="text-center"><spring:message code="profile.changePassword.changePassword"/></h3>
            </div>
            <div class="card-body">
                <c:url value="/profile/changePassword" var="updatePass"/>
                <form:form action="${updatePass}" method="post" modelAttribute="changePasswordForm">
                    <div class="form-group">
                        <label for="password" class="form-label">
                            <spring:message code="profile.changePassword.newPassword" htmlEscape="true"/>
                            <spring:message code="main.createUser.password1" var="password" htmlEscape="true"/>
                            <form:input path="password" placeholder="${password}" type="password" class="form-control"/>
                        </label>
                        <form:errors path="password" element="p" cssClass="error"/>
                    </div>
                    <div class="form-group">
                        <label for="repeatPassword" class="form-label">
                            <spring:message code="profile.changePassword.repeatNewPassword"/>
                            <spring:message code="main.createUser.rpassword1" var="rpassword"/>
                            <form:input path="repeatPassword" placeholder="${rpassword}" type="password" class="form-control"/>
                        </label>
                        <form:errors path="repeatPassword" element="p" cssClass="error"/>
                        <form:errors  element="p" cssClass="error"/>
                    </div>
                    <div class="d-flex justify-content-center mt-4">
                        <input type="submit" class="button2" value="<spring:message code="profile.changePass.save"/>">
                    </div>
                </form:form>
                <div class="row">
                    <div class="col text-center">
                        <c:url value="/profile/myProfile" var="goBack"/>
                        <a href="${goBack}">
                            <button style="font-size:16px; font-weight: bold; color: #ff0101; background-color: white; border: none; cursor:pointer;" >
                                <u><spring:message code="dish.updateDish.cancel"/></u>
                            </button>
                        </a>
                    </div>
                </div>
            </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>
