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
    <style>
        .rating {
            color: gold;
        }

        .rating i {
            font-size: 18px;
        }
    </style>
</head>
<script>
    function formatPrice(price) {
        return Math.round(price).toLocaleString('es-ES');
    }
</script>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <c:url value="/searchDish" var="searchDish"/>
                <form:form action="${searchDish}" method="get" onsubmit="return validateSearch()" modelAttribute="search" enctype="multipart/form-data">
                    <div class="input-group mb-3">
                        <spring:message code="main.landing.filterByDishName" var="searchPlaceholder" />
                        <input type="text" class="form-control" id="search-input" path="text" name="text" placeholder="${searchPlaceholder}" />
                        <div class="input-group-append">
                            <button class="button" type="submit"><spring:message code="main.landing.search"/></button>
                        </div>
                    </div>
                </form:form>
            </div>
        </div>
    </div>

    <div class="row">
        <c:if test="${!isSearch}">
        <div class="col-2">
            <c:url var="landingDish" value="/landingDish"/>
            <form method="get" action="${landingDish}">
            <div class="row">
                <h6> <spring:message code="main.landing.price"/></h6>
            </div>
            <div class="row">
                <div class="col-5">
                    <input id="minPrice" name="minPrice" placeholder="Min" style="max-width: 100%" pattern="^[0-9]+([,.][0-9]+)?$" class="form-control rounded-end" <c:if test="${minPrice != 0}">value="${minPrice}"</c:if> >
                </div>
                <div class="col-1">
                    <p>-</p>
                </div>
                <div class="col-5">
                    <input id="maxPrice" name="maxPrice" placeholder="Max" style="max-width: 100%" pattern="^[0-9]+([,.][0-9]+)?$" class="form-control rounded-end" <c:if test="${maxPrice != 0}">value="${maxPrice}"</c:if> >
                </div>
                <div class="col-1">
                </div>
            </div>
<%--                <div class="row mt-3">--%>
<%--                    <h6><spring:message code="main.landingDish.minimumRating"/> <span id="ratingValue">0</span></h6>--%>
<%--                </div>--%>
<%--                <div class="row">--%>
<%--                    <input name="rating" type="range" class="form-range" min="0" max="5" id="rating">--%>
<%--                </div>--%>


                <div class="row mt-3">
                    <h6><spring:message code="main.landing.filterByNeighborhood"/></h6>
                </div>
                <div class="row">
                    <div class="form-check lista-scroll">
                        <c:forEach var="neighborhood" items="${neighborhoods}">
                            <input class="form-check-input" type="checkbox" name="neighborhood" value="${neighborhood.id}" id="n${neighborhood.id}"
                                <c:forEach var="selectedNeighb" items="${selectedNeighbs}">
                                       <c:if test="${selectedNeighb == neighborhood.id}">checked</c:if>
                                </c:forEach>
                            />
                            <label class="form-check-label" for="n${neighborhood.id}" style="cursor: pointer;">
                                    ${neighborhood.name} <span>(${neighborhood.cant})</span>
                            </label>
                            <br>
                        </c:forEach>
                    </div>
                </div>

                <div class="row mt-3">
                    <h6><spring:message code="main.landing.filterByCategory"/></h6>
                </div>
                <div class="row">
                    <div class="form-check lista-scroll">
                        <c:forEach var="category" items="${categories}">

                            <input class="form-check-input" type="checkbox" name="category" value="${category.id}" id="c${category.id}"
                                <c:forEach var="selectedCat" items="${selectedCats}">
                                       <c:if test="${selectedCat == category.id}">checked</c:if>
                                </c:forEach>
                            >

                            <label class="form-check-label" for="c${category.id}" style="cursor: pointer;"><spring:message code="bd.${category.name}"/>  <span>(${category.cant})</span></label><br>
                        </c:forEach>
                    </div>

                </div>
                <div class="row">
                    <br>
                </div>

                <button class="apply-button"><spring:message code="main.landing.applyFilters"/></button>
                <c:if test="${not empty selectedNeighbs or not empty selectedCats or minPrice != 0 or maxPrice != 0 or orderBy!=0}">
