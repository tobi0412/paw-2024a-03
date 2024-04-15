<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ include file="AppBar.jsp" %>

<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">
    <c:url var="faviconImg" value="/media/favicon.ico" />
    <link rel="icon"  type="image/x-icon" href="${faviconImg}" sizes="16x16 32x32 64x64"/>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<%--    <script>--%>
<%--        $(document).ready(function() {--%>
<%--            $(".form-check-input").change(function() {--%>
<%--                var neighId = $(this).val();--%>
<%--                $.ajax({--%>
<%--                    url: "/getCantDishByNeighborhood/" + neighId,--%>
<%--                    type: "GET",--%>
<%--                    success: function(data) {--%>
<%--                        $("#cantNeighDish_" + neighId).text("(" + data + ")");--%>
<%--                    },--%>
<%--                    error: function(xhr, status, error) {--%>
<%--                        console.error(xhr.responseText);--%>
<%--                    }--%>
<%--                });--%>
<%--            });--%>
<%--        });--%>
<%--    </script>--%>

</head>
<body>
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
                                    <input class="form-check-input" type="checkbox" name="neighborhood" value="${neighborhood.id}" id="${neighborhood.id}"
                                           <c:forEach var="selected_neighb" items="${selected_neighbs}">
                                                <c:if test="${selected_neighb == neighborhood.id}">checked</c:if>
                                            </c:forEach>>
                                    <label class="form-check-label" for="${neighborhood.id}">${neighborhood.name} <span>(${neighborhood.cant})</span></label><br>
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
                                    <input class="form-check-input" type="checkbox" name="category" value="${category.id}" id="${category.id}"
                                    <c:forEach var="selected_cat" items="${selected_cats}">
                                           <c:if test="${selected_cat == category.id}">checked</c:if>
                                    </c:forEach>>
                                    <label class="form-check-label" for="${category.id}">${category.name} <span>(${category.cant})</span></label><br>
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
                                    <div class="row">
                                        <button class="apply-button" style="margin-top:5px">Limpiar Filtros</button>
                                    </div>
                                </a>
                        </c:if>
                    </form>
                </div>
                <!-- Grilla de productos -->
                <div class="col-10">
                    <c:if test="${dishes.size()==0}">
                        <!--TODO: sacar el center-->
                        <center>
                            <h2>No se encontraron resultados</h2>
                            <c:url var="goHome" value="/showDish" />
                            <a href="${goHome}">
                                <button class="apply-button">
                                    Eliminar filtros
                                </button>
                            </a>
                        </center>
                    </c:if>
                    <c:if test="${selected_neighb.size()!=0}">
                        <div class="row">
                            <div class="col">
                                <h6>Filtros aplicados:</h6>
                            </div>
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
                    </c:if>
                    <div class="grid-container">
                        <c:forEach var="dish" items="${dishes}">
                            <c:url var="goToSelectedDish" value="/showSelectedDish/${dish.id}" />
                            <div class="product" onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                                <c:url value="/getImage/${dish.fk_image}" var="imageUrl" />
                                <div style="max-width: 100%; height: 120px; overflow: hidden;">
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

        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.2/dist/umd/popper.min.js" integrity="sha384-IQsoLXl5PILFhosVNubq5LC7Qb9DXgDA9i+tQ8Zj3iwWAwPtgFTxbJ8NT4GN1R8p" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.min.js" integrity="sha384-cVKIPhGWiC2Al4u+LWgxfKTRIcfu0JTxR+EQDz/bgldoEyl4H0zUF0QKbrJ0EcQF" crossorigin="anonymous"></script>
    </body>

</html>
