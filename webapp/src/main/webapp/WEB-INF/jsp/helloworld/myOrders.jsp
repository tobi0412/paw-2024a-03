<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Mis Pedidos</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<body>
<%@ include file="AppBar.jsp" %>
    <c:if test="${dishes.size()==0}">
        <!--TODO: sacar el center-->
        <center>
        <h2>No se encontraron resultados</h2>
        <c:url var="goHome" value="/showDish" />
        </center>
    </c:if>


    <div class="list-group">
        <c:forEach var="order" items="${orders}">
            <c:url var="goToSelectedOrder" value="/selectedOrder/${order.id}" />
            <div class="product" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                <div class="d-flex w-100 justify-content-between">
                    <h5 class="mb-1">${order.getCookName}</h5>
                    <small>${order.date}</small>
                </div>
                <p class="mb-1">${order.getItems}</p>
                <small>${order.status}</small>
            </div>
        </c:forEach>
    </div>
</body>
</html>