<%--                <c:if test="${not empty selectedNeighbs or not empty selectedCats or minPrice != 0 or maxPrice != 0 or orderBy!=0 or rating != 0}">--%>
                    <button style="margin-top:5px;
                                margin-left:5px;
                                padding: 10px 20px;
                                font-size: 16px;
                                font-weight: bold;
                                color: #ff0101;
                                background-color: transparent;
                                border: none;
                                cursor: pointer;
                                width: 85%;"
                            onClick="removeFilters('category', 'neighborhood', 'maxPrice', 'minPrice', 'orderBy')">
                            <u><spring:message code="main.landing.clearFilters"/></u>
                    </button>
                </c:if>
            </form>
        </div>
        </c:if>
        <c:if test="${!isSearch}">
            <div class="col-10">
        </c:if>
        <c:if test="${isSearch}">
             <div class="col-12">
                 <c:if test="${dishes.size() > 0}">
                    <h3><spring:message arguments="${searchResult}" code="main.landing.searchResult"/> </h3>
                 </c:if>
                 <c:if test="${dishes.size() == 0}">
                     <h3><spring:message arguments="${searchResult}" code="main.landing.emptyResult"/> </h3>

                 </c:if>

        </c:if>

        <!-- Grilla de platos -->
                 <c:if test="${empty dishes}">
                     <h3><spring:message code="main.landingDish.noResult"/> </h3>
                     <c:url var="cleanDish" value="landingDish/"/>
                     <a class="apply-button"
                        href="${cleanDish}"
                        style="margin-left:5px;
                                margin-top: 5px;
                                padding: 10px 20px;
                                font-size: 16px;
                                font-weight: bold;
                                color: #ff0101;
                                background-color: transparent;
                                border: none;
                                cursor: pointer;
                                width: 85%;">
                         <spring:message code="main.landing.cleanFilters"/>
                     </a>
                 </c:if>
                 <c:if test="${not empty dishes}">

                         <div class="row justify-content-between">
                             <div class="col-8">
                                <h4><spring:message code="main.landing.dishes"/></h4>
                             </div>
                             <div class="col-4">
                                 <div class="row align-items-center justify-content-end">
                                     <div class="col float-end text-end">
                                         <h6><spring:message code="main.landing.orderBy"/></h6>
                                     </div>
                                     <div class="col">
                                         <div class="dropdown mb-2">
                                             <button class="btn dropdown-toggle" id="ordenarPorDropdown" type="button"
                                                     data-bs-toggle="dropdown" aria-expanded="false">
                                                 <c:if test="${orderBy == 1}"><spring:message code="main.landing.minPrice"/></c:if>
                                                 <c:if test="${orderBy == -1}"><spring:message code="main.landing.maxPrice"/></c:if>
                                                 <c:if test="${orderBy == 0}"><spring:message code="main.landing.select"/></c:if>
                                                 <c:if test="${orderBy == 2}"><spring:message code="main.landingDish.minRating"/></c:if>
                                                 <c:if test="${orderBy == -2}"><spring:message code="main.landingDish.maxRating"/></c:if>
                                             </button>
                                             <ul class="dropdown-menu dropdown">
                                                 <li><a id="menorPrecio"
                                                        class="dropdown-item <c:if test="${orderBy == 1}"> active </c:if>"
                                                        onClick="updateURLParameter('orderBy', 1)"
                                                        ><spring:message code="main.landing.minPrice"/>
                                                 </a></li>
                                                 <li><a id="mayorPrecio"
                                                        class="dropdown-item <c:if test="${orderBy == -1}"> active </c:if>"
                                                        onClick="updateURLParameter('orderBy', -1)"
                                                        ><spring:message code="main.landing.maxPrice"/>
                                                 </a></li>
