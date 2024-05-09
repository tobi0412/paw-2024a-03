<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Detalles</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
        <div class="col-md-6 mx-auto" style="margin-top:20px">
            <div class="list-group">
                <c:set var="totalPrice" value="0"/>
                <c:forEach var="order" items="${orderDetails}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${order.idDish}" />
                    <div class="product d-flex justify-content-center list-group-item list-group-item-action" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <h5 class="mb-1">${order.dishName}</h5>
                            <h6>Cantidad:${order.quantity}</h6>
                            <h6>$${order.dishPrice * order.quantity}</h6>
                            <c:set var="totalPrice" value="${totalPrice + (order.dishPrice * order.quantity)}" />
                        </div>
                    </div>
                </c:forEach>
                <h3>Total: $${totalPrice}</h3>
                <c:url var="goBack" value="/profile/myOrders/"/>
                <!--todo SACAR CENTER -->
                <center>
                    <a href="${goBack}">
                        <button class="button2 text-center mt-4" style="width:min-content">Volver</button>
                    </a>
                </center>
            </div>
    </div>


        <c:if test="${not empty errorMessage}">
        <h2>${errorMessage}</h2>
            <c:url var="goBack" value="/landing"/>
        <a href="${goBack}">
            <button>Volver al inicio</button>
        </a>
        </c:if>

        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
