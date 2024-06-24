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
    <style>
        .rating {
            color: gold;
        }

        .rating i {
            font-size: 18px;
        }

        .product p {
            color: #666666;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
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
                        <input type="text" class="form-control" id="search-input" path="text" name="text" placeholder="<c:out value="${searchPlaceholder}"/>" />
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
                    <input id="minPrice" name="minPrice" placeholder="Min" style="max-width: 100%" pattern="^[0-9]+([,.][0-9]+)?$" class="form-control rounded-end" <c:if test="${minPrice != 0}">value="<c:out value="${minPrice}"/>"</c:if> >
                </div>
                <div class="col-1">
                    <p>-</p>
                </div>
                <div class="col-5">
                    <input id="maxPrice" name="maxPrice" placeholder="Max" style="max-width: 100%" pattern="^[0-9]+([,.][0-9]+)?$" class="form-control rounded-end" <c:if test="${maxPrice != 0}">value="<c:out value="${maxPrice}"/>"</c:if> >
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
                            <input class="form-check-input" type="checkbox" name="neighborhood" value="<c:out value="${neighborhood.id}"/>" id="n<c:out value="${neighborhood.id}"/>"
                                <c:forEach var="selectedNeighb" items="${selectedNeighbs}">
                                       <c:if test="${selectedNeighb == neighborhood.id}">checked</c:if>
                                </c:forEach>
                            />
                            <label class="form-check-label" for="n${neighborhood.id}" style="cursor: pointer;">
                                    <c:out value="${neighborhood.name}"/> <span>(<c:out value="${neighborhood.cant}"/>)</span>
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

                            <input class="form-check-input" type="checkbox" name="category" value="<c:out value="${category.id}"/>" id="c<c:out value="${category.id}"/>"
                                <c:forEach var="selectedCat" items="${selectedCats}">
                                       <c:if test="${selectedCat == category.id}">checked</c:if>
                                </c:forEach>
                            >

                            <label class="form-check-label" for="c<c:out value="${category.id}"/>" style="cursor: pointer;"><spring:message code="bd.${category.name}"/>  <span>(<c:out value="${category.cant}"/>)</span></label><br>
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
                         <spring:message code="main.landing.clearFilters"/>
                     </a>
                 </c:if>
                 <c:if test="${not empty dishes}">

                         <div class="row justify-content-between">
                             <div class="col-8">
                                <h4><spring:message code="main.landing.dishes"/></h4>
                             </div>
                             <c:if test="${isSearch == false}">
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
                             </c:if>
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
                                    <button type="button" class="chipbutton" onclick="removeFilterFromURL('neighborhood', '<c:out value="${neighborhood.id}"/>')">
                                            <c:out value="${neighborhood.name}"/>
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
                                        <button type="button" class="chipbutton" onclick="removeFilterFromURL('category', '<c:out value="${category.id}"/>')">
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
                            <h3><c:out value="${dish.name}"/></h3>
                            <h5>$ <fmt:formatNumber value="${dish.price}" type="number" maxFractionDigits="0" /></h5>
                            <p>
                                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" class="bi bi-geo-alt-fill" viewBox="0 0 16 16">
                                    <path d="M8 16s6-5.686 6-10A6 6 0 0 0 2 6c0 4.314 6 10 6 10m0-7a3 3 0 1 1 0-6 3 3 0 0 1 0 6"/>
                                </svg>
                                <c:out value="${dish.chef.neighborhood.name}"/>
                            </p>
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
                                <a class="page-link" href="#" aria-label="Current"><c:out value="${page}"/></a>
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