<%--                                                 <li><a id="menorRating"--%>
<%--                                                        class="dropdown-item <c:if test="${orderBy == 2}"> active </c:if>"--%>
<%--                                                        onClick="updateURLParameter('orderBy', 2)"--%>
<%--                                                 ><spring:message code="main.landingDish.minRating"/>--%>
<%--                                                 </a></li>--%>
<%--                                                 <li><a id="mayorRating"--%>
<%--                                                        class="dropdown-item <c:if test="${orderBy == -2}"> active </c:if>"--%>
<%--                                                        onClick="updateURLParameter('orderBy', -2)"--%>
<%--                                                 ><spring:message code="main.landingDish.maxRating"/>--%>
<%--                                                 </a></li>--%>
                                             </ul>
                                         </div>
                                     </div>
                                 </div>
                             </div>
                         </div>


            <c:if test="${not empty selectedNeighbs or not empty selectedCats}">
                <div class="row">
                    <div class="col">
                        <h6><spring:message code="main.landing.appliedFilters"/></h6>
                    </div>
                    <div class="d-flex flex-row mb-3">
                        <c:forEach var="neighborhood" items="${neighborhoods}">
                            <c:forEach var="selectedNeighb" items="${selectedNeighbs}">
                                <c:if test="${selectedNeighb == neighborhood.id}">
                                    <button type="button" class="chipbutton" onclick="removeFilterFromURL('neighborhood', '${neighborhood.id}')">
                                                ${neighborhood.name}
                                        <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                            <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                                        </svg>
                                    </button>
                                </c:if>
                            </c:forEach>
                        </c:forEach>
                        <c:forEach var="category" items="${categories}">
                            <c:forEach var="selectedCat" items="${selectedCats}">
                                <c:if test="${selectedCat == category.id}">
                                        <button type="button" class="chipbutton" onclick="removeFilterFromURL('category', '${category.id}')">
                                            <spring:message code="bd.${category.name}"/>
                                                <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                                    <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                                                </svg>
                                        </button>
                                </c:if>
                            </c:forEach>
                        </c:forEach>
                    </div>
                </div>
                <c:if test="${empty dishes}">
                    <div class="text-center">
                        <h2><spring:message code="main.landing.noResultsFound"/></h2>
                    </div>
                </c:if>
            </c:if>
                <div class="grid-container">
                    <c:forEach var="dish" items="${dishes}">
                        <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
                        <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                            <div style="height: 120px; overflow: hidden;">
                                <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                                <img src="${imageUrl}" alt="<spring:message code="image"/>" style="height: 100%; display: block; margin: 0 auto;">
                            </div>
                            <h3>${dish.name}</h3>
