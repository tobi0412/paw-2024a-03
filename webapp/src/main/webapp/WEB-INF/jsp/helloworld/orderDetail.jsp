<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Detalles</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<body>
<div class="container product-card">
    <div class="row">
        <c:if test="${empty errorMessage}">
        <div class="col-md-6">

            <div class="list-group">
                <c:forEach var="order" items="${orderDetails}">
                    <c:url var="goToSelectedOrder" value="/selectedOrder/${order.id_dish}" />
                    <div class="product" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <h5 class="mb-1">${order.dish_name}</h5>
                            <small>${order.dish_price}</small>
                        </div>
                        <p class="mb-1">${order.quantity}</p>
                    </div>
                </c:forEach>
            </div>

    </div>
    <div class="row mt-4">
        <div class="col">
            <c:url var="goBack" value="/showDish"/>
            <a href="${goBack}">
                <button class="w-100 button">Volver</button>
            </a>
        </div>

        </c:if>
        <c:if test="${not empty errorMessage}">
        <h2>${errorMessage}</h2>
            <c:url var="goBack" value="/showDish"/>
        <a href="${goBack}">
            <button>Volver al inicio</button>
        </a>
        </c:if>
</body>
</html>
