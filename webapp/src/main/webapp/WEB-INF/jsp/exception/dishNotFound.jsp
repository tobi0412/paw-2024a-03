<%@page contentType="text/html;charset=UTF-8"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>

    <style>
        body {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
            background-color: #f8f9fa;
        }
        .cont {
            text-align: center;
        }
        .imagen-con-borde img {
            max-width: 60%;
            max-height: 60%;
            display: block;
            margin: 0 auto;
        }
    </style>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title><spring:message code="errors.dishNotFound"/></title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" integrity="sha512-Lxuvsmi4FHS0Ah1zHhlC0pQa4Z8bOZM/yFbJdUdHpddc/HNzAj8tQbP1Q7ysqu7v1GZUuKg67hGmNk0Lh6WtcQ==" crossorigin="anonymous" referrerpolicy="no-referrer" />
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<div class="row">
    <div  style="margin:40px">
        <h3><spring:message code="exception.dishNotFound"/></h3>
        <c:url var="goBack" value="/"/>
        <a href="${goBack}">
            <button class="button"><spring:message code="errors.backToHome"/></button>
        </a>
    </div>
</div>
    <div class="imagen-con-borde">
        <br/>
        <br/>
        <br/>

        <c:url var="err" value="/media/404-error.png" />
        <img src="${err}" alt="Error 404.">
    </div>




</body>
</html>
