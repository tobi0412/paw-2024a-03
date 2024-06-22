<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title><spring:message code="order.orderDetail.details"/></title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <link  href="https://cdnjs.cloudflare.com/ajax/libs/twitter-bootstrap/5.2.3/css/bootstrap.min.css" rel="stylesheet"><!-- Bootstrap is required -->
    <link  href="https://cdn.jsdelivr.net/npm/bootstrap-steps@%5E1.0/dist/bootstrap-steps.min.css" rel="stylesheet">
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .row {
            --bs-gutter-x: none;
        }

        .header {
            background-color: #5581cf;
            color: white;
            padding: 10px;
            margin-bottom: 0;
        }

        .header h5 {
            margin: 0;
            color: white;
            line-height: 1.5;
        }

        .header:hover {
            transform: none !important;
            box-shadow: none !important;
        }

        .list-group-item {
            border-top: none;
            border-left: none;
            border-right: none;
        }

        .col-3-padding {
            padding-right: 20px;
        }

        .header h5 {
            margin: 0;
        }

        .col-2 {
            text-align: right;
        }

        .button-outline {
            padding: 8px 16px;
            font-size: 16px;
            font-weight: bold;
            color: #ff0101;
            background-color: #fff !important;
            border-color: #ff0101;
            border-radius: 5px !important;
            cursor: pointer;
        }
    </style>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
