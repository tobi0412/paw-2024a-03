<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Detalles</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .header {
            transition: none !important;
        }

        .header:hover {
            transform: none !important;
            box-shadow: none !important;
        }
    </style>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
        <div class="col-md-6 mx-auto" style="margin-top:20px">
            <div class="list-group">
                <div class="product d-flex justify-content-center header" style="background-color: #5581cf; color: white">
                    <div class="d-flex w-100 justify-content-between" >
                        <div class="col-6" style="text-align: left">
                            <b><h5><spring:message code="order.saleDetail.dishName"/></h5></b>
                        </div>
                        <div class="col-3" style="text-align: left">
                            <b><h5><spring:message code="order.saleDetail.quantity"/></h5></b>
                        </div>
                        <div class="col-3" style="text-align: left">
                            <b><h5><spring:message code="order.saleDetail.total"/></h5></b>
                        </div>
                    </div>
                </div>
                <br/>
                <c:forEach var="order" items="${orderDetails}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${order.dish.id}" />
                    <div class="product d-flex justify-content-center" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <div class="col-6" style="text-align: left">
                                <h5 class="mb-1"><c:out value="${order.dishName}"/></h5>
                            </div>
                            <div class="col-3" style="text-align: left">
                                <h6><c:out value="${order.quantity}"/></h6>
                            </div>
                            <div class="col-3" style="text-align: left">
                                <h6>$<fmt:formatNumber value="${order.dish.price * order.quantity}" type="number"/></h6>
                            </div>
                        </div>
                    </div>
                </c:forEach>
                <br/>
                <br/>
                <c:url var="goBack" value="/chef/mySales/1/1"/>
                <div class="row">
                    <div class="position-relative">
                        <div class="position-absolute top-50 start-50 translate-middle">
                            <a href="${goBack}" >
                                <button class=" text-center mt-4" style="font-size:16px; font-weight: bold; color: #ff0101; background-color: transparent; border: none; cursor:pointer; width:min-content" ><u><spring:message  code="order.goBack"/></u></button>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
    </div>


        <c:if test="${not empty errorMessage}">
        <h2><c:out value="${errorMessage}"/></h2>
            <c:url var="goBack" value="/chef/mySales"/>
        <a href="${goBack}">
            <button><spring:message code="errors.backToHome"/></button>
        </a>
        </c:if>

        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
