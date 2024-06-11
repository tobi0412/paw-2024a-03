<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>
<head>
    <title><spring:message arguments="${user.name}" code="chefMenu.chefMenu.menuOf" htmlEscape="true"/></title>
    <%--    <c:url var="cssUrl" value="/css/style.css" />--%>
    <%--    <link href="${cssUrl}" rel="stylesheet"/>--%>
    <c:url var="cssDishUrl" value="/css/showDish.css"/>
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <link href="https://fonts.googleapis.com/css2?family=Bitter&display=swap" rel="stylesheet">

    <%@ include file="../components/favicon.jsp" %>
    <style>
        .nav-pills .nav-link.active, .nav-pills .show > .nav-link {
            color: white;
            background-color: #5581cf;
        }

        .nav {
            --bs-nav-link-hover-color: #6692d2;
            --bs-nav-link-color: #5581cf;
        }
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

        .product.no-hover {
            transition: none !important;
        }

        .product.no-hover:hover {
            transform: none !important;
            box-shadow: none !important;
        }
        .rating {
            color: gold;
        }

        .rating i {
            font-size: 18px;
        }
    </style>
</head>
<script>
    var order = [];

    function validateSearch() {
        var searchInput = document.getElementById('search-input').value.trim();
        if (searchInput === '') {
            return false;
        }
        return true;
    }

    function actualizarCampoOrder() {
        // Obtener el campo oculto
        var orderInput = document.getElementById("orderInput");
        // Asignar el valor de la variable order al campo oculto
        orderInput.value = JSON.stringify(order);
    }

    function agregar(name, cant, id, price, stock) {
        if (cant === '') {
            cant = 1;
        }
        // x el formato de los Double en java, todos los precios los pasa multiplicados x 10
        price = price / 10;
        var toastElement = document.getElementById('noStockToast');
        if (cant > 0) {
            // Verificar si el elemento ya está en el carrito
            var index = order.findIndex(item => item.id === id);
            if (index !== -1) {
                // Si el elemento ya está en el carrito, actualizar la cantidad y el subtotal
                order[index].cant += parseInt(cant);
                if (order[index].cant > parseInt(stock)) {
                    let disp = parseInt(stock) - order[index].cant;
                    disp += parseInt(cant);
                    var Toast = new bootstrap.Toast(toastElement);
                    Toast.show();
                    order[index].cant -= parseInt(cant);
                } else {
                    var totalPrice = order[index].cant * price;
                    var item = document.getElementById("item_" + id);
                    var itemContent = item.querySelector(".ms-2");
                    var badge = item.querySelector(".badge");

                    var subtotal = item.querySelector("p");
                    totalPrice = (totalPrice).toFixed(0);
                    totalPrice = totalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
                    subtotal.textContent = '<spring:message code="chefMenu.chefMenu.subtotal"/>' + totalPrice;
                    itemContent.innerHTML = '<div class="fw-bold">' + name + '</div><p> <spring:message code="chefMenu.chefMenu.quantity"/> </p>' + order[index].cant;
                    //badge.textContent = order[index].cant;
                    actualizarCampoOrder();

                }
            } else {
                // Si el elemento no está en el carrito, agregarlo
                if (parseInt(cant) > parseInt(stock)) {
                    var Toast2 = new bootstrap.Toast(toastElement);
                    Toast2.show();
                } else {
                    order.push({id: id, cant: parseInt(cant)});
                    var totalPrice = cant * price; // Calcula el precio total
                    var newItem = document.createElement("li");
                    newItem.className = "list-group-item d-flex justify-content-between align-items-start";
                    newItem.id = "item_" + id;

                    // Creamos el contenido interno del elemento
                    var itemContent = '<div class="ms-2"><div class="fw-bold" style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">' + name + '</div> Cantidad: ' + cant + '</div>';
                    totalPrice = totalPrice.toFixed(0);
                    totalPrice = totalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
                    itemContent += '<p> <spring:message code="chefMenu.chefMenu.subtotal"/>' + totalPrice + '</p>'; // Precio total en una línea separada
                    itemContent += '<button onclick="eliminarDelCarrito(' + id + ')" class="btn btn-link"><i class="fas fa-times text-muted"></i></button>';
                    newItem.innerHTML = itemContent;

                    // Agregamos el nuevo elemento a la lista
                    document.getElementById("carrito").appendChild(newItem);
                }
            }

            // Actualizar el precio total
            document.getElementById("div-total").style.display = "block";
            actualizarPrecioTotal();
        }
        console.log(JSON.stringify(order));
    }
    

    function eliminarDelCarrito(id) {
        var itemToRemove = document.getElementById("item_" + id);
        if (itemToRemove) {
            itemToRemove.parentNode.removeChild(itemToRemove);

            // Filtrar el carrito para eliminar el elemento con el ID dado
            order = order.filter(item => item.id !== id);
            if(order.length === 0){
                document.getElementById("div-total").style.display = "none";
            }
            // Actualizar el precio total
            actualizarPrecioTotal();
        }
    }

    function actualizarPrecioTotal() {
        var total = 0;
        var items = document.querySelectorAll(".list-group-item");
        items.forEach(function (item) {
            console.log(item.querySelector("p").textContent);
            var subtotalString = item.querySelector("p").textContent;
            console.log(subtotalString);
            var subtotal = parseInt(subtotalString.replace("Subtotal: $", "").replace(/\./g, ''));
            total += subtotal;
        });
        total = total.toFixed(0);
        total = total.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
        document.getElementById("precio-total").textContent = total;
        if (order.length === 0) {
            // Si está vacío, deshabilitar el botón de "Pedir"
            document.getElementById('pedirBtn').disabled = true;
        } else {
            // Si no está vacío, habilitar el botón de "Pedir"
            document.getElementById('pedirBtn').disabled = false;
        }
        actualizarCampoOrder();
    }

