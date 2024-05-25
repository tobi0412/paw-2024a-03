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
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<script>
    function formatPrice(price) {
        return Math.round(price).toLocaleString('es-ES');
    }
</script>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container">

    <div class="row">

        <div class="col-12">

                <div class="grid-container">
                    <h4>Chefs destacados de la semana</h4>
                    <c:forEach var="chef" items="${chefs}">
                            <c:url var="goToChefMenu" value="/chefMenu/${chef.id}" />
                            <div class="product" onclick="window.location='${goToChefMenu}'" style="cursor: pointer">
                                <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                    <c:url value="/getImage/${chef.fkImage}" var="imageUrl" />
                                    <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                </div>

                                <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${chef.name}</h3>

                                <c:forEach var="cat" items="${chef.categoryList}">

                                    <span class="badge rounded-pill" style="background-color: #fd0101; margin-bottom: 5px;">${cat.name}</span>
                                </c:forEach>
                            </div>
                    </c:forEach>
                </div>

                <div class="grid-container">
                    <h4>Chefs con mas ventas</h4>
                    <c:forEach var="chef" items="${chefs2}">
                        <c:url var="goToChefMenu" value="/chefMenu/${chef.id}" />
                        <div class="product" onclick="window.location='${goToChefMenu}'" style="cursor: pointer">
                            <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                <c:url value="/getImage/${chef.fkImage}" var="imageUrl" />
                                <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                            </div>

                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${chef.name}</h3>

                            <c:forEach var="cat" items="${chef.categoryList}">

                                <span class="badge rounded-pill" style="background-color: #fd0101; margin-bottom: 5px;">${cat.name}</span>
                            </c:forEach>
                        </div>
                    </c:forEach>
                </div>

        <!-- Grilla de platos -->
                <div class="grid-container">
                    <h4>Platos destacados de la semana</h4>
                    <c:forEach var="dish" items="${dishes}">
                        <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
                        <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                            <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                                <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                            </div>

                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dish.name}</h3>
                            <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><spring:message arguments="${dish.price}" code="chefMenu.chefMenu.price" htmlEscape="true"/></p>
                        </div>
                    </c:forEach>
                </div>

            <div class="grid-container">
                <h4>Platos mas vendidos</h4>
                <c:forEach var="dish" items="${dishes2}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
                    <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                            <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                        </div>

                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dish.name}</h3>
                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><spring:message arguments="${dish.price}" code="chefMenu.chefMenu.price" htmlEscape="true"/></p>
                    </div>
                </c:forEach>
            </div>

            <br/>
            <br/>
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
