<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
    <head>
        <c:url var="cssDishUrl" value="/css/showDish.css" />
        <link href="${cssDishUrl}" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" integrity="sha512-Lxuvsmi4FHS0Ah1zHhlC0pQa4Z8bOZM/yFbJdUdHpddc/HNzAj8tQbP1Q7ysqu7v1GZUuKg67hGmNk0Lh6WtcQ==" crossorigin="anonymous" referrerpolicy="no-referrer" />
        <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
        <title>LunchBox - <c:out value="${dish.name}"/></title>

        <%@ include file="../components/favicon.jsp" %>
    </head>
    <style>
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

    <body>
    <%@ include file="../components/AppBar.jsp" %>
        <div class="container product-card">
            <div class="row">
                <c:if test="${empty errorMessage}">
                    <div class="col-md-6">
                        <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                        <div style="max-width: 100%; height: 320px; overflow: hidden;">
                            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                        </div>

                    </div>
                    <div class="col-md-6">
                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><c:out value="${dish.name}"/></h3>
                        <h4 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">$<fmt:formatNumber value="${dish.price}" type="number"/></h4>
                        <p style="max-width: 100%;"><c:out value="${dish.description}"/></p>
                        <hr/>
                        <c:if test="${chef.id != currentUser.id and dish.stock > 0 and dish.status == true}">
                            <h3><spring:message code="dish.showSelectedDish.orderDish"/> </h3>
                            <c:url value="/dish/showSelectedDish/${dish.id}" var="makeOrder"/>
                            <form:form action="${makeOrder}" method="post" modelAttribute="orderForm">
                                <label> <spring:message code="chefMenu.chefMenu.quantity1"/>
                                    <spring:message code="dish.showSelectedDish.quantity" var="quant"/>
                                    <form:input type="number" path="cant" placeholder="${quant}"/>
                                </label>

                                <input type="submit" class="button" value=<spring:message code="dish.showSelectedDish.order"/> id="pedirBtn">

                                <form:errors path="cant" element="p" cssStyle="color: #d60000"/>
                            </form:form>
                            <span><spring:message arguments="${dish.stock}" code="dish.showSelectedDish.remainingStock"/> </span>
                        </c:if>
                        <c:if test="${dish.stock <= 0 or dish.status == false}">
                            <h4><spring:message code="dish.showSelectedDish.notAvailable"/></h4>
                        </c:if>
                    </div>
                </div>
                <div class="row mt-4">
                    <div class="col">
                        <c:url var="goBack" value="/landingDish"/>
                        <a href="${goBack}">
                            <button class="w-100 button-outline"><spring:message code="myDishes.showSelectedDish.goBack"/></button>
                        </a>
                    </div>
                    <div class="col">
                        <button id="compartirBtn" class="w-100 button-outline"><spring:message code="myDishes.showSelectedDish.share"/></button>
                    </div>
                    <div class="col">
                        <c:if test="${chef.id != currentUser.id}">
                            <c:url var="goToChef" value="/chefMenu/${chef.id}"/>
                            <a href="${goToChef}">
                                <button type="button" class="w-100 button-outline">
                                    <spring:message code="dish.showSelectedDish.seeMoreChefDishes"/>
                                </button>
                            </a>
                        </c:if>
                        <c:if test="${chef.id == currentUser.id}">
                            <c:url var="myDishes" value="/chef/myDishes"/>
                            <a href="${myDishes}">
                                <button type="button" class="w-100 button-outline">
                                    <spring:message code="dish.showSelectedDish.goToMyDishes"/>
                                </button>
                            </a>
                        </c:if>
                    </div>

                </c:if>
                <c:if test="${not empty errorMessage}">
                    <h2><c:out value="${errorMessage}"/></h2>
                    <c:url var="goBack" value="/"/>
                    <a href="${goBack}">
                        <button><spring:message code="myDishes.showSelectedDish.goBack"/></button>
                    </a>
                </c:if>
            </div>
        </div>

    <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="copiedToast" role="alert" aria-live="assertive" aria-atomic="true" data-bs-delay="20000" data-bs-autohide="true" style="background-color: #ff0101;">
        <div class="d-flex">
            <div class="toast-body">
                <spring:message code="dish.showSelectedDish.copiedUrl"/>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
    </div>

    <div class="modal fade" id="confirmacionModal" tabindex="-1" role="dialog" aria-labelledby="confirmacionModalLabel" aria-hidden="true">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="confirmacionModalLabel"><spring:message code="dish.showSelectedDish.order"/> </h5>
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                        <span aria-hidden="true">&times;</span>
                    </button>
                </div>
                <hr/>
                <h3><spring:message code="dish.showSelectedDish.wishChefDishes"/></h3>
                <c:url var="goToChef" value="/chefMenu/${chef.id}"/>
                <a href="${goToChef}">
                    <button type="button" class="button">
                        <spring:message code="dish.showSelectedDish.goToChef"/>
                    </button>
                </a>


                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal"><spring:message code="dish.showSelectedDish.cancel"/> </button>

                </div>
            </div>
        </div>
    </div>


    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

    <script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.5.4/dist/umd/popper.min.js"></script>
    <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>

    <script>
        document.getElementById('compartirBtn').addEventListener('click', function() {

            var url = window.location.href;


            var input = document.createElement('input');
            input.setAttribute('value', url);
            document.body.appendChild(input);


            input.select();
            document.execCommand('copy');


            document.body.removeChild(input);


            var copiedToast = new bootstrap.Toast(document.getElementById('copiedToast'));
            copiedToast.show();
        });
    </script>
    </body>
</html>



