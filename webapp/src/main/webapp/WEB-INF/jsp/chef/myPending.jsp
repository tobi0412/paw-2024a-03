<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Mis Ventas</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" integrity="sha512-Lxuvsmi4FHS0Ah1zHhlC0pQa4Z8bOZM/yFbJdUdHpddc/HNzAj8tQbP1Q7ysqu7v1GZUuKg67hGmNk0Lh6WtcQ==" crossorigin="anonymous" referrerpolicy="no-referrer" />
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>

<h4 style="text-align: center;">Pedidos recibidos</h4>
<div class="col-md-6 mx-auto" style="margin-top:20px">
    <c:if test="${sales.size() == 0}">
        <div class="text-center">
            <h2>No tienes pedidos pendientes de confirmacion</h2>
            <c:url var="goHome" value="/landing" />
            <a href="${goHome}">
                <div class="col">
                    <button class="button2" style="width:80%; margin-top:10px;">Volver al inicio</button>
                </div>
            </a>
        </div>
    </c:if>
</div>
<div class="row">
        <div class="col-md-8">
            <div class="list-group">
                <h4>Pedidos pendientes a confirmacion</h4>
                <c:forEach var="sale" items="${sales}" varStatus="loop">
                    <c:url var="goToSelectedOrder" value="/order/saleDetail/${sale.id_order}" />
                    <div class="product" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <h5 class="mb-1">${sale.client.name}</h5>
                            <small>${sale.date}</small>
                        </div>
                        <h6>Platos pedidos: </h6>
                        <c:forEach var="subItem" items="${sale.details}">
                            <p> <b>${subItem.quantity}</b> ${subItem.dish_name}</p>
                        </c:forEach>
                        <div class="row">
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment" var="reg"/>
                                <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                                    <input type="hidden" name="idDish" value="${sale.id_order}">
                                    <input type="hidden" name="newStatus" value="2">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Aceptar pedido">
                                </form:form>
                            </div>
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment" var="reg"/>
                                <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                                    <input type="hidden" name="idDish" value="${sale.id_order}">
                                    <input type="hidden" name="newStatus" value="3">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Rechazar pedido">
                                </form:form>
                            </div>
                        </div>
                    </div>
                </c:forEach>

            </div>
        </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
</body>
</html>
