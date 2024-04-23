<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Mis Platos</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<body>
<%@ include file="AppBar.jsp" %>
<div class="row">
    <div class="col-8">
        <c:if test="${dishes.size()==0}">
            <!--TODO: sacar el center-->
            <center>
                <h2>No se encontraron resultados</h2>
                <c:url var="goHome" value="/showDish" />
            </center>
        </c:if>
        <div class="grid-container">
            <c:forEach var="dish" items="${dishes}">
                <c:url var="goToSelectedDish" value="/showSelectedDish/${dish.id}" />
                <div class="product">
                    <c:url value="/getImage/${dish.fk_image}" var="imageUrl" />
                    <div onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                        </div>

                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dish.name}</h3>
                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dish.price}</p>
                    </div>
                    <div class="row">
                        <div class="col">
                            <input type="number" placeholder="Cantidad" />
                        </div>
                        <div class="col">
                            <button class="button3">Agregar</button>
                        </div>
                        <p>Quedan ${dish.stock} porciones</p>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    <div class="col-4">
        <ol class="list-group list-group-numbered">
            <li class="list-group-item d-flex justify-content-between align-items-start">
                <div class="ms-2 me-auto">
                    <div class="fw-bold">Subheading</div>
                    Content for list item
                </div>
                <span class="badge bg-primary rounded-pill">14</span>
            </li>
            <li class="list-group-item d-flex justify-content-between align-items-start">
                <div class="ms-2 me-auto">
                    <div class="fw-bold">Subheading</div>
                    Content for list item
                </div>
                <span class="badge bg-primary rounded-pill">14</span>
            </li>
            <li class="list-group-item d-flex justify-content-between align-items-start">
                <div class="ms-2 me-auto">
                    <div class="fw-bold">Subheading</div>
                    Content for list item
                </div>
                <span class="badge bg-primary rounded-pill">14</span>
            </li>
        </ol>
        <button class="button"> Pedir </button>
    </div>
</div>


    <br/>
    <br/>
    <div class="row fixed-bottom">
        <nav aria-label="Page navigation example">
            <ul class="pagination justify-content-center">
                <li class="page-item">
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

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
