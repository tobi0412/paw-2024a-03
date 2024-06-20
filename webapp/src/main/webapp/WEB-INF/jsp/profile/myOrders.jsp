<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title><spring:message code="components.AppBar.myOrders"/></title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet">
<%--    <link href="https://getbootstrap.com/docs/5.2/assets/css/docs.css" rel="stylesheet">--%>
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
    <c:if test="${empty orders}">
        <div class="text-center">
            <div class="text-center">
                <h2><spring:message code="profile.myOrders.noOrdersYet"/></h2>
                <c:url var="goHome" value="/" />
                <a href="${goHome}">
                    <div class="col">
                        <button class="button2" style="margin-top:10px;"><spring:message code="profile.myOrders.backToHome"/></button>
                    </div>
                </a>
            </div>
        </div>
    </c:if>
<c:if test="${not empty orders}">
<h4 class="text-center"><spring:message code="profile.myOrders.myOrders"/></h4>
    <div class="row">
        <div class="col-1"></div>
        <div class="col-10 mx-auto" style="margin-top:20px;">
            <div class="list-group">
        <div class="product list-group-item list-group-item-action header" style="height:60px; background-color: #5581cf; color: white">
            <div class="d-flex w-100 justify-content-between">
                <div class="col-4">
                    <h4><b><spring:message code="profile.myOrders.chefName"/></b></h4>
                </div>
                <div class="col-2">

                </div>
                <div class="col-2">
                    <h4><b><spring:message code="profile.myOrders.status"/></b></h4>
                </div>
                <div class="col-2">
                    <h4><b><spring:message code="profile.myOrders.date"/></b></h4>
                </div>
                <div class="col-3">

                </div>
            </div>
        </div>
        <c:forEach var="order" items="${orders}" varStatus="loop">
            <c:url var="goToSelectedOrder" value="/order/orderDetail/${order.idOrder}" />
            <div class="product list-group-item list-group-item-action" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer; height:60px;">
                <div class="d-flex w-100 justify-content-between mt-2">
                    <div class="col-4">
                        <h5 class="mb-1">${order.chef.name}</h5>
                    </div>
                    <div class="col-2">
                        <c:if test="${order.paymentMethod.code == 1}">
                        <span class="badge bg-success">
                            <spring:message code="chef.mySales.cash"/>
                        </span>
                        </c:if>
                        <c:if test="${order.paymentMethod.code == 2}">
                        <span class="badge bg-success">
                            <spring:message code="chef.mySales.transfer"/>
                        </span>
                        </c:if>
                    </div>
                    <div class="col-2">
                        <c:if test="${order.status.code eq 2}">
                            <span class="badge rounded-pill bg-warning align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>
                        <c:if test="${order.status.code eq 3}">
                            <span class="badge rounded-pill bg-danger align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>
                        <c:if test="${order.status.code eq 4}">
                            <span class="badge rounded-pill bg-info align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>
                        <c:if test="${order.status.code eq 5}">
                            <span class="badge rounded-pill bg-dark align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>
                        <c:if test="${order.status.code eq 6}">
                            <span class="badge rounded-pill bg-success align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>
                        <c:if test="${order.status.code eq 7}">
                            <span class="badge rounded-pill bg-secondary align-middle"><spring:message code="orderStatus.${order.status.status}"/></span>
                        </c:if>

                    </div>
                    <div class="col-2">
                        <small class="text-muted">
                            <fmt:parseDate value="${order.date}" pattern="yyyy-MM-dd" var="parsedDate"/>
                            <fmt:formatDate value="${parsedDate}" pattern="MM-dd-yyyy" var="formattedDate"/>
                            <c:out value="${formattedDate}"/>
                        </small>
                    </div>
                    <div class="col-2">
                        <c:if test="${order.paid == false and order.paymentMethod.code eq 2 and order.status.code eq 4}">
                            <div class="btn-group">
                                <c:url value="/order/orderDetail/${order.idOrder}" var="go"/>
                                <a href="${go}" class="btn btn-outline-success" ><spring:message code="profile.myOrders.uploadProofOfPayment"/></a>
                            </div>
                        </c:if>
                        <c:if test="${order.status.code eq 6}">
                            <div class="col-2" onclick="event.stopPropagation();">
                                <c:if test="${order.rated == false}">
                                    <c:url value="/profile/myOrders/rateOrder/${order.idOrder}" var="rateOrder"/>
                                    <a href="${rateOrder}" class="btn btn-outline"> <spring:message code="profile.myOrders.rate"/></a>
                                </c:if>
                            </div>
                        </c:if>
                        <c:if test="${order.status.code eq 2}">
                            <div class="btn-group">
                                <c:url value="/profile/updateStatusPayment/${order.idOrder}/${2}" var="reg2"/>
                                <form:form action="${reg2}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                                    <input type="submit" class="btn btn-outline-danger" value=<spring:message code="profile.myOrders.cancelOrder"/>>
                                </form:form>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
        </div>
        <div class="col-1"></div>
    </div>
    <br/>
    <br/>
    <div class="row">
            <nav aria-label="Page navigation example">
                <ul class="pagination justify-content-center">

                    <c:if test="${page > 1}">
                        <li class="page-item">
                            <c:url var="prevPage" value="/profile/myOrders/${page - 1}"/>
                            <c:choose>
                                <c:when test="${page > 1}">
                                    <a class="page-link" href="${prevPage}" aria-label="Previous">
                                        <span aria-hidden="true">&laquo;</span>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <span class="page-link" aria-hidden="true">&laquo;</span>
                                </c:otherwise>
                            </c:choose>
                        </li>
                    </c:if>

                    <c:if test="${nextPage || page > 1}">
                        <li class="page-item">
                            <a class="page-link" href="#" aria-label="Current">${page}</a>
                        </li>
                    </c:if>

                    <c:if test="${nextPage}">
                        <li class="page-item">
                            <c:url var="goNextPage" value="/profile/myOrders/${page + 1}"/>
                            <c:choose>
                                <c:when test="${orders.size() > 0}">
                                    <a class="page-link" href="${goNextPage}" aria-label="Next">
                                        <span aria-hidden="true">&raquo;</span>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <span class="page-link" aria-hidden="true">&raquo;</span>
                                </c:otherwise>
                            </c:choose>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </div>
