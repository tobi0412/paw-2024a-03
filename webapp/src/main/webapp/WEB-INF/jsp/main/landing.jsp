<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" integrity="sha512-Lxuvsmi4FHS0Ah1zHhlC0pQa4Z8bOZM/yFbJdUdHpddc/HNzAj8tQbP1Q7ysqu7v1GZUuKg67hGmNk0Lh6WtcQ==" crossorigin="anonymous" referrerpolicy="no-referrer" />
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<style>
    body {
        font-family: 'Bitter', serif;
        background-color: #f8f9fa;
    }
    .container {
        margin-top: 40px;
    }
    .category-card {
        text-align: center;
        padding: 20px;
        border-radius: 15px;
        transition: transform 0.2s;
    }
    .category-card:hover {
        transform: scale(1.05);
    }
    .category-card img {
        margin-bottom: 10px;
    }
    .grid-container {
        display: flex;
        flex-wrap: wrap;
        gap: 20px;
        justify-content: center;
    }
    .product {
        background: #ffffff;
        border-radius: 15px;
        padding: 15px;
        box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
        transition: transform 0.2s;
        text-align: center;
        width: 250px; /* Tamaño uniforme para las tarjetas */
    }
    .product:hover {
        transform: scale(1.05);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
    }
    .product img {
        margin-bottom: 10px;
        max-height: 120px;
        object-fit: cover;
    }
    .product h3 {
        font-size: 1.2em;
        margin-bottom: 10px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }
    .product p {
        color: #666666;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }
    .badge {
        background-color: #fd0101;
        margin-bottom: 5px;
    }
    .rating {
        color: gold;
    }

    .rating i {
        font-size: 18px;
    }

    .col-1 .d-flex {
        height: 100%;
    }
    .col-1 .d-flex a {
        width: 100%;
    }
    .col-1 .d-flex i {
        font-size: 2rem;
    }
</style>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container">

    <c:if test="${not empty orders}">
    <div class="row">
        <h4 class="mb-4 text-center"><spring:message code="main.landing.currentOrders"/></h4>
    </div>
    <div class="row">
        <%-- Ordenes en progreso --%>
        <div class="col-1 d-flex align-items-center justify-content-center">
            <%-- Flecha para la izquierda --%>
            <c:if test="${page > 1}">
                <c:url value="/${page - 1}" var="prev"/>
                <a href="${prev}" style="background-color: #f8f9fa;" class="d-flex align-items-center btn btn-light justify-content-center w-50 h-100">
                    &lt;
                </a>
            </c:if>
        </div>
        <div class="col-10">
            <div class="row row-cols-1 row-cols-md-3 g-4">
                <c:forEach var="sale" items="${orders}" varStatus="loop">
                    <c:url var="goToSelectedOrder" value="/order/orderDetail/${sale.idOrder}" />
                    <div class="col">
                        <div class="card h-100" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'">
                            <div class="card-body">
                                <div class="d-flex w-100 justify-content-between align-items-center">
                                    <h6 class="card-title mb-1"><c:out value="${sale.chef.name}"/></h6>
                                    <small class="text-muted">
                                        <i class="bi bi-clock"></i>
                                        <fmt:parseDate value="${sale.date}" pattern="yyyy-MM-dd" var="parsedDate"/>
                                        <fmt:formatDate value="${parsedDate}" pattern="MM-dd-yyyy" var="formattedDate"/>
                                        <c:out value="${formattedDate}"/>
                                    </small>
                                </div>

                                <div class="row">
                                    <div class="col" style="text-align: left">
                                        <c:if test="${sale.paymentMethod.code == 1}">
                                            <span class="badge bg-success">
                                                <spring:message code="chef.mySales.cash"/>
                                            </span>
                                        </c:if>
                                        <c:if test="${sale.paymentMethod.code == 2}">
                                            <span class="badge bg-success">
                                                <spring:message code="chef.mySales.transfer"/>
                                            </span>
                                        </c:if>
                                    </div>
                                    <div class="col" style="text-align: right">
                                        <c:if test="${sale.status.code eq 2}">
                                            <span class="badge rounded-pill bg-warning align-right"><spring:message code="orderStatus.${sale.status.status}"/></span>
                                        </c:if>
                                        <c:if test="${sale.status.code eq 4}">
                                            <span class="badge rounded-pill bg-info align-right"><spring:message code="orderStatus.${sale.status.status}"/></span>
                                        </c:if>
                                        <c:if test="${sale.status.code eq 5}">
                                            <c:if test="${sale.paymentMethod.code eq 1}">
                                                <span class="badge rounded-pill bg-dark align-right"><spring:message code="orderStatus.ace"/></span>
                                            </c:if>
                                            <c:if test="${sale.paymentMethod.code eq 2}">
                                                <span class="badge rounded-pill bg-dark align-right"><spring:message code="orderStatus.${sale.status.status}"/></span>
                                            </c:if>
                                        </c:if>
                                        <c:if test="${sale.status.code eq 6}">
                                            <span class="badge rounded-pill bg-success align-right"><spring:message code="orderStatus.${sale.status.status}"/></span>
                                        </c:if>
                                        <c:if test="${sale.status.code eq 7}">
                                            <span class="badge rounded-pill bg-secondary align-right"><spring:message code="orderStatus.${sale.status.status}"/></span>
                                        </c:if>
                                    </div>
                                </div>
                                <c:set var="itemCount" value="0"/>
                                <c:set var="totalPrice" value="0"/>
                                <c:forEach var="subItem" items="${sale.details}">
                                    <c:set var="itemCount" value="${itemCount + subItem.quantity}"/>
                                    <c:set var="totalPrice" value="${totalPrice + (subItem.dish.price * subItem.quantity)}"/>
                                </c:forEach>
                                <div class="mt-3">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <h5 class="mb-0">
                                            <i class="bi bi-list-ul"></i> <b><c:out value="${itemCount}"/></b> <spring:message code="chef.myPaidOrders.dishes"/>
                                        </h5>
                                        <h5 class="mb-0">
                                            $ <fmt:formatNumber value="${totalPrice}" type="number" />
                                        </h5>
                                    </div>
                                </div>
                                <br/>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
        <div class="col-1 d-flex align-items-center justify-content-center">
            <%-- Flecha para la derecha --%>
            <c:if test="${nextPage}">
                <c:url value="/${page + 1}" var="next"/>
                <a href="${next}" style="background-color: #f8f9fa;" class="d-flex align-items-center btn btn-light justify-content-center w-50 h-100">
                    &gt;
                </a>
            </c:if>
        </div>
    </div>
    </c:if>

    <br/>
    <div class="row" style="margin-top: 25px">
        <div class="col-12 text-center" style="margin-bottom: -75px">
            <h2><spring:message code="main.landing.catalog"/></h2>
            <p><spring:message code="main.landing.find"/></p>
        </div>
    </div>
    <div class="row">
        <div class="col-6 d-flex justify-content-center mb-4">
            <c:url var="landingChef" value="/landingChef/"/>
            <c:url var="chefImage" value="/media/cocinero.png"/>
            <a href="${landingChef}" class="btn btn-outline-danger category-card" style="border-color: black !important;">
                <img src="${chefImage}" alt="Cocinero" height="100" width="100">
                <h5 style="color: black !important;"><spring:message code="main.landing.chefs"/></h5>
            </a>
        </div>
        <div class="col-6 d-flex justify-content-center mb-4">
            <c:url var="landingDish" value="/landingDish/"/>
            <c:url var="dishImage" value="/media/plato.png"/>
            <a href="${landingDish}" class="btn btn-outline-danger category-card" style="border-color: black !important;">
                <img src="${dishImage}" alt="Plato" height="100" width="100">
                <h5 style="color: black !important;"><spring:message code="main.landing.dishes"/></h5>
            </a>
        </div>
    </div>
    <div class="row">
        <div class="col-12">
            <h4 class="mb-4 text-center"><spring:message code="main.landing.bestChefs"/></h4>
            <div class="grid-container">
                <c:forEach var="chef" items="${chefs}">
                    <c:url var="goToChefMenu" value="/chefMenu/${chef.id}" />
                    <div class="product" onclick="window.location='${goToChefMenu}'" style="cursor: pointer">
                        <div style="height: 120px; overflow: hidden;">
                            <c:url value="/getImage/${chef.fkImage}" var="imageUrl" />
                            <img src="${imageUrl}" alt="Imagen" style="height: 100%; display: block; margin: 0 auto;">
                        </div>
                        <h3><c:out value="${chef.name}"/></h3>
                        <div class="rating-container">
                            <div class="rating row justify-content-center">
                                <div class="col-auto">
                                    <p class="mr-0"><fmt:formatNumber value="${chef.rating}" type="number" maxFractionDigits="2" /></p>
                                </div>
                                <div class="col-auto">
                                    <c:forEach var="i" begin="1" end="${chef.rating}">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">
                                            <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>
                                        </svg>
                                    </c:forEach>
                                    <c:if test="${chef.rating % 1 != 0}">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-half" viewBox="0 0 16 16">
                                            <path d="M5.354 5.119 7.538.792A.52.52 0 0 1 8 .5c.183 0 .366.097.465.292l2.184 4.327 4.898.696A.54.54 0 0 1 16 6.32a.55.55 0 0 1-.17.445l-3.523 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256a.5.5 0 0 1-.146.05c-.342.06-.668-.254-.6-.642l.83-4.73L.173 6.765a.55.55 0 0 1-.172-.403.6.6 0 0 1 .085-.302.51.51 0 0 1 .37-.245zM8 12.027a.5.5 0 0 1 .232.056l3.686 1.894-.694-3.957a.56.56 0 0 1 .162-.505l2.907-2.77-4.052-.576a.53.53 0 0 1-.393-.288L8.001 2.223 8 2.226z"/>
                                        </svg>
                                        <c:forEach var="i" begin="${chef.rating}" end="3">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                                <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                            </svg>
                                        </c:forEach>
                                    </c:if>
                                    <c:if test="${chef.rating % 1 == 0}">
                                        <c:forEach var="i" begin="${chef.rating}" end="4">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                                <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                            </svg>
                                        </c:forEach>
                                    </c:if>
                                </div>
                                <div class="col-auto">
                                    <p class="ml-0">(<c:out value="${chef.ratingQty}"/>)</p>
                                </div>
                            </div>
                        </div>

                        <c:forEach var="cat" items="${chef.categoryList}">
                            <span class="badge rounded-pill"><spring:message code="bd.${cat.name}"/></span>
                        </c:forEach>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
    <div class="row mt-5">
        <div class="col-12">
            <h4 class="mb-4 text-center"><spring:message code="main.landing.bestDishes"/></h4>
            <div class="grid-container">
                <c:forEach var="dish" items="${dishes}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
                    <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div style="height: 120px; overflow: hidden;">
                            <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                            <img src="${imageUrl}" alt="<spring:message code="image"/>" style="height: 100%; display: block; margin: 0 auto;">
                        </div>
                        <h3><c:out value="${dish.name}"/></h3>
                        <h5>
                            $ <fmt:formatNumber value="${dish.price}" type="number" maxFractionDigits="0" />
<%--                             <c:out value="${dish.price}"/>--%>
                        </h5>
                        <p>
                            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" class="bi bi-geo-alt-fill" viewBox="0 0 16 16">
                                <path d="M8 16s6-5.686 6-10A6 6 0 0 0 2 6c0 4.314 6 10 6 10m0-7a3 3 0 1 1 0-6 3 3 0 0 1 0 6"/>
                            </svg>
                            <c:out value="${dish.chef.neighborhood.name}"/>
                        </p>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>



<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<%--<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-kenU1KFdBIe4zVF0s0G1M5b4hcpxyD9F7jL+jjXkk+Q2h455rYXK/7HAuoJl+0I4" crossorigin="anonymous"></script>--%>
<%--<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>--%>

<script>
    function validateSearch() {
        var searchInput = document.getElementById('search-input').value.trim();
        if (searchInput === '') {
            return false;
        }
        return true;
    }

    function removeFilterFromURL(paramName, paramValue) {
        var url = new URL(window.location.href);
        var searchParams = new URLSearchParams(url.search);
        searchParams.delete(paramName, paramValue);
        url.search = searchParams.toString();
        window.location.href = url.toString();
    }

    function removeFilters(paramName1, paramName2) {
        var url = new URL(window.location.href);
        var searchParams = new URLSearchParams(url.search);
        searchParams.delete(paramName1);
        searchParams.delete(paramName2);
        url.search = searchParams.toString();
        window.location.href = url.toString();
        event.preventDefault();
    }
</script>

</body>
</html>
