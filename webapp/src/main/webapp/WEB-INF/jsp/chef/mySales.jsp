<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title><spring:message code="chef.mySales.mySales"/></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://getbootstrap.com/docs/5.2/assets/css/docs.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <%@ include file="../components/favicon.jsp" %>
    <style>
        .nav-pills .nav-link.active {
            background-color: #5581cf;
            color: white;
            margin-left: 10px;
            margin-right: 10px;
        }

        .nav-pills .nav-link:not(.active) {
            color: #5581cf;
        }

        .panel{
            background-color: white;
        }

        h3 {
            text-align: center; /* Alinea el título al centro */
            margin-bottom: 20px; /* Ajusta el margen inferior del título */
        }

        a {
            text-decoration: none;
            color: inherit;
            cursor: pointer;
        }
    </style>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
<div class="container-fluid">
    <div class="row mt-2 ml-10" style="padding-left: 10px; padding-right: 10px">
        <div class="col-md-3 mx-auto panel sticky-top" style="height: min-content">
            <div class="nav flex-column nav-pills" id="v-pills-tab" role="tablist" aria-orientation="vertical">
                <h3 class="mt-2"><spring:message code="chef.mySales.controlPanel"/></h3>
                <c:url var="goTo1" value="/chef/mySales/1/1" />
                <a href="${goTo1}">
                    <c:if test="${code == 1}">
                        <button class="nav-link active" id="v-pills-home-tab" data-bs-toggle="pill" data-bs-target="#v-pills-home" type="button" role="tab" aria-controls="v-pills-home" aria-selected="true">
                            <spring:message code="chef.mySales.pendingForConfirmation"/> (<c:out value="${cants[0]}"/>)
                        </button>
                    </c:if>
                    <c:if test="${code != 1}">
                        <button class="nav-link" id="v-pills-home-tab" data-bs-toggle="pill" data-bs-target="#v-pills-home" type="button" role="tab" aria-controls="v-pills-home" aria-selected="true">
                            <spring:message code="chef.mySales.pendingForConfirmation"/> (<c:out value="${cants[0]}"/>)
                        </button>
                    </c:if>
                </a>
                <c:url var="goTo4" value="/chef/mySales/4/1" />
                <a href="${goTo4}">
                    <c:if test="${code == 4}">
                        <button class="nav-link active" id="v-pills-profile-tab" data-bs-toggle="pill" data-bs-target="#v-pills-profile" type="button" role="tab" aria-controls="v-pills-profile" aria-selected="false">
                            <spring:message code="chef.mySales.pendingForPayment"/> (<c:out value="${cants[2]}"/>)
                        </button>
                    </c:if>
                    <c:if test="${code != 4}">
                        <button class="nav-link" id="v-pills-profile-tab" data-bs-toggle="pill" data-bs-target="#v-pills-profile" type="button" role="tab" aria-controls="v-pills-profile" aria-selected="false">
                            <spring:message code="chef.mySales.pendingForPayment"/> (<c:out value="${cants[2]}"/>)
                        </button>
                    </c:if>
                </a>
                <c:url var="goTo2" value="/chef/mySales/2/1" />
                <a href="${goTo2}">
                    <c:if test="${code == 2}">
                        <button class="nav-link active" id="v-pills-profile-tab" data-bs-toggle="pill" data-bs-target="#v-pills-profile" type="button" role="tab" aria-controls="v-pills-profile" aria-selected="false">
                            <spring:message code="chef.mySales.paidOrders"/> (<c:out value="${cants[3]}"/>)
                        </button>
                    </c:if>
                    <c:if test="${code != 2}">
                        <button class="nav-link" id="v-pills-profile-tab" data-bs-toggle="pill" data-bs-target="#v-pills-profile" type="button" role="tab" aria-controls="v-pills-profile" aria-selected="false">
                            <spring:message code="chef.mySales.paidOrders"/> (<c:out value="${cants[3]}"/>)
                        </button>
                    </c:if>
                </a>
                <c:url var="goTo5" value="/chef/mySales/5/1" />
                <a href="${goTo5}">
                    <c:if test="${code == 5}">
                        <button class="nav-link active mb-2" id="v-pills-disabled-tab" data-bs-toggle="pill" data-bs-target="#v-pills-disabled" type="button" role="tab" aria-controls="v-pills-disabled" aria-selected="false">
                            <spring:message code="chef.mySales.readyToPickUp"/> (<c:out value="${cants[5]}"/>)
                        </button>
                    </c:if>
                    <c:if test="${code != 5}">
                        <button class="nav-link mb-2" id="v-pills-disabled-tab" data-bs-toggle="pill" data-bs-target="#v-pills-disabled" type="button" role="tab" aria-controls="v-pills-disabled" aria-selected="false">
                            <spring:message code="chef.mySales.readyToPickUp"/> (<c:out value="${cants[5]}"/>)
                        </button>
                    </c:if>
                </a>
                <c:url var="goTo3" value="/chef/mySales/3/1" />
                <a href="${goTo3}">
                    <c:if test="${code == 3}">
                        <button class="nav-link active mb-2" id="v-pills-disabled-tab" data-bs-toggle="pill" data-bs-target="#v-pills-disabled" type="button" role="tab" aria-controls="v-pills-disabled" aria-selected="false">
                            <spring:message code="chef.mySales.finishedOrders"/> (<c:out value="${cants[4]}"/>)
                        </button>
                    </c:if>
                    <c:if test="${code != 3}">
                        <button class="nav-link mb-2" id="v-pills-disabled-tab" data-bs-toggle="pill" data-bs-target="#v-pills-disabled" type="button" role="tab" aria-controls="v-pills-disabled" aria-selected="false">
                            <spring:message code="chef.mySales.finishedOrders"/> (<c:out value="${cants[4]}"/>)
                        </button>
                    </c:if>
                </a>

            </div>
        </div>
        <div class="col-md-9">
            <div class="tab-content" id="v-pills-tabContent">
                <!-- Pendientes a confirmación  -->
                <c:if test="${code == 1}">
                    <div class="tab-pane fade show active" style="width: 100%;" id="v-pills-home" role="tabpanel" aria-labelledby="v-pills-home-tab" tabindex="0">
                        <div class="container-fluid">
                            <%@ include file="myPending.jsp" %>
                        </div>
                    </div>
                </c:if>
                <c:if test="${code != 1}">
                    <div class="tab-pane fade" id="v-pills-home" style="width: 100%;" role="tabpanel" aria-labelledby="v-pills-home-tab" tabindex="0">
                        <div class="container-fluid">
                            <%@ include file="myPending.jsp" %>
                        </div>
                    </div>
                </c:if>
                <!-- Pedidos finalizados  -->
                <c:if test="${code == 4}">
                    <div class="tab-pane show active" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myPendingPayment.jsp" %>
                    </div>
                </c:if>
                <c:if test="${code != 4}">
                    <div class="tab-pane fade" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myPendingPayment.jsp" %>
                    </div>
                </c:if>
                <!-- Pedidos pagos  -->
                <c:if test="${code == 2}">
                    <div class="tab-pane show active" id="v-pills-profile" role="tabpanel" aria-labelledby="v-pills-profile-tab" tabindex="0">
                        <%@ include file="myPaidOrders.jsp" %>
                    </div>
                </c:if>
                <c:if test="${code != 2}">
                    <div class="tab-pane fade" id="v-pills-profile" role="tabpanel" aria-labelledby="v-pills-profile-tab" tabindex="0">
                        <%@ include file="myPaidOrders.jsp" %>
                    </div>
                </c:if>
                <!-- Pedidos finalizados  -->
                <c:if test="${code == 5}">
                    <div class="tab-pane show active" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myPendingPickup.jsp" %>
                    </div>
                </c:if>
                <c:if test="${code != 5}">
                    <div class="tab-pane fade" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myPendingPickup.jsp" %>
                    </div>
                </c:if>
                <!-- Pedidos finalizados  -->
                <c:if test="${code == 3}">
                    <div class="tab-pane show active" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myFinishedOrders.jsp" %>
                    </div>
                </c:if>
                <c:if test="${code != 3}">
                    <div class="tab-pane fade" id="v-pills-disabled" role="tabpanel" aria-labelledby="v-pills-disabled-tab" tabindex="0">
                        <%@ include file="myFinishedOrders.jsp" %>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
    <br/>
    <br/>
    <div class="row">
        <nav aria-label="Page navigation example">
            <ul class="pagination justify-content-center">

                <c:if test="${page > 1}">
                    <li class="page-item">
                        <c:url var="prevPage" value="/chef/mySales/${code}/${page-1}"/>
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
                        <c:url var="next" value="/chef/mySales/${code}/${page + 1}"/>
                        <c:choose>
                            <c:when test="${nextPage}">
                                <a class="page-link" href="${next}" aria-label="Next">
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
</div>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
</body>
</html>
