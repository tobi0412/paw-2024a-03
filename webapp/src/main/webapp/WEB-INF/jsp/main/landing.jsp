<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" integrity="sha512-Lxuvsmi4FHS0Ah1zHhlC0pQa4Z8bOZM/yFbJdUdHpddc/HNzAj8tQbP1Q7ysqu7v1GZUuKg67hGmNk0Lh6WtcQ==" crossorigin="anonymous" referrerpolicy="no-referrer" />
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<%@ include file="../components/AppBar.jsp" %>

<div class="container">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <c:url value="/searchDish" var="searchDish"/>
                <form:form action="${searchDish}" method="post" onsubmit="return validateSearch()" modelAttribute="search" enctype="multipart/form-data">
                    <div class="input-group mb-3">
                        <input type="text" class="form-control" id="search-input" path="text" name="text" placeholder="Filtrar por nombre de plato" />
                        <div class="input-group-append">
                            <button class="button" type="submit">Buscar</button>
                        </div>
                    </div>
                </form:form>
            </div>
        </div>
    </div>

    <div class="row">
        <c:if test="${!isSearch}">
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

                <button class="apply-button">Aplicar Filtros</button>
                <c:if test="${not empty selected_neighbs or not empty selected_cats}">
                    <button class="apply-button" style="margin-top:5px" onClick="removeFilters('category', 'neighborhood')">Limpiar Filtros</button>
                </c:if>
            </form>
        </div>
        </c:if>
        <c:if test="${!isSearch}">
            <div class="col-10">
        </c:if>
        <c:if test="${isSearch}">
             <div class="col-12">
                 <h3>Resultado de busqueda para <i>${searchResult}</i></h3>
        </c:if>
        <!-- Grilla de chefs-->
            <c:if test="${chefs.size() > 0}">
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

                                <c:forEach var="cat" items="${chef.category_list}">
                                    <span class="badge rounded-pill" style="background-color: #fd0101">${cat.name}</span>
                                </c:forEach>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </c:if>

        <!-- Grilla de productos -->
            <h4>Platos:</h4>
            <c:if test="${not empty selected_neighbs or not empty selected_cats}">
                <div class="row">
                    <div class="col">
                        <h6>Filtros aplicados:</h6>
                    </div>
                    <div class="d-flex flex-row mb-3">
                        <c:forEach var="neighborhood" items="${neighborhoods}">
                            <c:forEach var="selected_neighb" items="${selected_neighbs}">
                                <c:if test="${selected_neighb == neighborhood.id}">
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
                            <c:forEach var="selected_cat" items="${selected_cats}">
                                <c:if test="${selected_cat == category.id}">
                                        <button type="button" class="chipbutton" onclick="removeFilterFromURL('category', '${category.id}')">
                                                    ${category.name}
                                                <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                                    <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                                                </svg>
                                        </button>
                                </c:if>
                            </c:forEach>
                        </c:forEach>
                    </div>
                </div>
                <c:if test="${dishes.size()==0}">
                    <div class="text-center">
                        <h2>No se encontraron resultados</h2>
                    </div>
                </c:if>
            </c:if>
            <div class="grid-container">
                <c:forEach var="dish" items="${dishes}">
                    <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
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
<%--            <div class="row fixed-bottom">--%>
<%--                <nav aria-label="Page navigation example">--%>
<%--                    <ul class="pagination justify-content-center">--%>

<%--                        <li class="page-item">--%>
<%--                            <c:url var="prevPage" value="/showDish/${page - 1}">--%>
<%--                                <c:if test="${not empty selected_cat}">--%>
<%--                                    <c:param name="category" value="${selected_cat}"/>--%>
<%--                                </c:if>--%>
<%--                                <c:forEach var="neighborhoodId" items="${selected_neighbs}">--%>
<%--                                    <c:param name="neighborhood" value="${neighborhoodId}"/>--%>
<%--                                </c:forEach>--%>
<%--                            </c:url>--%>
<%--                            <c:choose>--%>
<%--                                <c:when test="${page > 1}">--%>
<%--                                    <a class="page-link" href="${prevPage}" aria-label="Previous">--%>
<%--                                        <span aria-hidden="true">&laquo;</span>--%>
<%--                                    </a>--%>
<%--                                </c:when>--%>
<%--                                <c:otherwise>--%>
<%--                                    <span class="page-link" aria-hidden="true">&laquo;</span>--%>
<%--                                </c:otherwise>--%>
<%--                            </c:choose>--%>
<%--                        </li>--%>

<%--                        <li class="page-item">--%>
<%--                            <c:url var="currentPage" value="/showDish/${page}" />--%>
<%--                            <a class="page-link" href="#" aria-label="Current">${page}</a>--%>
<%--                        </li>--%>

<%--                        <li class="page-item">--%>
<%--                            <c:url var="nextPage" value="/showDish/${page + 1}">--%>
<%--                                <c:if test="${not empty selected_cat}">--%>
<%--                                    <c:param name="category" value="${selected_cat}"/>--%>
<%--                                </c:if>--%>
<%--                                <c:forEach var="neighborhoodId" items="${selected_neighbs}">--%>
<%--                                    <c:param name="neighborhood" value="${neighborhoodId}"/>--%>
<%--                                </c:forEach>--%>
<%--                            </c:url>--%>
<%--                            <c:choose>--%>
<%--                                <c:when test="${dishes.size() > 0}">--%>
<%--                                    <a class="page-link" href="${nextPage}" aria-label="Next">--%>
<%--                                        <span aria-hidden="true">&raquo;</span>--%>
<%--                                    </a>--%>
<%--                                </c:when>--%>
<%--                                <c:otherwise>--%>
<%--                                    <span class="page-link" aria-hidden="true">&raquo;</span>--%>
<%--                                </c:otherwise>--%>
<%--                            </c:choose>--%>
<%--                        </li>--%>
<%--                    </ul>--%>
<%--                </nav>--%>

<%--            </div>--%>
        </div>
    </div>
    <br/>
</div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<%--<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-kenU1KFdBIe4zVF0s0G1M5b4hcpxyD9F7jL+jjXkk+Q2h455rYXK/7HAuoJl+0I4" crossorigin="anonymous"></script>--%>
<%--<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>--%>

<script>

    function validateSearch() {
        var searchInput = document.getElementById('search-input').value.trim();
        if (searchInput === '') {
            return false; // Impide que se envíe el formulario
        }
        // Si se ha ingresado texto, el formulario se enviará normalmente
        return true;
    }

    function removeFilterFromURL(paramName, paramValue) {
        // Obtiene la URL actual
        var url = new URL(window.location.href);
        // Obtiene los parámetros de la URL
        var searchParams = new URLSearchParams(url.search);
        // Elimina el parámetro de filtro especificado de los parámetros de la URL
        searchParams.delete(paramName, paramValue);
        // Actualiza la búsqueda de la URL con los parámetros modificados
        url.search = searchParams.toString();
        // Navega a la nueva URL sin el parámetro de filtro
        window.location.href = url.toString();
    }

    function removeFilters(paramName1, paramName2) {
        // Obtiene la URL actual
        var url = new URL(window.location.href);
        // Obtiene los parámetros de la URL
        var searchParams = new URLSearchParams(url.search);
        // Elimina el parámetro de filtro especificado de los parámetros de la URL
        searchParams.delete(paramName1);
        searchParams.delete(paramName2);
        // Actualiza la búsqueda de la URL con los parámetros modificados
        url.search = searchParams.toString();
        // Navega a la nueva URL sin el parámetro de filtro
        window.location.href = url.toString();
        event.preventDefault();
    }
</script>

</body>
</html>