</c:if>
<%--<div class="modal-dialog modal-dialog-centered" id="rateOrderModal">--%>
<%--    <div class="modal-content">--%>
<%--        <div class="modal-header">--%>
<%--            <h1 class="modal-title fs-5" id="exampleModalCenterTitle">Modal title</h1>--%>
<%--            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>--%>
<%--        </div>--%>
<%--        <div class="modal-body">--%>
<%--            <p>This is a vertically centered modal.</p>--%>
<%--        </div>--%>
<%--        <div class="modal-footer">--%>
<%--            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal"><spring:message code="chefMenu.chefMenu.close"/></button>--%>
<%--            <button type="button" class="btn btn-primary"><spring:message code="profile.myOrders.saveChanges"/></button>--%>
<%--        </div>--%>
<%--    </div>--%>
<%--</div>--%>

<%--<div class="modal-dialog modal-dialog-centered" id="rateOrderModal">--%>
<%--    <div class="text-align">--%>
<%--        <h3>¿Cómo calificarías a ${order.user.name}?</h3>--%>
<%--        <form:form action="/profile/rateOrder" method="post">--%>
<%--            <input type="radio" name="rating" value="1" class="star">--%>
<%--            <input type="radio" name="rating" value="2" class="star">--%>
<%--            <input type="radio" name="rating" value="3" class="star">--%>
<%--            <input type="radio" name="rating" value="4" class="star">--%>
<%--            <input type="radio" name="rating" value="5" class="star">--%>
<%--        </form:form>--%>
<%--    </div>--%>
<%--</div>--%>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
</body>

</html>