<%--                            <div class="rating-container">--%>
<%--                                <div class="rating row justify-content-center">--%>
<%--                                    <div class="col-auto">--%>
<%--                                        <p class="mr-0">  <fmt:formatNumber value="${dish.rating}" type="number" maxFractionDigits="2" /></p>--%>
<%--                                    </div>--%>
<%--                                    <div class="col-auto">--%>
<%--                                        <c:forEach var="i" begin="1" end="${dish.rating}">--%>
<%--                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">--%>
<%--                                                <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>--%>
<%--                                            </svg>--%>
<%--                                        </c:forEach>--%>
<%--                                        <c:if test="${dish.rating % 1 != 0}">--%>
<%--                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-half" viewBox="0 0 16 16">--%>
<%--                                                <path d="M5.354 5.119 7.538.792A.52.52 0 0 1 8 .5c.183 0 .366.097.465.292l2.184 4.327 4.898.696A.54.54 0 0 1 16 6.32a.55.55 0 0 1-.17.445l-3.523 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256a.5.5 0 0 1-.146.05c-.342.06-.668-.254-.6-.642l.83-4.73L.173 6.765a.55.55 0 0 1-.172-.403.6.6 0 0 1 .085-.302.51.51 0 0 1 .37-.245zM8 12.027a.5.5 0 0 1 .232.056l3.686 1.894-.694-3.957a.56.56 0 0 1 .162-.505l2.907-2.77-4.052-.576a.53.53 0 0 1-.393-.288L8.001 2.223 8 2.226z"/>--%>
<%--                                            </svg>--%>
<%--                                            <c:forEach var="i" begin="${dish.rating}" end="3">--%>
<%--                                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">--%>
<%--                                                    <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>--%>
<%--                                                </svg>--%>
<%--                                            </c:forEach>--%>
<%--                                        </c:if>--%>
<%--                                        <c:if test="${dish.rating % 1 == 0}">--%>
<%--                                            <c:forEach var="i" begin="${dish.rating}" end="4">--%>
<%--                                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">--%>
<%--                                                    <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>--%>
<%--                                                </svg>--%>
<%--                                            </c:forEach>--%>
<%--                                        </c:if>--%>
<%--                                    </div>--%>
<%--                                    <div class="col-auto">--%>
<%--                                        <p class="ml-0">(${dish.ratingQty})</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </div>--%>
                            <p><spring:message arguments="${dish.price}" code="chefMenu.chefMenu.price" htmlEscape="true"/></p>
                        </div>
                    </c:forEach>
                </div>

                 </c:if>
            <br/>
            <br/>
                 <c:if test="${not empty dishes}">
            <div class="row">
                <nav aria-label="Page navigation example">
                    <ul class="pagination justify-content-center">

                        <c:if test="${page > 1}">
                            <li class="page-item">
                                <c:url var="prevPage" value="/landingDish/${page - 1}">
                                    <c:forEach var="catId" items="${selectedCats}">
                                        <c:param name="category" value="${catId}"/>
                                    </c:forEach>
                                    <c:forEach var="neighborhoodId" items="${selectedNeighbs}">
                                        <c:param name="neighborhood" value="${neighborhoodId}"/>
                                    </c:forEach>
                                </c:url>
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
                                <c:url var="nextPage" value="/landingDish/${page + 1}">
                                    <c:forEach var="catId" items="${selectedCats}">
                                        <c:param name="category" value="${catId}"/>
                                    </c:forEach>
                                    <c:forEach var="neighborhoodId" items="${selectedNeighbs}">
                                        <c:param name="neighborhood" value="${neighborhoodId}"/>
                                    </c:forEach>
                                </c:url>
                                <c:choose>
                                    <c:when test="${dishes.size() > 0}">
                                        <a class="page-link" href="${nextPage}" aria-label="Next">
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
        </div>
    </div>
    <br/>
</div>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<%--<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-kenU1KFdBIe4zVF0s0G1M5b4hcpxyD9F7jL+jjXkk+Q2h455rYXK/7HAuoJl+0I4" crossorigin="anonymous"></script>--%>
<%--<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>--%>

<script>
    // // Selecciono el elemento del slider
    // var slider = document.getElementById("rating");
    //
    // // Selecciono el elemento donde se mostrará el valor seleccionado
    // var output = document.getElementById("ratingValue");
    //
    // // Muestro el valor inicial desde el parámetro de la URL o 1 si no está presente o es inválido
    // var urlParams = new URLSearchParams(window.location.search);
    // var initialRating = parseInt(urlParams.get('rating')) || 0;
    // output.innerHTML = initialRating;
    // slider.value = initialRating; // Establezco el valor del slider
    //
    // // Actualizo el valor mostrado cuando el usuario mueve el slider
    // slider.oninput = function() {
    //     output.innerHTML = this.value;
    // };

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

    function removeFilters(paramName1, paramName2, paramName3, paramName4, paramName5, paramName6) {
        var url = new URL(window.location.href);
        var searchParams = new URLSearchParams(url.search);
        searchParams.delete(paramName1);
        searchParams.delete(paramName2);
        searchParams.delete(paramName3);
        searchParams.delete(paramName4);
        searchParams.delete(paramName5);
        searchParams.delete(paramName6);
        url.search = searchParams.toString();
        window.location.href = url.toString();
        event.preventDefault();
    }

    function updateURLParameter(paramName, paramValue) {
        var url = new URL(window.location.href);
        var searchParams = new URLSearchParams(url.search);
        searchParams.set(paramName, paramValue);
        url.search = searchParams.toString();
        window.location.href = url.toString();
    }

    </script>

</body>
</html>
