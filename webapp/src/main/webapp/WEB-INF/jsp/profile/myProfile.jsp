<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<html>
<head>
    <title>Mi Perfil</title>
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <style>
        body {
            font-family: 'Bitter', serif;
            background-color: #f9f9f9;
        }
        .container-profile {
            background: #ffffff;
            border-radius: 15px;
            padding: 20px;
            margin-top: 20px;
            margin-left: auto;
            margin-right: auto;
            box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            max-width: 800px; /* Ajuste del ancho máximo */
        }
        .profile-header {
            text-align: center;
            display: inline-block;
            margin-bottom: 20px;
        }
        .profile-image {
            max-width: 150px;
            height: 150px;
            border-radius: 50%;
            overflow: hidden;
            margin-right: 20px;
        }
        .profile-details {
            text-align: left;
            padding: 20px;
            color: #333333;
        }
        .badge-chemist {
            background-color: #fd0101;
            color: #ffffff;
            padding: 10px;
            border-radius: 10px;
            display: inline-block;
            margin-bottom: 10px;
        }
        .btn-custom {
            background-color: #fd0101;
            color: #ffffff;
            border: none;
            border-radius: 20px;
            padding: 10px 20px;
            margin: 10px 0;
        }
        .btn-custom:hover {
            background-color: #c80000;
        }
        .text-info {
            color: #ff0101;
        }
        .profile-content {
            display: flex;
            align-items: center;
        }
    </style>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container container-profile">
    <div class="profile-header">
        <h2>${currentUser.name}</h2>
        <c:if test="${currentUser.isChef == true}">
            <span class="badge badge-chemist"><spring:message code="profile.myProfile.chef"/></span>
        </c:if>
    </div>
    <div class="profile-content">
        <c:if test="${currentUser.isChef == true}">
            <div class="profile-image">
                <c:url value="/getImage/${currentUser.fkImage}" var="imageUrl" />
                <img src="${imageUrl}" alt="Imagen" style="width: 100%; height: auto; display: block;">
            </div>
        </c:if>
        <div class="profile-details">
            <div class="row">
                <h6 class="text-info"><b><spring:message code="profile.myProfile.email"/>:</b> ${currentUser.email}</h6>
            </div>
            <div class="row">
                <h6 class="text-info"><b><spring:message code="profile.myProfile.phone"/>:</b> ${currentUser.phoneNumber}</h6>
            </div>
            <c:if test="${currentUser.isChef == true}">
                <div class="row">
                    <h6 class="text-info"><b><spring:message code="profile.myProfile.address"/>:</b> ${currentUser.address}</h6>
                </div>
                <br/>
                <div class="row">
                    <h6 class="text-info">${currentUser.description}</h6>
                </div>
            </c:if>
        </div>
    </div>
    <br/>
    <div class="row text-center">
        <c:if test="${currentUser.isChef == true}">
            <div class="col-6">
                <div class="position-relative">
                    <c:url value="/profile/changePassword" var="changePassword" />
                    <a href="${changePassword}">
                        <button class="btn-custom btn-block"><spring:message code="profile.changePassword.changePassword"/></button>
                    </a>
                </div>
            </div>
            <div class="col-6">
                <div class="position-relative">
                    <c:url value="/profile/editChefProfile" var="editProf" />
                    <a href="${editProf}">
                        <button class="btn-custom btn-block"><spring:message code="profile.editChefProfile.editChefProfile"/></button>
                    </a>
                </div>
            </div>
        </c:if>
        <c:if test="${currentUser.isChef == false}">
            <div class="col-12">
                <div class="position-relative">
                    <c:url value="/profile/changePassword" var="changePassword" />
                    <a href="${changePassword}">
                        <button class="btn-custom btn-block"><spring:message code="profile.changePassword.changePassword"/></button>
                    </a>
                </div>
            </div>
        </c:if>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
