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
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .row {
            --bs-gutter-x: none;
        }
        .header {
            transition: none !important;
        }
        .header:hover {
            transform: none !important;
            box-shadow: none !important;
        }
        .form-check-label h5 {
            display: inline;
        }
        .payment-methods {
            display: flex;
            flex-direction: column;
            gap: 1rem;
        }
    </style>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
<div class="row" style="text-align: center; margin-top: 35px">

    <h2><spring:message code="chefMenu.confirmedOrder.closeToOrder"/></h2>
</div>
<div class="row">
    <div class="col-1"></div>
    <div class="col-7">
        <h3><spring:message code="chefMenu.confirmedOrder.choosePaymentMethod"/></h3>
        <c:url value="/chefMenu/confirmedOrder/${order.idOrder}" var="baseUrl"/>
        <form id="paymentForm" method="get" action="<c:url value='/chefMenu/confirmedOrder/${order.idOrder}/${order.chef.cash ? 0 : 1}'/>">
            <div class="payment-methods">
                <c:if test="${order.chef.cash}">
                    <div class="form-check">
                        <input class="form-check-input" type="radio" name="paymentMethod" id="cash" value="0" checked onchange="updateFormAction('<c:out value='${order.idOrder}'/>','<c:out value='${baseUrl}'/>')">
                        <label class="form-check-label" for="cash">
                            <h5><spring:message code="chef.mySales.cash"/></h5>
                        </label>
                    </div>
                </c:if>
                <c:if test="${order.chef.transfer}">
                    <div class="form-check">
                        <input class="form-check-input" type="radio" name="paymentMethod" id="transfer" value="1" <c:if test="${!order.chef.cash}">checked</c:if> onchange="updateFormAction('<c:out value='${order.idOrder}'/>','<c:out value='${baseUrl}'/>')">
                        <label class="form-check-label" for="transfer">
                            <h5><spring:message arguments="${order.chef.cbu}" code="chefMenu.confirmedOrder.transferTo" htmlEscape="true"/></h5>
                        </label>
                    </div>
                </c:if>
                <c:if test="${!order.chef.cash && !order.chef.transfer}">
                    <p><spring:message code="confirmedOrder.qcy" htmlEscape="true"/></p>
                </c:if>
            </div>
            <button type="button" class="btn btn-primary mt-3" onclick="submitPaymentForm()"><spring:message code="chefMenu.confirmedOrder.confirm"/></button>
        </form>
        <hr/>
        <h4><spring:message arguments="${order.chef.address}" code="chefMenu.confirmedOrder.pickUpAt" htmlEscape="true"/></h4>
        <br/>
        <h4><spring:message code="chefMenu.confirmedOrder.confirmationByMail"/></h4>
    </div>
    <div class="col-3" style="margin-top:20px">
        <div class="product d-flex justify-content-center header" style="background-color: #5581cf; color: white">
            <div class="d-flex w-100 justify-content-between">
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
                            <h5 class="mb-1"><c:out value="${detail.dishName}"/></h5>
                        </div>
                        <div class="col-3">
                            <h6><c:out value="${detail.quantity}"/></h6>
                        </div>
                        <div class="col-2">
                            <h6>$<fmt:formatNumber value="${detail.dish.price * detail.quantity}" type="number"/></h6>
                        </div>
                        <c:set var="totalPrice" value="${totalPrice + (detail.dish.price * detail.quantity)}" />
                    </div>
                </div>
            </c:forEach>
            <h3 style="text-align: right">$<fmt:formatNumber value="${totalPrice}" type="number"/></h3>
        </div>
    </div>
    <div class="col-1"></div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<script>
    function updateFormAction(orderId, baseUrl) {
        const paymentMethodInput = document.querySelector('input[name="paymentMethod"]:checked');
        if (paymentMethodInput) {
            const paymentMethod = paymentMethodInput.value;
            const actionUrl = baseUrl + "/" + paymentMethod;
            console.log("Updated Action URL: ", actionUrl);
            document.getElementById('paymentForm').action = actionUrl;
        }
    }

    function submitPaymentForm() {
        const paymentForm = document.getElementById('paymentForm');
        if (paymentForm.action) {
            paymentForm.submit();
        } else {
            alert("<spring:message code='chefMenu.confirmedOrder.pleaseSelectPayment' />");
        }
    }
</script>
</body>
</html>
