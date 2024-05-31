<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title><spring:message code="order.orderDetail.details"/></title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .row{
            --bs-gutter-x: none;
        }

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
<div class="row">
    <h2>Cada vez estas mas cerca de realizar tu pedido!</h2>
</div>
<div class="row">
    <div class="col-1"></div>
    <div class="col-7">
        <h3>
            Seleccione un metodo de pago:
        </h3>
        <c:if test="${order.chef.cash}">
            <h5>Efectivo</h5>
        </c:if>
        <c:if test="${order.chef.transfer}">
            <h5>Transferencia a ${order.chef.cbu}</h5>
        </c:if>
        <hr/>
        <h4> Retirar por <b>${order.chef.address}</b> </h4>
        <br/>
        <h4>Recibiras la confirmacion por mail cuando tu pedido este listo!</h4>
    </div>
    <div class="col-3" style="margin-top:20px">
        <div class="product d-flex justify-content-center header" style="background-color: #5581cf; color: white">
            <div class="d-flex w-100 justify-content-between" >
                <div class="col-7" style="text-align: left">
                    <b><h5><spring:message code="order.saleDetail.dishName"/></h5></b>
                </div>
                <div class="col-3" style="text-align: left">
                    <b><h5><spring:message code="order.saleDetail.quantity"/></h5></b>
                </div>
                <div class="col-2" style="text-align: left">
                    <b><h5><spring:message code="order.saleDetail.total"/></h5></b>
                </div>
            </div>
        </div>
        <br/>
        <div class="list-group">
            <c:set var="totalPrice" value="0"/>
            <c:forEach var="detail" items="${order.details}">
                <div class="product d-flex justify-content-center list-group-item list-group-item-action">
                    <div class="d-flex w-100 justify-content-evenly">
                        <div class="col-7" style="text-align: left;">
                            <h5 class="mb-1">${detail.dishName}</h5>
                        </div>
                        <div class="col-3">
                            <h6>${detail.quantity}</h6>
                        </div>
                        <div class="col-2">
                            <h6>$${detail.dish.price * detail.quantity}</h6>
                        </div>
                        <c:set var="totalPrice" value="${totalPrice + (detail.dish.price * detail.quantity)}" />
                    </div>
                </div>
            </c:forEach>
            <h3>Total: $${totalPrice}</h3>

        </div>
    </div>
    <div class="col-1"></div>
</div>


<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
