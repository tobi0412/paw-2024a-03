<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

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
</style>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container">
    <div class="row">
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
                        <h3>${chef.name}</h3>
                        <c:forEach var="cat" items="${chef.categoryList}">
                            <span class="badge rounded-pill">${cat.name}</span>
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
                        <h3>${dish.name}</h3>
                        <p><spring:message arguments="${dish.price}" code="chefMenu.chefMenu.price" htmlEscape="true"/></p>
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
