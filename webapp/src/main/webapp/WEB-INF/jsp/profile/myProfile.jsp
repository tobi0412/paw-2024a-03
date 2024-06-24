<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<html>
<head>
    <title><spring:message code="components.AppBar.myProfile"/></title>
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <style>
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
        .profile-content {
            display: flex;
            align-items: center;
        }
    </style>
</head>
<c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
<body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">
<%@ include file="../components/AppBar.jsp" %>

<div class="container container-profile">
    <div class="profile-header">
        <h2><c:out value="${currentUser.name}"/></h2>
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
            <ul class="list-group list-group-flush">
            <li class="list-group-item">

                <h6><b>
<%--                    <spring:message code="profile.myProfile.email"/>--%>
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-envelope" viewBox="0 0 16 16">
                        <path d="M0 4a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2zm2-1a1 1 0 0 0-1 1v.217l7 4.2 7-4.2V4a1 1 0 0 0-1-1zm13 2.383-4.708 2.825L15 11.105zm-.034 6.876-5.64-3.471L8 9.583l-1.326-.795-5.64 3.47A1 1 0 0 0 2 13h12a1 1 0 0 0 .966-.741M1 11.105l4.708-2.897L1 5.383z"/>
                    </svg>
                    </b>  <c:out value="${currentUser.email}"/>
                </h6>
            </li>
            <li class="list-group-item">
                <h6><b>
<%--                    <spring:message code="profile.myProfile.phone"/>--%>
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-telephone-fill" viewBox="0 0 16 16">
                        <path fill-rule="evenodd" d="M1.885.511a1.745 1.745 0 0 1 2.61.163L6.29 2.98c.329.423.445.974.315 1.494l-.547 2.19a.68.68 0 0 0 .178.643l2.457 2.457a.68.68 0 0 0 .644.178l2.189-.547a1.75 1.75 0 0 1 1.494.315l2.306 1.794c.829.645.905 1.87.163 2.611l-1.034 1.034c-.74.74-1.846 1.065-2.877.702a18.6 18.6 0 0 1-7.01-4.42 18.6 18.6 0 0 1-4.42-7.009c-.362-1.03-.037-2.137.703-2.877z"/>
                    </svg>
                    </b>  <c:out value="${currentUser.phoneNumber}"/>
                </h6>
            </li>
            <c:if test="${currentUser.isChef == true}">
                <li class="list-group-item">
                        <h6><b>
    <%--                        <spring:message code="profile.myProfile.address"/>--%>
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-geo-alt-fill" viewBox="0 0 16 16">
                                <path d="M8 16s6-5.686 6-10A6 6 0 0 0 2 6c0 4.314 6 10 6 10m0-7a3 3 0 1 1 0-6 3 3 0 0 1 0 6"/>
                            </svg>
                            </b>  <c:out value="${currentUser.address}"/>
                        </h6>
                </li>
                <li class="list-group-item">
                    <h6><c:out value="${currentUser.description}"/></h6>
                </li>
                <br/>
                <h5><spring:message code="profile.registerChef.paymentMethods"/></h5>

                <c:if test="${currentUser.cash == true}">
                    <li class="list-group-item">
                        <h6>
                            <spring:message code="profile.registerChef.cash"/>
                        </h6>
                    </li>
                    <br/>
                </c:if>

                <c:if test="${currentUser.transfer == true}">
                    <li class="list-group-item">
                        <h6>
                            <spring:message code="profile.registerChef.transfer"/>  <c:out value="${currentUser.cbu}"/>
                        </h6>
                    </li>
                    <br/>
                </c:if>

            </c:if>
            </ul>
        </div>
    </div>
    <br/>
    <div class="row text-center">

            <div class="col-6">
                <div class="position-relative">
                    <c:url value="/profile/changePassword" var="changePassword" />
                    <a href="${changePassword}" style="text-decoration: none">
                        <button class="button2"><spring:message code="profile.changePassword.changePassword"/></button>
                    </a>
                </div>
            </div>
            <div class="col-6">
                <c:if test="${currentUser.isChef == true}">
                    <div class="position-relative">
                        <c:url value="/profile/editChefProfile" var="editProf" />
                        <a href="${editProf}" style="text-decoration: none">
                            <button class="button2">
                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-pencil-square" viewBox="0 0 16 16">
                                    <path d="M15.502 1.94a.5.5 0 0 1 0 .706L14.459 3.69l-2-2L13.502.646a.5.5 0 0 1 .707 0l1.293 1.293zm-1.75 2.456-2-2L4.939 9.21a.5.5 0 0 0-.121.196l-.805 2.414a.25.25 0 0 0 .316.316l2.414-.805a.5.5 0 0 0 .196-.12l6.813-6.814z"/>
                                    <path fill-rule="evenodd" d="M1 13.5A1.5 1.5 0 0 0 2.5 15h11a1.5 1.5 0 0 0 1.5-1.5v-6a.5.5 0 0 0-1 0v6a.5.5 0 0 1-.5.5h-11a.5.5 0 0 1-.5-.5v-11a.5.5 0 0 1 .5-.5H9a.5.5 0 0 0 0-1H2.5A1.5 1.5 0 0 0 1 2.5z"/>
                                </svg>
                                <spring:message code="profile.editChefProfile.editChefProfile"/>
                            </button>
                        </a>
                    </div>
                </c:if>
                <c:if test="${currentUser.isChef == false}">
                    <div class="position-relative">
                        <c:url value="/profile/editUserProfile" var="editUProf" />
                        <a href="${editUProf}" style="text-decoration: none">
                            <button class="button2">
                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-pencil-square" viewBox="0 0 16 16">
                                    <path d="M15.502 1.94a.5.5 0 0 1 0 .706L14.459 3.69l-2-2L13.502.646a.5.5 0 0 1 .707 0l1.293 1.293zm-1.75 2.456-2-2L4.939 9.21a.5.5 0 0 0-.121.196l-.805 2.414a.25.25 0 0 0 .316.316l2.414-.805a.5.5 0 0 0 .196-.12l6.813-6.814z"/>
                                    <path fill-rule="evenodd" d="M1 13.5A1.5 1.5 0 0 0 2.5 15h11a1.5 1.5 0 0 0 1.5-1.5v-6a.5.5 0 0 0-1 0v6a.5.5 0 0 1-.5.5h-11a.5.5 0 0 1-.5-.5v-11a.5.5 0 0 1 .5-.5H9a.5.5 0 0 0 0-1H2.5A1.5 1.5 0 0 0 1 2.5z"/>
                                </svg>
                                <spring:message code="profile.editChefProfile.editChefProfile"/>
                            </button>
                        </a>
                    </div>
                </c:if>
            </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