<div class="row">
    <div class="col-3 col-3-padding">
        <div class="card" style="margin:20px;">
            <c:url var="goToChef" value="/chefMenu/${order.chef.id}" />
            <div class="card-body text-center" onclick="window.location='${goToChef}'" style="cursor:pointer">
                <h2 class="card-title"><spring:message arguments="${order.chef.name}" code="order.orderDetail.chef"/></h2>
                <c:url value="/getImage/${order.chef.fkImage}" var="chefImageUrl" />
                <img src="${chefImageUrl}" class="img-fluid mb-3" alt="Foto de Perfil" style="width: 150px; height: 150px;">
                <p><c:out value="${order.chef.description}"/></p>
                <hr/>
                <h5><b><c:out value="${order.chef.address}"/></b></h5>
            </div>
        </div>
    </div>
    <!--
        Pendiente de confirmación: 1
        Confirmado: 3
        Pago realizado: 4
        listo para retirar: 5
        Finalizado: 6
     -->
    <div class="col-6" style="margin-top:20px">
        <div class="row">
            <ul class="steps">
                <!-- Pendiente de confirmacion -->
                <c:if test="${order.status.code eq 2}">
                    <li class="step step-active">
                        <div class="step-content">
                            <span class="step-circle">1</span>
                            <span class="step-text" style="width: 85px"><spring:message code="order.orderDetail.Pending"/></span>
                        </div>
                    </li>
                    <li class="step">
                        <div class="step-content">
                            <span class="step-circle">2</span>
                            <span class="step-text" style="width: 75px; align-content: center"><spring:message code="order.orderDetail.Pickup"/></span>

                        </div>
                    </li>
                    <li class="step">
                        <div class="step-content">
                            <span class="step-circle">3</span>
                            <span class="step-text"><spring:message code="order.orderDetail.Finished"/></span>
                        </div>
                    </li>
                </c:if>
                <c:if test="${order.status.code eq 3}">
                    <h5 class="step-text" style="color:red;"><spring:message code="order.orderDetail.Rejected"/></h5>
                </c:if>
                <!-- Confirmado -->
                <c:if test="${order.status.code eq 4}">
                    <li class="step step-success">
                        <div class="step-content">
                        <span class="step-circle">1</span>
                        <span class="step-text" style="width: 90px; padding-right: 5px;"><spring:message code="order.orderDetail.Confirmed"/></span>
                    </div>
                    </li>
                    <li class="step step-active">
                        <div class="step-content">
                            <span class="step-circle">2</span>
                            <span class="step-text" style="width: 110px; align-content: center"><spring:message code="order.orderDetail.Cooking"/></span>
                        </div>
                    </li>
                    <li class="step">
                        <div class="step-content">
                            <span class="step-circle">3</span>
                            <span class="step-text"><spring:message code="order.orderDetail.Finished"/></span>
                        </div>
                    </li>
                </c:if>
                <!-- Listo para retirar -->
                <c:if test="${order.status.code eq 5}">
                    <li class="step step-success">
                        <div class="step-content">
                            <span class="step-circle">1</span>
                            <span class="step-text" style="width: 85px"><spring:message code="order.orderDetail.Confirmed"/></span>
                        </div>
                    </li>
                    <li class="step step-success">
                        <div class="step-content">
                            <span class="step-circle">2</span>
                            <span class="step-text" style="width: 75px; align-content: center"><spring:message code="order.orderDetail.Pickup"/></span>
                        </div>
                    </li>
                    <li class="step step-active">
                        <div class="step-content">
                            <span class="step-circle">3</span>
                            <span class="step-text"><spring:message code="order.orderDetail.Finished"/></span>
                        </div>
                    </li>
                </c:if>
                <!-- Finalizado -->
                <c:if test="${order.status.code >= 6}">
                    <li class="step step-success">
                        <div class="step-content">
                            <span class="step-circle">1</span>
                            <span class="step-text" style="width: 85px"><spring:message code="order.orderDetail.Confirmed"/></span>
                        </div>
                    </li>
                    <li class="step step-success">
                        <div class="step-content">
                            <span class="step-circle">2</span>
                            <span class="step-text" style="width: 75px; align-content: center"><spring:message code="order.orderDetail.Pickup"/></span>
                        </div>
                    </li>
                    <li class="step step-success">
                        <div class="step-content">
                            <span class="step-circle">3</span>
                            <span class="step-text"><spring:message code="order.orderDetail.Finished"/></span>
                        </div>
                    </li>
                </c:if>
            </ul>
        </div>
        <div class="row">
            <div class="product d-flex justify-content-center header">
                <div class="d-flex w-100 justify-content-between">
                    <div class="col-7" style="text-align: left">
                        <h5><spring:message code="order.saleDetail.dishName"/></h5>
                    </div>
                    <div class="col-3" style="text-align: left">
                        <h5><spring:message code="order.saleDetail.quantity"/></h5>
                    </div>
                    <div class="col-2">
                        <h5><spring:message code="order.saleDetail.subtotal"/></h5>
                    </div>
                </div>
            </div>
            <div class="list-group">
                <c:set var="totalPrice" value="0"/>
                <c:forEach var="order" items="${orderDetails}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${order.dish.id}" />
                    <div class="product d-flex justify-content-center list-group-item list-group-item-action" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <div class="col-7" style="text-align: left;">
                                <h5 class="mb-1"><c:out value="${order.dishName}"/></h5>
                            </div>
                            <div class="col-3">
                                <h6><c:out value="${order.quantity}"/></h6>
                            </div>
                            <div class="col-2">
                                <h6>$<fmt:formatNumber value="${order.dish.price * order.quantity}" type="number"/> </h6>
                            </div>
                            <c:set var="totalPrice" value="${totalPrice + (order.dish.price * order.quantity)}" />
                        </div>
                    </div>
                </c:forEach>
                <h3 style="text-align: right;"><spring:message code="order.orderDetail.total"/> $<fmt:formatNumber value="${totalPrice}" type="number"/></h3>
                <c:url var="goBack" value="/profile/myOrders/"/>
                <div class="row">
                    <div class="position-relative">
                        <div class="position-absolute top-50 start-50 translate-middle">
                            <a href="${goBack}">
                                <button class="button-outline text-center mt-4"><spring:message code="order.orderDetail.backToMyOrders"/></button>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="col-3" style="margin-top: 20px; padding-left: 20px; padding-right: 20px;">
        <div class="card">
            <h4 style="text-align: center; margin-top: 10px" ><spring:message code="order.orderDetail.paymentMethod"/></h4>
            <div class="card-body text-center">
                <c:if test="${order.paymentMethod.code == 1}">
                    <h6><spring:message code="order.orderDetail.cash"/></h6>
                </c:if>
                <c:if test="${order.paymentMethod.code == 2}">
                    <h6><spring:message code="order.orderDetail.transfer"/></h6>
                    <br/>
                    <c:if test="${order.paid == true}">
                        <p><b><spring:message code="order.orderDetail.isPaid"/></b></p>
                    </c:if>
                    <c:if test="${order.status.code eq 2}">
                        <h6><spring:message code="order.orderDetail.cantPay"/></h6>
                    </c:if>
                    <c:if test="${order.status.code eq 4}">
                        <h6>${order.chef.cbu}</h6>
                        <c:if test="${order.paid == false}">
                            <p><spring:message code="order.orderDetail.isNotPaid"/></p>
                            <c:url value="/order/orderDetail/${order.idOrder}" var="reg"/>
                            <form:form action="${reg}" method="post" modelAttribute="UploadPaymentForm" enctype="multipart/form-data">
                                <div class="row">
                                    <label for="image"><spring:message code="dish.createDish.photo"/></label>
                                    <form:input path="image" id="image" name="image" type="file" accept=".jpg, .jpeg, .png"/>
                                    <form:errors path="image" element="p" cssClass="error" />
                                </div>
                                <div class="row">
                                    <div class="col text-center">
                                        <input type="submit" class="button2 mt-5" value=<spring:message code="order.orderDetail.upload"/>>
                                    </div>
                                </div>
                            </form:form>
                        </c:if>
                    </c:if>
                </c:if>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
</body>
</html>
