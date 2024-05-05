<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Mis Pedidos</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
    <c:if test="${orders.size()==0}">
        <div class="text-center">
            <div class="text-center">
                <h2>No tienes ninguna orden todavia</h2>
                <c:url var="goHome" value="/landing" />
                <a href="${goHome}">
                    <div class="col">
                        <button class="button2" style="margin-top:10px;">Volver al inicio</button>
                    </div>
                </a>
            </div>
        </div>
    </c:if>
<c:if test="${orders.size()!=0}">
<h4 style="text-align: center;">Mis pedidos</h4>
<div class="col-md-6 mx-auto" style="margin-top:20px">
    <div class="list-group">
        <c:forEach var="order" items="${orders}" varStatus="loop">
            <c:url var="goToSelectedOrder" value="/order/orderDetail/${order.id_order}" />
            <div class="product" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                <div class="d-flex w-100 justify-content-between">
                    <h5 class="mb-1">${chefs[loop.index].name}</h5>
                    <span class="badge rounded-pill bg-dark">${order.status}</span>
                    <small><fmt:formatDate value="${order.date}" pattern="HH:mm dd/MM/yyyy" /></small>
                </div>
                <c:forEach var="subItem" items="${order.details}">
                    <p> <b>${subItem.quantity}</b> ${subItem.dish_name}</p>
                </c:forEach>
                <c:if test="${order.status eq 'Pendiente de pago'}">
                    <c:url value="/profile/updateStatusPayment" var="reg"/>
                    <div class="col-md-6">
                        <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                            <input type="hidden" name="idDish" value="${order.id_order}">
                            <input type="hidden" name="newStatus" value="4">
                            <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Marcar como pago">
                        </form:form>
                        </div>
                    <div class="col-md-6">
                        <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                            <input type="hidden" name="idDish" value="${order.id_order}">
                            <input type="hidden" name="newStatus" value="2">
                            <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Cancelar pedido">
                        </form:form>
                    </div>
                </c:if>
            </div>
        </c:forEach>
    </div>
</div>
</c:if>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
</body>
</html>
