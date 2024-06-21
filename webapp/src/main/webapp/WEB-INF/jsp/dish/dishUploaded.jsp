<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<html>

<head>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
<div class="container">
    <spring:message code="dish.dishUploaded.thankYou" var="thanks" />
    <h1 class="title"> <b>LunchBox</b></h1>
    <h3 class="subtitle"><c:out value="${thanks}"/></h3>
    <c:url var="backToHome" value="/" />
    <a href="${backToHome}">
        <button class="button"><spring:message code="dish.dishUploaded.gobacktohome"></button>
    </a>

</div>
</body>
</html>



</body>
</html>
