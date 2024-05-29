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
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page" style="width:100%; height:100%; object-fit: cover;">
</div>
<div class="container">
    <div class="d-flex justify-content-center h-100">
        <div class="card">
            <div class="card-header">
                <h3><spring:message code="profile.changePassword.changePassword"/></h3>
            </div>
            <div class="card-body mx-auto">
                <c:url value="/profile/changePassword" var="updatePass"/>
                <form:form action="${updatePass}" method="post" modelAttribute="changePasswordForm">
                    <spring:message code="profile.changePassword.password" var="pass"/>
                    <div class="row">
                        <label for="password" class="form-label">
                            <spring:message code="profile.changePassword.newPassword"/>

                            <form:input path="password" placeholder="${pass}" type="password" class="form-control"/>
                        </label>
                        <form:errors path="password" element="p" cssClass="error"/>
                    </div>

                    <div class="row">
                        <label for="repeatPassword" class="form-label">
                            <spring:message code="profile.changePassword.repeatNewPassword"/>
                                <form:input path="repeatPassword" placeholder="${pass}" type="password" class="form-control"/>
                        </label>
                        <form:errors path="repeatPassword" element="p" cssClass="error"/>
                    </div>
                        <div class="row">
                            <div class="position-relative">
                                <div class="position-absolute top-50 start-50 translate-middle">
                                    <input type="submit" class="button2" style="width:min-content; padding: 10px 20px; font-size: 16px; font-weight: bold; color: #fff; background-color: #ff0101; border: none; border-radius: 5px; cursor: pointer; transition: background-color 0.3s ease;" value="<spring:message code="dish.createDish.send"/>">
                                </div>
                            </div>
                        </div>
                </form:form>
            </div>
        </div>
    </div>
</div>
</body>
</html>

