<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<body>
<%@ include file="AppBar.jsp" %>

<div class="container">
    <div class="row">
        <div class="col-2">
            <form method="get">
                <div class="row">
                    <h6>Filtrar por Barrio:</h6>
                </div>
                <div class="row">
                    <div class="form-check lista-scroll">
                        <c:forEach var="neighborhood" items="${neighborhoods}">
                            <input class="form-check-input" type="checkbox" name="neighborhood" value="${neighborhood.id}" id="n${neighborhood.id}"
                            <c:forEach var="selected_neighb" items="${selected_neighbs}">
                                   <c:if test="${selected_neighb == neighborhood.id}">checked</c:if>
                            </c:forEach>>
                            <label class="form-check-label" for="n${neighborhood.id}" style="cursor: pointer;">${neighborhood.name} <span>(${neighborhood.cant})</span></label><br>
                        </c:forEach>
                    </div>
                </div>
                <div class="row">
                    <br>
                </div>
                <div class="row">
                    <h6>Filtrar por Categoría:</h6>
                </div>
                <div class="row">
                    <div class="form-check lista-scroll">
                        <c:forEach var="category" items="${categories}">
                            <input class="form-check-input" type="checkbox" name="category" value="${category.id}" id="c${category.id}"
                            <c:forEach var="selected_cat" items="${selected_cats}">
                                   <c:if test="${selected_cat == category.id}">checked</c:if>
                            </c:forEach>>
                            <label class="form-check-label" for="c${category.id}" style="cursor: pointer;">${category.name} <span>(${category.cant})</span></label><br>
                        </c:forEach>
                    </div>

                </div>
                <div class="row">
                    <br>
                </div>
                <div class="row">
                    <button class="apply-button">Aplicar Filtros</button>
                </div>
                <c:if test="${neighborhoods.size() != 0 && categories.size() != 0}">
                    <c:url var="clearFilters" value="/showDish/" />
                    <a href="${clearFilters}">
                        <button class="apply-button" style="margin-top:5px">Limpiar Filtros</button>
                    </a>
                </c:if>
            </form>
        </div>
        <div class="col-10">
        <!-- Grilla de chefs-->
            <h4>Cocineros:</h4>
            <div class="grid-container">
                <c:forEach var="chef" items="${chefs}">
                    <c:if test="${chef.id != currentUser.id}">
                        <c:url var="goToChefMenu" value="/chefMenu/${chef.id}" />
                        <div class="product" onclick="window.location='${goToChefMenu}'" style="cursor: pointer">
                            <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                <c:url value="/getImage/${chef.fk_image}" var="imageUrl" />
                                <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                            </div>

                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${chef.name}</h3>
                        </div>
                    </c:if>
                </c:forEach>
            </div>

        <!-- Grilla de productos -->
            <h4>Platos:</h4>
            <c:if test="${not empty selected_neighb or not empty selected_cats}">
                <div class="row">
                    <div class="col">
                        <h6>Filtros aplicados:</h6>
                    </div>
                    <div class="col">
                        <c:forEach var="neighborhood" items="${neighborhoods}">
                            <c:forEach var="selected_neighb" items="${selected_neighbs}">
                                <c:if test="${selected_neighb == neighborhood.id}">
                                    <div class="col">
                                        <button type="button" class="chipbutton" style="display: flex; align-items: center;">
                                            <div class="col">
                                                    ${neighborhood.name}
                                            </div>
                                            <div class="col">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                                    <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                                                </svg>
                                            </div>
                                        </button>
                                    </div>
                                </c:if>
                            </c:forEach>
                        </c:forEach>
                    </div>
                    <c:forEach var="category" items="${categories}">
                        <c:forEach var="selected_cat" items="${selected_cats}">
                            <c:if test="${selected_cat == category.id}">
                                <div class="col">
                                    <button type="button" class="chipbutton" style="display: flex; align-items: center;">
                                        <div class="col">
                                                ${category.name}
                                        </div>
                                        <div class="col">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                                <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                                            </svg>
                                        </div>
                                    </button>
                                </div>
                            </c:if>
                        </c:forEach>
                    </c:forEach>
                </div>
                <c:if test="${dishes.size()==0}">
                    <!--TODO: sacar el center-->
                    <center>
                        <h2>No se encontraron resultados</h2>
                    </center>
                </c:if>
            </c:if>
            <div class="grid-container">
                <c:forEach var="dish" items="${dishes}">
                    <c:url var="goToSelectedDish" value="/showSelectedDish/${dish.id}" />
                    <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                            <c:url value="/getImage/${dish.fk_image}" var="imageUrl" />
                            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                        </div>

                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dish.name}</h3>
                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dish.price}</p>
                    </div>
                </c:forEach>
            </div>

            <br/>
            <br/>
            <div class="row fixed-bottom">
                <nav aria-label="Page navigation example">
                    <ul class="pagination justify-content-center">

                        <li class="page-item">
                            <c:url var="prevPage" value="/showDish/${page - 1}">
                                <c:if test="${not empty selected_cat}">
                                    <c:param name="category" value="${selected_cat}"/>
                                </c:if>
                                <c:forEach var="neighborhoodId" items="${selected_neighbs}">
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

                        <li class="page-item">
                            <c:url var="currentPage" value="/showDish/${page}" />
                            <a class="page-link" href="#" aria-label="Current">${page}</a>
                        </li>

                        <li class="page-item">
                            <c:url var="nextPage" value="/showDish/${page + 1}">
                                <c:if test="${not empty selected_cat}">
                                    <c:param name="category" value="${selected_cat}"/>
                                </c:if>
                                <c:forEach var="neighborhoodId" items="${selected_neighbs}">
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
                    </ul>
                </nav>

            </div>
        </div>
    </div>
    <br/>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<%--<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-kenU1KFdBIe4zVF0s0G1M5b4hcpxyD9F7jL+jjXkk+Q2h455rYXK/7HAuoJl+0I4" crossorigin="anonymous"></script>--%>
<%--<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>--%>
</body>

</html>
