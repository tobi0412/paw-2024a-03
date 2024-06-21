<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@page contentType="text/html;charset=UTF-8"%>

<html>
<head>
    <title><spring:message code="chef.myDishes.myDishes"/></title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">
    <%@ include file="../components/favicon.jsp" %>

    <style>
        .product.no-hover {
            transition: none !important;
        }

        .product.no-hover:hover {
            transform: none !important;
            box-shadow: none !important;
        }

        .row{
            --bs-gutter-x: none;
        }
    </style>
</head>

<body>
<%@ include file="../components/AppBar.jsp" %>
<div class="row">
    <div>
        <c:if test="${empty dishes}">
            <div class="text-center">
                <h2><spring:message code='chef.myPaidOrders.dishesOrdered'/></h2>
                <c:url var="goHome" value="/" />
                <c:url var="create" value="/dish/createDish" />
                <a href="${create}">
                    <div class="col">
                        <button class="button2" style="margin-top:10px;"><spring:message code="chef.myDishes.createDish"/></button>
                    </div>
                </a>
                <a href="${goHome}">
                    <div class="col">
                        <button class="button2" style="margin-top:10px;"><spring:message code="chef.mySales.backHome"/></button>
                    </div>
                </a>
            </div>
        </c:if>
        <div class="grid-container" style="margin: 15px;">
            <c:forEach var="dish" items="${dishes}">
            <c:url var="goToSelectedDish" value="/dish/showSelectedDish/${dish.id}" />
            <c:if test="${dish.status == true and dish.stock > 0}">
            <div class="product no-hover">
                </c:if>
                <c:if test="${dish.status == false or dish.stock == 0}">
                <div class="product no-hover" style="background-color: #cfcfcd">
                    </c:if>
                    <div class="overlap"  style="position: relative;">
                        <div class="dropdown" style="position: absolute; top: 0; right: 0;">
                            <button class="btn" type="button" data-bs-toggle="dropdown" aria-expanded="false" style=" background-color: #fd0101; border-radius: 20px; align-content: flex-end">
                                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="white" class="bi bi-three-dots-vertical" viewBox="0 0 16 16">
                                    <path d="M9.5 13a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0m0-5a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0m0-5a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0"/>
                                </svg>
                            </button>
                            <ul class="dropdown-menu">
                                <li><c:url var="edit" value="/chef/editDish/${dish.id}" />
                                    <a href="${edit}" class="dropdown-item">
                                        <div>
                                            <spring:message code="chef.myDishes.editDish"/>
                                        </div>
                                    </a>
                                </li>
                                <li>
                                    <c:url value="/chef/changeAvailability/${dish.id}" var="availabTrue">
                                        <c:param name="available" value="true" />
                                    </c:url>
                                    <c:if test="${!dish.status}">
                                        <a href="${availabTrue}" class="dropdown-item">
                                            <div>
                                                <spring:message code="chef.myDishes.enable"/>
                                            </div>
                                        </a>
                                    </c:if>
                                    <c:url value="/chef/changeAvailability/${dish.id}" var="availabFalse">
                                        <c:param name="available" value="false" />
                                    </c:url>
                                    <c:if test="${dish.status}">
                                        <a href="${availabFalse}" class="dropdown-item">
                                            <div>
                                                <spring:message code="chef.myDishes.disable"/>
                                            </div>
                                        </a>
                                    </c:if>
                                </li>
                                <c:url value="/chef/deleteDish/${dish.id}" var="myVar"/>
                                <li class="dropdown-item" onclick="setID('${myVar}', ${dish.id})" data-toggle="modal" data-target="#confirmacionModal" data-dishid="${dish.id}">
                                    <spring:message code="chef.myDishes.delete"/>
                                </li>
                            </ul>
                        </div>
                        <c:url value="/getImage/${dish.fkImage}" var="imageUrl" />
                        <div onclick="window.location='${goToSelectedDish}'" style="cursor: pointer">
                            <div style="width: 100%; height: 120px; overflow: hidden;">
                                <spring:message code="image" var="noImage"/>
                                <img src="${imageUrl}" alt="${noImage}" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                            </div>
                        </div>

                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><c:out value=" ${dish.name}"/></h3>
                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><spring:message code="chef.myDishes.price" arguments="${dish.price}" htmlEscape="true"/></p>
                    </div>
                    <div class>
                        <c:url value="/chef/updateStockDish/${dish.id}" var="reg"/>
                        <form:form action="${reg}" method="post" modelAttribute="updateStockForm" enctype="multipart/form-data">
                            <div>
                                <spring:message code="chef.myDishes.stock" var="stock"/>
                                <spring:message code="chef.myDishes.update" var="update"/>
                                <label><spring:message code="chef.myDishes.stock"/></label>
                                <form:input path="stock" type="number" id="stock_${dish.id}" name="stock" value="${stock}" />
                                <form:errors path="stock" element="p" cssStyle="color:red"/>
                            </div>
                            <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="${update}">
                        </form:form>

                        <c:if test="${dish.stock>0}">
                            <p><spring:message code="chef.myDishes.remaining" arguments="${dish.stock}" htmlEscape="true"/> </p>
                        </c:if>
                        <c:if test="${dish.stock==0}">
                            <b><spring:message code="chef.myDishes.remaining" arguments="${dish.stock}" htmlEscape="true"/> </b>
                        </c:if>

                        <c:if test="${!dish.status}">
                            <b><spring:message code="chef.myDishes.disabled"/></b>
                        </c:if>
                    </div>
                </div>
                </c:forEach>
            </div>
        </div>

        <div class="modal fade" id="confirmacionModal" tabindex="-1" role="dialog" aria-labelledby="confirmacionModalLabel" aria-hidden="true">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="confirmacionModalLabel"><spring:message code="chef.myDishes.confirmation1"/> </h5>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>

                    <div class="modal-body">
                        <p><spring:message code="chef.myDishes.confirmation2"/> </p>
                    </div>
                    <div class="modal-footer">
                        <!-- Botón para cancelar -->
                        <button type="button" class="btn btn-secondary" data-dismiss="modal"><spring:message code="chef.myDishes.cancel"/> </button>
                        <!-- Botón para eliminar el plato -->
                        <a id="link-delete" href="">
                            <button type="button" onclick="activarTostado()" class="btn btn-danger"><spring:message code="chef.myDishes.delete"/></button>
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="deletedDish" role="alert" aria-live="assertive" aria-atomic="true" data-bs-delay="7500" data-bs-autohide="true" style="background-color: #ff0101;">
        <div class="d-flex">
            <div class="toast-body">
                <spring:message code="chef.myDishes.deleted"/>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
    </div>

    <script>
        function activarTostado (){
            var deletedDish = new bootstrap.Toast(document.getElementById('deletedDish'));
            deletedDish.show();
        }

        function setID(myVar, id) {
            // Actualizar el href del enlace con el valor de myVar
            document.getElementById('link-delete').setAttribute('href', myVar);
        }
    </script>

    <script>
        // Script para validar que el stock sea un número entero y positivo
        <c:forEach var="dish" items="${dishes}">
        document.getElementById('updateStockForm_${dish.id}').addEventListener('submit', function(event) {
            var stockInput = document.getElementById('stock_${dish.id}');
            var stockValue = parseInt(stockInput.value);

            if (isNaN(stockValue) || stockValue <= 0 || stockValue % 1 !== 0) {
                var copiedToast = new bootstrap.Toast(document.getElementById('wrongInputToast'));
                copiedToast.show();
                event.preventDefault(); // Evitar que el formulario se envíe si la validación falla
            }
        });
        </c:forEach>
    </script>

    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

    <script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.5.4/dist/umd/popper.min.js"></script>
    <script src="https://stackpath.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>

</body>
</html>
