<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title><spring:message code="chef.rating.rating"/></title>
    <c:url var="cssDishUrl" value="/css/showDish.css"/>
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">

    <%@ include file="../components/favicon.jsp" %>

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
        .row{
            --bs-gutter-x: none;
        }
        .rating {
            color: gold;
        }

        .rating i {
            font-size: 18px;
        }
    </style>

</head>
<body>
<%@ include file="../components/AppBar.jsp" %>
    <div class="row mt-2 mx-2">
        <div class="col-3">
            <c:url value="/chefMenu/${chef.id}" var="goBack"/>
            <a href="${goBack}">
                <spring:message code="chef.rating.goBack"/>
            </a>

            <div class="row card mx-1 mt-2">
                <div class="card-body text-center">
                    <h3 class="card-title"><spring:message arguments="${chef.name}" code="chef.rating.chef" htmlEscape="true"/></h3>
                    <h6>
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-geo-alt-fill" viewBox="0 0 16 16">
                            <path d="M8 16s6-5.686 6-10A6 6 0 0 0 2 6c0 4.314 6 10 6 10m0-7a3 3 0 1 1 0-6 3 3 0 0 1 0 6"/>
                        </svg><c:out value="${chef.neighborhood.name}"/>
                    </h6>
                    <spring:message code="image" var="noImage"/>
                    <c:url value="/getImage/${chef.fkImage}" var="chefImageUrl"/>
                    <img src="${chefImageUrl}" class="img-fluid mb-3" alt="${noImage}"
                         style="height: 150px; width: auto;">
                    <p><c:out value="${chef.description}"/></p>
                    <div class="col">
                        <button id="compartirBtn" class="button-outline">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-share-fill" viewBox="0 0 16 16">
                                <path d="M11 2.5a2.5 2.5 0 1 1 .603 1.628l-6.718 3.12a2.5 2.5 0 0 1 0 1.504l6.718 3.12a2.5 2.5 0 1 1-.488.876l-6.718-3.12a2.5 2.5 0 1 1 0-3.256l6.718-3.12A2.5 2.5 0 0 1 11 2.5"/>
                            </svg>
                            <spring:message code="chefMenu.chefMenu.shareChef"/></button>
                    </div>
                </div>
            </div>
            <div class="row card mx-1 mt-2">
                <div class="rating-container card-body">
                    <div class="rating row justify-content-center">
                        <div class="col-auto">
                            <h2 style="color:#fd0101"><b><fmt:formatNumber value="${chef.rating}" type="number" maxFractionDigits="2" /></b></h2>
                        </div>
                        <div class="col-auto mx-2">
                            <c:forEach var="i" begin="1" end="${chef.rating}">
                                <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">
                                    <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>
                                </svg>
                            </c:forEach>
                            <c:if test="${chef.rating % 1 != 0}">
                                <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="currentColor" class="bi bi-star-half" viewBox="0 0 16 16">
                                    <path d="M5.354 5.119 7.538.792A.52.52 0 0 1 8 .5c.183 0 .366.097.465.292l2.184 4.327 4.898.696A.54.54 0 0 1 16 6.32a.55.55 0 0 1-.17.445l-3.523 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256a.5.5 0 0 1-.146.05c-.342.06-.668-.254-.6-.642l.83-4.73L.173 6.765a.55.55 0 0 1-.172-.403.6.6 0 0 1 .085-.302.51.51 0 0 1 .37-.245zM8 12.027a.5.5 0 0 1 .232.056l3.686 1.894-.694-3.957a.56.56 0 0 1 .162-.505l2.907-2.77-4.052-.576a.53.53 0 0 1-.393-.288L8.001 2.223 8 2.226z"/>
                                </svg>
                                <c:forEach var="i" begin="${chef.rating}" end="3">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                        <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                    </svg>
                                </c:forEach>
                            </c:if>
                            <c:if test="${chef.rating % 1 == 0}">
                                <c:forEach var="i" begin="${chef.rating}" end="4">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                        <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                    </svg>
                                </c:forEach>
                            </c:if>
                        </div>
                        <p class="ml-0" style="color:dimgray; text-align: center">
                            <c:if test="${chef.ratingQty == 1}"><spring:message arguments="${chef.ratingQty}" code="chef.rating.rating" htmlEscape="true"/></c:if>
                            <c:if test="${chef.ratingQty != 1}"><spring:message arguments="${chef.ratingQty}" code="chef.rating.ratings" htmlEscape="true"/></c:if>
                        </p>
                    </div>
                    <div class="row d-flex align-items-center">
                        <c:set var="ratingNum" value="1"/>
                        <c:forEach var="ratingQty" items="${ratingQuantity}">
                            <div class="col-8">
                                <div class="progress" style="height: 7px;">
                                    <c:set var="percentage" value="${(ratingQty / chef.ratingQty) * 100}" />
                                    <div class="progress-bar" role="progressbar" aria-label="Rating"
                                         style="width: ${percentage}%" aria-valuenow="${percentage}"
                                         aria-valuemin="0" aria-valuemax="100">
                                    </div>
                                </div>
                            </div>
                            <div class="col-4 ml-3">
                                    <span class="align-middle"><c:out value="${ratingNum}"/>
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">
                                            <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>
                                        </svg>
                                    </span>
                                    <c:set var="ratingNum" value="${ratingNum + 1}"/>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>
        <div class="col-9">

            <c:if test="${empty reviews}">
                <h4 class="mt-2" style="text-align: center"><spring:message code="chef.rating.noReviews" /></h4>
            </c:if>
            <c:if test="${not empty reviews}">
            <div class="row 'align-items-center justify-content-end'">
                <div class="col float-end text-end mt-2">
                    <h6><spring:message code="main.landing.orderBy"/></h6>
                </div>
                <div class="col">
                    <div class="dropdown mb-2">
                        <button class="btn dropdown-toggle" id="ordenarPorDropdown" type="button"
                                data-bs-toggle="dropdown" aria-expanded="false">
                            <c:if test="${orderBy == 1}"><spring:message code="main.landingDish.maxRating"/></c:if>
                            <c:if test="${orderBy == -1}"><spring:message code="main.landingDish.minRating"/></c:if>
                            <c:if test="${orderBy == 0}"><spring:message code="main.landing.select"/></c:if>
                            <c:if test="${orderBy == 2}"><spring:message code="chef.rating.mostRecent"/></c:if>

                        </button>
                        <ul class="dropdown-menu dropdown">
                            <li><a id="mayorPuntuacion"
                                   class="dropdown-item <c:if test="${orderBy == 1}"> active </c:if>"
                                   onClick="updateURLParameter('orderBy', 1)"
                            ><spring:message code="chef.rating.maxRating"/>
                            </a></li>
                            <li><a id="menorPuntuacion"
                                   class="dropdown-item <c:if test="${orderBy == -1}"> active </c:if>"
                                   onClick="updateURLParameter('orderBy', -1)"
                            ><spring:message code="chef.rating.minRating"/>
                            </a></li>
                            <li><a id="fechaReciente"
                                   class="dropdown-item <c:if test="${orderBy == 2}"> active </c:if>"
                                   onClick="updateURLParameter('orderBy', 2)"
                            ><spring:message code="chef.rating.mostRecent"/>
                            </a></li>
                        </ul>
                    </div>
                </div>
            </div>

            <c:forEach var="review" items="${reviews}">
                <div class="row card mx-1 mt-2">
                    <div class="card-body">
                        <div class="card-body">
                            <div class="row justify-content-between">
                                <div class="col-auto rating card-title">
                                    <c:forEach var="i" begin="1" end="${review.rating}">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">
                                            <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>
                                        </svg>
                                    </c:forEach>
                                    <c:if test="${review.rating % 1 != 0}">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-half" viewBox="0 0 16 16">
                                            <path d="M5.354 5.119 7.538.792A.52.52 0 0 1 8 .5c.183 0 .366.097.465.292l2.184 4.327 4.898.696A.54.54 0 0 1 16 6.32a.55.55 0 0 1-.17.445l-3.523 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256a.5.5 0 0 1-.146.05c-.342.06-.668-.254-.6-.642l.83-4.73L.173 6.765a.55.55 0 0 1-.172-.403.6.6 0 0 1 .085-.302.51.51 0 0 1 .37-.245zM8 12.027a.5.5 0 0 1 .232.056l3.686 1.894-.694-3.957a.56.56 0 0 1 .162-.505l2.907-2.77-4.052-.576a.53.53 0 0 1-.393-.288L8.001 2.223 8 2.226z"/>
                                        </svg>
                                        <c:forEach var="i" begin="${review.rating}" end="3">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                                <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                            </svg>
                                        </c:forEach>
                                    </c:if>
                                    <c:if test="${review.rating % 1 == 0}">
                                        <c:forEach var="i" begin="${review.rating}" end="4">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                                <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                            </svg>
                                        </c:forEach>
                                    </c:if>
                                </div>
                                <div class="col-auto">
                                    <small class="text-muted">
                                        <fmt:parseDate value="${review.date}" pattern="yyyy-MM-dd" var="parsedDate"/>
                                        <fmt:formatDate value="${parsedDate}" pattern="MM-dd-yyyy" var="formattedDate"/>
                                        <c:out value="${formattedDate}"/>
                                    </small>
                                </div>
                            </div>
                            <h6 class="card-subtitle mb-2 text-muted"><c:out value="${review.user.name}"/></h6>
                            <p class="card-text"><c:out value="${review.comment}"/></p>
                        </div>
                    </div>
                </div>
            </c:forEach>


                <div class="row">
                    <nav aria-label="Page navigation example">
                        <ul class="pagination justify-content-center">

                            <c:if test="${page > 1}">
                                <li class="page-item">
                                    <c:url var="prevPage" value="/chef/rating/${chef.id}/${page - 1}"/>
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
                                    <c:url var="goNextPage" value="/chef/rating/${chef.id}/${page + 1}"/>
                                            <a class="page-link" href="${goNextPage}" aria-label="Next">
                                                <span aria-hidden="true">&raquo;</span>
                                            </a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>

                </div>
            </c:if>
        </div>


    </div>

    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js"
            integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3"
            crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js"
            integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V"
            crossorigin="anonymous"></script>
<script>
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