</script>
<body>
<%@ include file="../components/AppBar.jsp" %>

<c:if test="${user.isChef == false}">
    <h2><spring:message code="errors.invalidPage"/></h2>
</c:if>

<c:if test="${user.isChef == true}">
<br/>
<br/>

    <%--            <div class="row justify-content-center">--%>
    <%--                <div class="col-md-6 mt-4">--%>
    <%--                    <c:url value="/chefMenu/${user.id}/searchDish" var="searchDish"/>--%>
    <%--                    <form:form action="${searchDish}" method="get" modelAttribute="search" onsubmit="return validateSearch()" enctype="multipart/form-data">--%>
    <%--                        <div class="input-group mb-3">--%>
    <%--                            <spring:message code="main.landing.filterByName" var="filt"/>--%>
    <%--                            <input type="text" class="form-control" id="search-input" path="text" name="text" placeholder="${filt}" />--%>

    <%--                            <div class="input-group-append">--%>
    <%--                                <button class="button" type="submit"><spring:message code="chefMenu.chefMenu.search"/></button>--%>
    <%--                            </div>--%>
    <%--                        </div>--%>
    <%--                    </form:form>--%>
    <%--                </div>--%>
    <%--            </div>--%>

<div class="row" style="margin-left:5px;">
    <c:if test="${!isSearch}">
    <div class="col-2">
        <form method="get">
            <div class="row">
                <h6><spring:message code="chefMenu.chefMenu.filterByCategory"/></h6>
            </div>
            <c:forEach var="category" items="${categories}">
                <c:forEach var="selectedCat" items="${selectedCats}">
                    <c:if test="${selectedCat == category.id}">
                        <button type="button" class="chipbutton"
                                onclick="removeFilterFromURL('category', '${category.id}')">
                            <spring:message code="bd.${category.name}"/>
                            <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor"
                                 class="bi bi-x-lg" viewBox="0 0 16 16">
                                <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                            </svg>
                        </button>
                    </c:if>
                </c:forEach>
            </c:forEach>
            <div class="row ml-4" style="margin-left:10px;">
                <div class="form-check lista-scroll">
                    <c:forEach var="category" items="${categories}">
                        <input class="form-check-input" type="checkbox" name="category" value="${category.id}"
                               id="c${category.id}"
                        <c:forEach var="selectedCat" items="${selectedCats}">
                               <c:if test="${selectedCat == category.id}">checked</c:if>
                        </c:forEach>>
                        <label class="form-check-label" for="c${category.id}" style="cursor: pointer;"><spring:message
                                code="bd.${category.name}"/> <span>(${category.cant})</span></label><br>
                    </c:forEach>
                </div>

            </div>


            <button class="apply-button mt-2" style="margin-left:5px;">
                <spring:message code="chefMenu.chefMenu.applyFilters"/>
            </button>
            <c:if test="${not empty selectedCats}">
                <button class="mt-2"
                        style="margin-left:5px;
                            padding: 10px 20px;
                            font-size: 16px;
                            font-weight: bold;
                            color: #ff0101;
                            background-color: transparent;
                            border: none;
                            cursor: pointer;
                            width: 85%;"
                        onClick="removeFilters('category', 'neighborhood')">
                    <u><spring:message code="chefMenu.chefMenu.cleanFilters"/></u>
                </button>
            </c:if>
        </form>
    </div>
    <div class="col-7">
        </c:if>
        <c:if test="${isSearch}">
        <div class="col-9">
            <h3>
                <spring:message arguments="${searchResult}" code="chefMenu.chefMenu.searchResults" htmlEscape="true"/>
            </h3>

            <div data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%"
                 data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                <div class="grid-container">
                    <c:forEach var="mainDish" items="${dishes}">
                        <div class="product no-hover">
                            <c:url value="/getImage/${mainDish.fkImage}" var="chefImageUrl"/>
                            <div data-bs-toggle="modal"
                                 onclick="mostrarModal('${mainDish.name}', ${mainDish.price}, ${mainDish.stock}, '${mainDish.description}','${chefImageUrl}')"
                                 style="cursor: pointer">
                                <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                    <spring:message code="image" var="noImage"/>
                                    <img src="${chefImageUrl}" alt="${noImage}"
                                         style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                </div>

                                <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${mainDish.name}</h3>
                                <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">
                                    <spring:message arguments="${mainDish.price}" code="chefMenu.chefMenu.price" htmlEscape="true"/>
                                </p>
                            </div>
                            <div class="row">
                                <div class="col">
                                    <spring:message code="chefMenu.chefMenu.quantity" var="quantity"/>
                                    <input type="number" min="0" max="${mainDish.stock}" id="cantidadInput${mainDish.id}" placeholder="${quantity}"/>
                                </div>
                                <div class="col">
                                    <button class="button2 mt-2"
                                            onclick="agregar('${mainDish.name}', document.getElementById('cantidadInput${mainDish.id}').value, ${mainDish.id}, parseInt('${mainDish.price}'.replace(/\./g, '')), ${mainDish.stock})"
                                            style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                        <spring:message code="chefMenu.chefMenu.add"/>
                                    </button>
                                </div>
                                <p>
                                    <spring:message arguments="${mainDish.stock}" code="chefMenu.chefMenu.remaining" htmlEscape="true"/>
                                </p>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>


            </c:if>

            <c:if test="${!isSearch}">
                <c:if test="${empty entries and empty mainDishes and empty desserts}">
                    <div class="text-center">
                        <h2><spring:message code="chefMenu.chefMenu.noResults"/></h2>
                        <c:url var="goHome" value="/"/>
                    </div>
                </c:if>


                <nav id="navbar-example2" class="navbar bg-light px-3 mb-3 sticky-top">
                    <ul class="nav nav-pills">
                        <c:if test="${not empty entries}">
                            <li class="nav-item">
                                <c:url var="goToEntries" value="/chefMenu/${user.id}/#entries"/>
                                <a class="nav-link" href="${goToEntries}">
                                    <spring:message code="chefMenu.chefMenu.starters"/>
                                </a>
                            </li>
                        </c:if>
                        <c:if test="${not empty mainDishes}">
                            <li class="nav-item">
                                <c:url var="goToMainDishes" value="/chefMenu/${user.id}/#mainDishes"/>
                                <a class="nav-link" href="${goToMainDishes}">
                                    <spring:message code="chefMenu.chefMenu.mainCourses"/>
                                </a>
                            </li>
                        </c:if>
                        <c:if test="${not empty desserts}">
                            <li class="nav-item">
                                <c:url var="goToDesserts" value="/chefMenu/${user.id}/#desserts"/>
                                <a class="nav-link" href="${goToDesserts}">
                                    <spring:message code="chefMenu.chefMenu.desserts"/>
                                </a>
                            </li>
                        </c:if>
                    </ul>
                </nav>
                <div style="
        height: 100%;
        /*overflow: auto;  Para habilitar el scrolling */
        /*border: 1px solid #ccc; !* Solo para visualización */
        padding: 10px; /* Espacio interior */
    " data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%"
                     data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                    <c:if test="${not empty entries}">
                        <h4 id="entries"><spring:message code="chefMenu.chefMenu.starters"/></h4>
                        <div class="grid-container">
                            <c:forEach var="entry" items="${entries}">
                                <div class="product no-hover">
                                    <c:url value="/getImage/${entry.fkImage}" var="chefImageUrl"/>
                                    <div data-bs-toggle="modal"
                                         onclick="mostrarModal('${entry.name}', '${entry.price}', ${entry.stock}, '${entry.description}','${chefImageUrl}')"
                                         style="cursor: pointer">
                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                            <spring:message code="image" var="noImage"/>
                                            <img src="${chefImageUrl}" alt="${noImage}"
                                                 style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                        </div>

                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${entry.name}</h3>
                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">
                                            <spring:message arguments="${entry.price}" code="chefMenu.chefMenu.price"
                                                            htmlEscape="true"/></p>
                                    </div>
                                    <div class="row">
                                        <div class="col">
                                            <input type="number" min="0" max="${entry.stock}" id="cantidadInput${entry.id}" placeholder=
                                                <spring:message code="chefMenu.chefMenu.quantity"/>/>
                                        </div>
                                        <div class="col">
                                            <button class="button2 mt-2"
                                                    onclick="agregar('${entry.name}', document.getElementById('cantidadInput${entry.id}').value, ${entry.id}, parseInt('${entry.price}'.replace(/\./g, '')), ${entry.stock})"
                                                    style="padding: 10px 20px; font-size: 16px;font-weight: bold;background-color: #5581cf; color:#fff; border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                <spring:message code="chefMenu.chefMenu.add"/>
                                            </button>
                                        </div>
                                        <p><spring:message arguments="${entry.stock}" code="chefMenu.chefMenu.remaining"
                                                           htmlEscape="true"/></p>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                    <c:if test="${not empty mainDishes}">
                        <h4 id="mainDishes"><spring:message code="chefMenu.chefMenu.mainCourses"/></h4>
                        <div class="grid-container">
                            <c:forEach var="mainDish" items="${mainDishes}">
                                <div class="product no-hover">
                                    <c:url value="/getImage/${mainDish.fkImage}" var="chefImageUrl"/>
                                    <div data-bs-toggle="modal"
                                         onclick="mostrarModal('${mainDish.name}', '${mainDish.price}', ${mainDish.stock}, '${mainDish.description}','${chefImageUrl}')"
                                         style="cursor: pointer">
                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                            <spring:message code="image" var="noImage"/>
                                            <img src="${chefImageUrl}" alt="${noImage}"
                                                 style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                        </div>

                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${mainDish.name}</h3>
                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">
                                            <spring:message arguments="${mainDish.price}" code="chefMenu.chefMenu.price"
                                                            htmlEscape="true"/></p>
                                    </div>
                                    <div class="row">
                                        <div class="col">
                                            <input type="number" min="0" max="${mainDish.stock}" id="cantidadInput${mainDish.id}" placeholder=
                                                <spring:message code="chefMenu.chefMenu.quantity"/>/>
                                        </div>
                                        <div class="col">
                                            <button class="button2 mt-2"
                                                    onclick="agregar('${mainDish.name}', document.getElementById('cantidadInput${mainDish.id}').value, ${mainDish.id}, parseInt('${mainDish.price}'.replace(/\./g, '')), ${mainDish.stock})"
                                                    style="padding: 10px 20px; font-size: 16px;font-weight: bold;background-color: #5581cf; color:#fff; border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                <spring:message code="chefMenu.chefMenu.add"/>
                                            </button>
                                        </div>
                                        <p><spring:message arguments="${mainDish.stock}"
                                                           code="chefMenu.chefMenu.remaining" htmlEscape="true"/></p>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                    <c:if test="${not empty desserts}">
                        <h4 id="desserts"><spring:message code="chefMenu.chefMenu.desserts"/></h4>
                        <div class="grid-container">
                            <c:forEach var="dessert" items="${desserts}">
                                <div class="product no-hover">
                                    <c:url value="/getImage/${dessert.fkImage}" var="chefImageUrl"/>
                                    <div data-bs-toggle="modal"
                                         onclick="mostrarModal('${dessert.name}', '${dessert.price}', ${dessert.stock}, '${dessert.description}','${chefImageUrl}')"
                                         style="cursor: pointer">
                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">
                                            <spring:message code="image" var="noImage"/>
                                            <img src="${chefImageUrl}" alt="${noImage}"
                                                 style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                        </div>

                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dessert.name}</h3>
                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">
                                            <spring:message arguments="${dessert.price}" code="chefMenu.chefMenu.price"
                                                            htmlEscape="true"/></p>
                                    </div>
                                    <div class="row">
                                        <div class="col">
                                            <input type="number" min="0" max="${dessert.stock}" id="cantidadInput${dessert.id}" placeholder=
                                                <spring:message code="chefMenu.chefMenu.quantity"/>/>
                                        </div>
                                        <div class="col">
                                            <button class="button2 mt-2"
                                                    onclick="agregar('${dessert.name}', document.getElementById('cantidadInput${dessert.id}').value, ${dessert.id}, parseInt('${dessert.price}'.replace(/\./g, '')), ${dessert.stock})"
                                                    style="padding: 10px 20px; font-size: 16px;font-weight: bold;background-color: #5581cf; color:#fff; border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                <spring:message code="chefMenu.chefMenu.add"/>
                                            </button>
                                        </div>
                                        <p><spring:message arguments="${dessert.stock}"
                                                           code="chefMenu.chefMenu.remaining" htmlEscape="true"/></p>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>
            </c:if>
        </div>


        <div class="col-3">
            <div class="card mx-1">
                <div class="card-body text-center">
                    <h3 class="card-title">Chef: ${user.name}</h3>

                    <div class="rating-container mb-0">
                        <div class="rating row justify-content-center">
                            <div class="col-auto">
                                <p style="color:black"><fmt:formatNumber value="${user.rating}" type="number" maxFractionDigits="2" /></p>
                            </div>
                            <div class="col-auto mx-2">
                                <c:forEach var="i" begin="1" end="${user.rating}">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-fill" viewBox="0 0 16 16">
                                        <path d="M3.612 15.443c-.386.198-.824-.149-.746-.592l.83-4.73L.173 6.765c-.329-.314-.158-.888.283-.95l4.898-.696L7.538.792c.197-.39.73-.39.927 0l2.184 4.327 4.898.696c.441.062.612.636.282.95l-3.522 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256z"/>
                                    </svg>
                                </c:forEach>
                                <c:if test="${user.rating % 1 != 0}">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star-half" viewBox="0 0 16 16">
                                        <path d="M5.354 5.119 7.538.792A.52.52 0 0 1 8 .5c.183 0 .366.097.465.292l2.184 4.327 4.898.696A.54.54 0 0 1 16 6.32a.55.55 0 0 1-.17.445l-3.523 3.356.83 4.73c.078.443-.36.79-.746.592L8 13.187l-4.389 2.256a.5.5 0 0 1-.146.05c-.342.06-.668-.254-.6-.642l.83-4.73L.173 6.765a.55.55 0 0 1-.172-.403.6.6 0 0 1 .085-.302.51.51 0 0 1 .37-.245zM8 12.027a.5.5 0 0 1 .232.056l3.686 1.894-.694-3.957a.56.56 0 0 1 .162-.505l2.907-2.77-4.052-.576a.53.53 0 0 1-.393-.288L8.001 2.223 8 2.226z"/>
                                    </svg>
                                    <c:forEach var="i" begin="${user.rating}" end="3">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                            <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                        </svg>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${user.rating % 1 == 0}">
                                    <c:forEach var="i" begin="${user.rating}" end="4">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-star" viewBox="0 0 16 16">
                                            <path d="M2.866 14.85c-.078.444.36.791.746.593l4.39-2.256 4.389 2.256c.386.198.824-.149.746-.592l-.83-4.73 3.522-3.356c.33-.314.16-.888-.282-.95l-4.898-.696L8.465.792a.513.513 0 0 0-.927 0L5.354 5.12l-4.898.696c-.441.062-.612.636-.283.95l3.523 3.356-.83 4.73zm4.905-2.767-3.686 1.894.694-3.957a.56.56 0 0 0-.163-.505L1.71 6.745l4.052-.576a.53.53 0 0 0 .393-.288L8 2.223l1.847 3.658a.53.53 0 0 0 .393.288l4.052.575-2.906 2.77a.56.56 0 0 0-.163.506l.694 3.957-3.686-1.894a.5.5 0 0 0-.461 0z"/>
                                        </svg>
                                    </c:forEach>
                                </c:if>
                            </div>
                            <div class="col-auto ml-2">
                                <p class="ml-0" style="color:black">(${user.ratingQty})</p>
                            </div>
                        </div>
                        <div class="row mt-0">
                            <c:url value="/chef/rating/${user.id}" var="rating" />
                            <a href="${rating}">
                                Ver reseñas
                            </a>
                        </div>
                    </div>


                    <h6>
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-geo-alt-fill" viewBox="0 0 16 16">
                            <path d="M8 16s6-5.686 6-10A6 6 0 0 0 2 6c0 4.314 6 10 6 10m0-7a3 3 0 1 1 0-6 3 3 0 0 1 0 6"/>
                        </svg> ${user.neighborhood.name}
                    </h6>
                    <c:url value="/getImage/${user.fkImage}" var="chefImageUrl"/>
                    <img src="${chefImageUrl}" class="img-fluid mb-3" alt="${noImage}"
                         style="height: 200px; width: auto;">
                    <p>${user.description}</p>
                    <div class="col">
                        <button id="compartirBtn" class="button-outline">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-share-fill" viewBox="0 0 16 16">
                                <path d="M11 2.5a2.5 2.5 0 1 1 .603 1.628l-6.718 3.12a2.5 2.5 0 0 1 0 1.504l6.718 3.12a2.5 2.5 0 1 1-.488.876l-6.718-3.12a2.5 2.5 0 1 1 0-3.256l6.718-3.12A2.5 2.5 0 0 1 11 2.5"/>
                            </svg>
                            <spring:message code="chefMenu.chefMenu.shareChef"/></button>
                    </div>
                </div>
            </div>

            <div class="mx-1" id="div-total" style="display:none;">
                <h3><spring:message code="chefMenu.chefMenu.myCart"/></h3>
                <ol class="list-group list-group-numbered" id="carrito"></ol>
                <div class="d-flex justify-content-between">
                    <h4>Total</h4>
                    <h4 class="me-1">$ <b id="precio-total"> 0 </b></h4>
                </div>

                <c:url value="/chefMenu/${user.id}/makeOrder" var="makeOrder"/>
                <form:form action="${makeOrder}" method="post" modelAttribute="json">
                    <input type="hidden" id="orderInput" name="json" value="">
                    <input type="submit" class="button" value=<spring:message code="chefMenu.chefMenu.Order"/> id="pedirBtn" disabled>
                </form:form>
            </div>

        </div>
    </div>

    </c:if>
    <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="noStockToast" role="alert"
         aria-live="assertive" aria-atomic="true" data-bs-delay="7500" data-bs-autohide="true"
         style="background-color: #ff0101;">
        <div class="d-flex">
            <div class="toast-body">
                <spring:message code="chefMenu.chefMenu.notEnoughStock"/>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"
                    aria-label="Close"></button>
        </div>
    </div>
    <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="copiedToast" role="alert"
         aria-live="assertive" aria-atomic="true" data-bs-delay="7500" data-bs-autohide="true"
         style="background-color: #ff0101;">
        <div class="d-flex">
            <div class="toast-body">
                <spring:message code="chefMenu.chefMenu.copiedUrl"/>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"
                    aria-label="Close"></button>
        </div>
    </div>

    <div class="modal fade" id="dishModal" tabindex="-1" aria-labelledby="dishModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="dishModalLabel"><span id="modalDishName"></span></h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <div class="row">
                        <div class="col-md-6">
                            <img src="" alt="${noImage}" class="img-fluid">
                        </div>
                        <div class="col-md-6">
                            <p><strong><spring:message code="chefMenu.chefMenu.price1"/></strong> <span
                                    id="modalDishPrice"></span></p>
                            <p><strong><spring:message code="chefMenu.chefMenu.remaining1"/></strong> <span
                                    id="modalDishStock"></span></p>
                            <!-- Otros detalles del plato aquí -->
                            <hr>
                            <!-- Descripción del plato -->
                            <p><span id="modalDishDescription"></span></p>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal"><spring:message
                            code="chefMenu.chefMenu.close"/></button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js"
            integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3"
            crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js"
            integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V"
            crossorigin="anonymous"></script>
    <script>

        function mostrarModal(nombre, precio, stock, descripcion, img) {
            // Actualizar el contenido del modal con la información del plato seleccionado
            document.getElementById("modalDishName").textContent = nombre;
            document.getElementById("modalDishPrice").textContent = "$" + precio;
            document.getElementById("modalDishStock").textContent = stock;
            document.getElementById("modalDishDescription").textContent = descripcion;
            var imgElement = document.querySelector("#dishModal .modal-body .col-md-6 img");
            imgElement.src = img;
            // Mostrar el modal
            var dishModal = new bootstrap.Modal(document.getElementById('dishModal'));
            dishModal.show();
        }

        document.getElementById('compartirBtn').addEventListener('click', function () {
            // Obtener la URL actual del navegador
            var url = window.location.href;

            // Crear un elemento de entrada de texto temporal
            var input = document.createElement('input');
            input.setAttribute('value', url);
            document.body.appendChild(input);

            // Seleccionar y copiar el contenido del elemento de entrada de texto
            input.select();
            document.execCommand('copy');

            // Eliminar el elemento de entrada de texto temporal
            document.body.removeChild(input);

            // Mostrar un mensaje de éxito (opcional)
            var Toast3 = new bootstrap.Toast(document.getElementById('copiedToast'));
            Toast3.show();
        });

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
