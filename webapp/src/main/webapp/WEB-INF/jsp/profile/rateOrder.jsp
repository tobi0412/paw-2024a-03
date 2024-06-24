<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>

<head>
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>

    <title><spring:message code="profile.myOrders.rate"/></title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>

</head>
<style>
    .bi-star {
        cursor: pointer;
    }
</style>
<c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
<body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">

<div class="container" style="background-color: white; color: black; width: 60%">
    <c:if test="${order.rated == true}">
        <h2><spring:message code="profile.rateOrder.alreadyRated"/></h2>
        <hr>
        <c:url value="/profile/myOrders" var="goBack"/>
        <a href="${goBack}">
            <button style="font-size:16px; font-weight: bold; color: #ff0101; background-color: white; border: none; cursor:pointer;" >
                <u><spring:message code="order.goBack"/></u>
            </button>
        </a>
    </c:if>
    <c:if test="${order.rated == false}">
        <h2><spring:message code="profile.rateOrder.rateOrder"/></h2>
        <hr>
        <h4><spring:message arguments="${order.chef.name}" code="profile.rateOrder.howRate" htmlEscape="true"/></h4>
        <c:url value="/profile/myOrders/rateOrder/${order.idOrder}" var="rateLink"/>
        <form:form method="post" action="${rateLink}" modelAttribute="ratingForm">
            <div class="row">
                <div class="col text-center rating">
                    <form:input path="rating" type="hidden" id="rating" name="rating" value="0"/>
                    <p style="text-decoration: none; color: gold;">
                        <c:forEach var="i" begin="1" end="5">
                            <svg data-value="${i}" xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16" onclick="handleStarClick(${i})" style="cursor: pointer;">
                                <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                            </svg>
                        </c:forEach>
                    </p>
                </div>
            </div>
            <div class="row">
                <div class="col text-center">
                    <spring:message code="profile.rateOrder.next" var="placeholder" htmlEscape="true"/>
                    <form:textarea path="comment" id="comment" name="comment" rows="4" cols="50" placeholder="${placeholder}"/>
                </div>
            <div class="row">
                <div class="col text-center">
                <button class="button2 mx-auto mt-4" id="submitButton" style="display: none;"><spring:message code="profile.rateOrder.next"/></button>
                </div>
            </div>
        </form:form>

        <div class="row">
            <div class="col text-center">
                <c:url value="/profile/myOrders" var="goBack"/>
                <a href="${goBack}">
                    <button style="font-size:16px; font-weight: bold; color: #ff0101; background-color: white; border: none; cursor:pointer;" >
                        <u><spring:message code="dish.updateDish.cancel"/></u>
                    </button>
                </a>
            </div>
        </div>
    </c:if>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<script>
    document.querySelectorAll('.bi-star').forEach(star => {
        star.addEventListener('click', function() {
            const clickedValue = parseInt(this.getAttribute('data-value'));
            const stars = document.querySelectorAll('.bi-star');
            stars.forEach((star, index) => {
                if (index < clickedValue) {
                    star.innerHTML = `<path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>`;
                } else {
                    star.innerHTML = `<path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>`;
                }
            });
            document.getElementById('submitButton').style.display = 'block';
        });
    });

    function handleStarClick(value) {
        document.getElementById('rating').value = value;
        document.getElementById('submitButton').style.display = 'block';
    }
</script>
</body>
</html>



