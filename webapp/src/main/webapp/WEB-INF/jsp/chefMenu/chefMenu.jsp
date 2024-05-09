<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html>
<head>
    <title>Menu de ${user.name}</title>
<%--    <c:url var="cssUrl" value="/css/style.css" />--%>
<%--    <link href="${cssUrl}" rel="stylesheet"/>--%>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<script>
    var order = [];
    function validateSearch() {
        var searchInput = document.getElementById('search-input').value.trim();
        if (searchInput === '') {
            return false; // Impide que se envíe el formulario
        }
        // Si se ha ingresado texto, el formulario se enviará normalmente
        return true;
    }

    function actualizarCampoOrder() {
        // Obtener el campo oculto
        var orderInput = document.getElementById("orderInput");
        // Asignar el valor de la variable order al campo oculto
        orderInput.value = JSON.stringify(order);
    }

    function agregar(name, cant, id, price, stock) {
        var toastElement = document.getElementById('noStockToast');
        if (cant > 0) {
            // Verificar si el elemento ya está en el carrito
            var index = order.findIndex(item => item.id === id);
            if (index !== -1) {
                // Si el elemento ya está en el carrito, actualizar la cantidad y el subtotal
                order[index].cant += parseInt(cant);
                if(order[index].cant > parseInt(stock)){
                    let disp = parseInt(stock) - order[index].cant;
                    disp += parseInt(cant);
                    var Toast = new bootstrap.Toast(toastElement);
                    Toast.show();
                    order[index].cant -= parseInt(cant);
                }else{

                    var totalPrice = order[index].cant * price;
                    var item = document.getElementById("item_" + id);
                    var itemContent = item.querySelector(".ms-2");
                    var badge = item.querySelector(".badge");

                    var subtotal = item.querySelector("p");
                    totalPrice = (totalPrice).toFixed(0);
                    totalPrice = totalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
                    subtotal.textContent= 'Subtotal: $' + totalPrice;
                    itemContent.innerHTML = '<div class="fw-bold">' + name + '</div> Cantidad: ' + order[index].cant;
                    //badge.textContent = order[index].cant;
                    actualizarCampoOrder();

                }
            } else {
                // Si el elemento no está en el carrito, agregarlo
                if(parseInt(cant) > parseInt(stock)){
                    var Toast2 = new bootstrap.Toast(toastElement);
                    Toast2.show();
                }else {
                    order.push({id: id, cant: parseInt(cant)});
                    var totalPrice = cant * price; // Calcula el precio total
                    var newItem = document.createElement("li");
                    newItem.className = "list-group-item d-flex justify-content-between align-items-start";
                    newItem.id = "item_" + id;

                    // Creamos el contenido interno del elemento
                    var itemContent = '<div class="ms-2"><div class="fw-bold" style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">' + name + '</div> Cantidad: ' + cant + '</div>';
                    totalPrice = totalPrice.toFixed(0);
                    totalPrice = totalPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
                    itemContent += '<p>Subtotal: $' + totalPrice + '</p>'; // Precio total en una línea separada
                    itemContent += '<button onclick="eliminarDelCarrito(' + id + ')" class="btn btn-link"><i class="fas fa-times text-muted"></i></button>';
                    newItem.innerHTML = itemContent;

                    // Agregamos el nuevo elemento a la lista
                    document.getElementById("carrito").appendChild(newItem);
                }
            }

            // Actualizar el precio total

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
    <h2>Está página es inválida</h2>
</c:if>

<c:if test="${user.isChef == true}">

            <div class="row justify-content-center">
                <div class="col-md-6 mt-4">
                    <c:url value="/chefMenu/${user.id}/searchDish" var="searchDish"/>
                    <form:form action="${searchDish}" method="get" modelAttribute="search" onsubmit="return validateSearch()" enctype="multipart/form-data">
                        <div class="input-group mb-3">
                            <input type="text" class="form-control" id="search-input" path="text" name="text" placeholder="Filtrar por nombre de plato" />

                            <div class="input-group-append">
                                <button class="button" type="submit">Buscar</button>
                            </div>
                        </div>
                    </form:form>
                </div>
            </div>

        <div class="row">
            <c:if test="${!isSearch}">
            <div class="col-2">
            <form method="get">
                <div class="row">
                    <h6>Filtrar por Categoría:</h6>
                </div>
                <div class="row ml-4">
                    <div class="form-check lista-scroll">
                        <c:forEach var="category" items="${categories}">
                            <input class="form-check-input" type="checkbox" name="category" value="${category.id}" id="c${category.id}"
                            <c:forEach var="selectedCat" items="${selectedCats}">
                                   <c:if test="${selectedCat == category.id}">checked</c:if>
                            </c:forEach>>
                            <label class="form-check-label" for="c${category.id}" style="cursor: pointer;">${category.name} <span>(${category.cant})</span></label><br>
                        </c:forEach>
                    </div>

                </div>
                <div class="row">
                    <br>
                </div>

                <button class="apply-button">Aplicar Filtros</button>
                <c:if test="${not empty selectedCats}">
                    <button class="apply-button" style="margin-top:5px" onClick="removeFilters('category', 'neighborhood')">Limpiar Filtros</button>
                </c:if>
            </form>
        </div>
                <div class="col-7">
            </c:if>
            <c:if test="${isSearch}">
                <div class="col-9">
                    <h3>Resultado de busqueda para <i>${searchResult}</i></h3>

                    <div data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%" data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                        <div class="grid-container">
                            <c:forEach var="mainDish" items="${dishes}">
                                <div class="product">
                                    <c:url value="/getImage/${mainDish.fkImage}" var="chefImageUrl" />
                                    <div data-bs-toggle="modal"  onclick="mostrarModal('${mainDish.name}', ${mainDish.price}, ${mainDish.stock}, '${mainDish.description}','${chefImageUrl}')" style="cursor: pointer">
                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">

                                            <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                        </div>

                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${mainDish.name}</h3>
                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${mainDish.price}</p>
                                    </div>
                                    <div class="row">
                                        <div class="col">
                                            <input type="number" id="cantidadInput${mainDish.id}" placeholder="Cantidad" />
                                        </div>
                                        <div class="col">
                                            <button class="button2 mt-2"  onclick="agregar('${mainDish.name}', document.getElementById('cantidadInput${mainDish.id}').value, ${mainDish.id}, parseInt('${mainDish.price}'.replace(/\./g, '')), ${mainDish.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                Agregar
                                            </button>
                                        </div>
                                        <p>Quedan ${mainDish.stock} porciones</p>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>


            </c:if>
            <c:forEach var="category" items="${categories}">
                <c:forEach var="selectedCat" items="${selectedCats}">
                    <c:if test="${selectedCat == category.id}">
                        <button type="button" class="chipbutton" onclick="removeFilterFromURL('category', '${category.id}')">
                                ${category.name}
                            <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                                <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"></path>
                            </svg>
                        </button>
                    </c:if>
                </c:forEach>
            </c:forEach>

            <c:if test="${entries.size()==0 and mainDishes.size() == 0 and dessert.size()==0}">
                <div class="text-center">
                    <h2>No se encontraron resultados</h2>
                    <c:url var="goHome" value="/landing" />
                </div>
            </c:if>


                    <nav id="navbar-example2" class="navbar bg-light px-3 mb-3">
                        <ul class="nav nav-pills">
                            <c:if test="${entries.size() > 0}">
                                <li class="nav-item">
                                    <a class="nav-link" href="#scrollspyHeading1">Entradas</a>
                                </li>
                            </c:if>
                            <c:if test="${mainDishes.size() > 0}">
                                <li class="nav-item">
                                    <a class="nav-link" href="#scrollspyHeading2">Platos Principales</a>
                                </li>
                            </c:if>
                            <c:if test="${desserts.size() > 0}">
                                <li class="nav-item">
                                    <a class="nav-link" href="#scrollspyHeading3">Postres</a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>
                    <c:if test="${entries.size() > 0}">
                        <div data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%" data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                            <h4 id="scrollspyHeading1">Entradas</h4>
                            <div class="grid-container">
                                <c:forEach var="entry" items="${entries}">
                                    <div class="product">
                                        <c:url value="/getImage/${entry.fkImage}" var="chefImageUrl" />
                                        <div data-bs-toggle="modal"  onclick="mostrarModal('${entry.name}', ${entry.price}, ${entry.stock}, '${entry.description}','${chefImageUrl}')" style="cursor: pointer">
                                            <div style="max-width: 100%; height: 120px; overflow: hidden;">

                                                <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                            </div>

                                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${entry.name}</h3>
                                            <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dish.price}</p>
                                        </div>
                                        <div class="row">
                                            <div class="col">
                                                <input type="number" id="cantidadInput${entry.id}" placeholder="Cantidad" />
                                            </div>
                                            <div class="col">
                                                <button class="button2 mt-2"  onclick="agregar('${entry.name}', document.getElementById('cantidadInput${entry.id}').value, ${entry.id}, parseInt('${entry.price}'.replace(/\./g, '')), ${entry.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                    Agregar
                                                </button>
                                            </div>
                                            <p>Quedan ${entry.stock} porciones</p>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>
                    <c:if test="${mainDishes.size() > 0}">
                        <div data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%" data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                            <h4 id="scrollspyHeading2">Platos Principales</h4>
                            <div class="grid-container">
                                <c:forEach var="mainDish" items="${mainDishes}">
                                    <div class="product">
                                        <c:url value="/getImage/${mainDish.fkImage}" var="chefImageUrl" />
                                        <div data-bs-toggle="modal"  onclick="mostrarModal('${mainDish.name}', ${mainDish.price}, ${mainDish.stock}, '${mainDish.description}','${chefImageUrl}')" style="cursor: pointer">
                                            <div style="max-width: 100%; height: 120px; overflow: hidden;">

                                                <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                            </div>

                                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${mainDish.name}</h3>
                                            <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${mainDish.price}</p>
                                        </div>
                                        <div class="row">
                                            <div class="col">
                                                <input type="number" id="cantidadInput${mainDish.id}" placeholder="Cantidad" />
                                            </div>
                                            <div class="col">
                                                <button class="button2 mt-2"  onclick="agregar('${mainDish.name}', document.getElementById('cantidadInput${mainDish.id}').value, ${mainDish.id}, parseInt('${mainDish.price}'.replace(/\./g, '')), ${mainDish.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                    Agregar
                                                </button>
                                            </div>
                                            <p>Quedan ${mainDish.stock} porciones</p>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>
                    <c:if test="${desserts.size() > 0}">
                        <div data-bs-spy="scroll" data-bs-target="#navbar-example2" data-bs-root-margin="0px 0px -40%" data-bs-smooth-scroll="true" class="scrollspy-example bg-light p-3 rounded-2" tabindex="0">
                            <h4 id="scrollspyHeading3">Postres</h4>
                            <div class="grid-container">
                                <c:forEach var="dessert" items="${desserts}">
                                    <div class="product">
                                        <c:url value="/getImage/${dessert.fkImage}" var="chefImageUrl" />
                                        <div data-bs-toggle="modal"  onclick="mostrarModal('${dessert.name}', ${dessert.price}, ${dessert.stock}, '${dessert.description}','${chefImageUrl}')" style="cursor: pointer">
                                            <div style="max-width: 100%; height: 120px; overflow: hidden;">

                                                <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                                            </div>

                                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dessert.name}</h3>
                                            <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dessert.price}</p>
                                        </div>
                                        <div class="row">
                                            <div class="col">
                                                <input type="number" id="cantidadInput${dessert.id}" placeholder="Cantidad" />
                                            </div>
                                            <div class="col">
                                                <button class="button2 mt-2"  onclick="agregar('${dessert.name}', document.getElementById('cantidadInput${dessert.id}').value, ${dessert.id}, parseInt('${dessert.price}'.replace(/\./g, '')), ${dessert.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">
                                                    Agregar
                                                </button>
                                            </div>
                                            <p>Quedan ${dessert.stock} porciones</p>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>
                    </div>


<%--                    <c:if test="${entries.size() > 0}">--%>
<%--                        <div class="row">--%>
<%--                            <h2>Entradas</h2>--%>
<%--                        </div>--%>
<%--                        <div class="grid-container">--%>
<%--                            <c:forEach var="entry" items="${entries}">--%>
<%--                                <div class="product">--%>
<%--                                    <c:url value="/getImage/${entry.fkImage}" var="chefImageUrl" />--%>
<%--                                    <div data-bs-toggle="modal"  onclick="mostrarModal('${entry.name}', ${entry.price}, ${entry.stock}, '${entry.description}','${chefImageUrl}')" style="cursor: pointer">--%>
<%--                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">--%>

<%--                                            <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">--%>
<%--                                        </div>--%>

<%--                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${entry.name}</h3>--%>
<%--                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dish.price}</p>--%>
<%--                                    </div>--%>
<%--                                    <div class="row">--%>
<%--                                        <div class="col">--%>
<%--                                            <input type="number" id="cantidadInput${entry.id}" placeholder="Cantidad" />--%>
<%--                                        </div>--%>
<%--                                        <div class="col">--%>
<%--                                            <button class="button2 mt-2"  onclick="agregar('${entry.name}', document.getElementById('cantidadInput${entry.id}').value, ${entry.id}, parseInt('${entry.price}'.replace(/\./g, '')), ${entry.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">--%>
<%--                                                Agregar--%>
<%--                                            </button>--%>
<%--                                        </div>--%>
<%--                                        <p>Quedan ${entry.stock} porciones</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </c:forEach>--%>
<%--                        </div>--%>
<%--                    </c:if>--%>
<%--                    <c:if test="${mainDishes.size() > 0}">--%>
<%--                        <div class="row">--%>
<%--                            <h2>Platos Principales</h2>--%>
<%--                        </div>--%>
<%--                        <div class="grid-container">--%>
<%--                            <c:forEach var="mainDish" items="${mainDishes}">--%>
<%--                                <div class="product">--%>
<%--                                    <c:url value="/getImage/${mainDish.fkImage}" var="chefImageUrl" />--%>
<%--                                    <div data-bs-toggle="modal"  onclick="mostrarModal('${mainDish.name}', ${mainDish.price}, ${mainDish.stock}, '${mainDish.description}','${chefImageUrl}')" style="cursor: pointer">--%>
<%--                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">--%>

<%--                                            <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">--%>
<%--                                        </div>--%>

<%--                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${mainDish.name}</h3>--%>
<%--                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${mainDish.price}</p>--%>
<%--                                    </div>--%>
<%--                                    <div class="row">--%>
<%--                                        <div class="col">--%>
<%--                                            <input type="number" id="cantidadInput${mainDish.id}" placeholder="Cantidad" />--%>
<%--                                        </div>--%>
<%--                                        <div class="col">--%>
<%--                                            <button class="button2 mt-2"  onclick="agregar('${mainDish.name}', document.getElementById('cantidadInput${mainDish.id}').value, ${mainDish.id}, parseInt('${mainDish.price}'.replace(/\./g, '')), ${mainDish.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">--%>
<%--                                                Agregar--%>
<%--                                            </button>--%>
<%--                                        </div>--%>
<%--                                        <p>Quedan ${mainDish.stock} porciones</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </c:forEach>--%>
<%--                        </div>--%>
<%--                    </c:if>--%>

<%--                    <c:if test="${desserts.size() > 0}">--%>
<%--                        <div class="row">--%>
<%--                            <h2>Postres</h2>--%>
<%--                        </div>--%>
<%--                        <div class="grid-container">--%>
<%--                            <c:forEach var="dessert" items="${desserts}">--%>
<%--                                <div class="product">--%>
<%--                                    <c:url value="/getImage/${dessert.fkImage}" var="chefImageUrl" />--%>
<%--                                    <div data-bs-toggle="modal"  onclick="mostrarModal('${dessert.name}', ${dessert.price}, ${dessert.stock}, '${dessert.description}','${chefImageUrl}')" style="cursor: pointer">--%>
<%--                                        <div style="max-width: 100%; height: 120px; overflow: hidden;">--%>

<%--                                            <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">--%>
<%--                                        </div>--%>

<%--                                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dessert.name}</h3>--%>
<%--                                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dessert.price}</p>--%>
<%--                                    </div>--%>
<%--                                    <div class="row">--%>
<%--                                        <div class="col">--%>
<%--                                            <input type="number" id="cantidadInput${dessert.id}" placeholder="Cantidad" />--%>
<%--                                        </div>--%>
<%--                                        <div class="col">--%>
<%--                                            <button class="button2 mt-2"  onclick="agregar('${dessert.name}', document.getElementById('cantidadInput${dessert.id}').value, ${dessert.id}, parseInt('${dessert.price}'.replace(/\./g, '')), ${dessert.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">--%>
<%--                                                Agregar--%>
<%--                                            </button>--%>
<%--                                        </div>--%>
<%--                                        <p>Quedan ${dessert.stock} porciones</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </c:forEach>--%>
<%--                        </div>--%>
<%--                    </c:if>--%>

<%--            <div class="grid-container" style="margin:10px;">--%>
<%--                <c:set var="currentStep" value="" />--%>
<%--                <c:forEach var="dish" items="${dishes}">--%>
<%--                    <!-- Verificar si el paso actual es diferente al anterior -->--%>
<%--                    <c:if test="${!isSearch}">--%>
<%--                        <c:if test="${dish.fkStep ne currentStep}">--%>
<%--                            <!-- Mostrar el encabezado correspondiente -->--%>
<%--                            <c:choose>--%>
<%--                                <c:when test="${dish.fkStep eq 1}">--%>
<%--                                <div class="row">--%>
<%--                                    <h2>Entradas</h2>--%>
<%--                                </div>--%>
<%--                                </c:when>--%>
<%--                                <c:when test="${dish.fkStep eq 2}">--%>
<%--                                    <div class="row">--%>
<%--                                        <h2>Platos Principales</h2>--%>
<%--                                    </div>--%>
<%--                                </c:when>--%>
<%--                                <c:when test="${dish.fkStep eq 3}">--%>
<%--                                    <div class="row">--%>
<%--                                        <h2>Postres</h2>--%>
<%--                                    </div>--%>
<%--                                </c:when>--%>
<%--                            </c:choose>--%>
<%--                            <!-- Actualizar el valor del paso actual -->--%>
<%--                            <c:set var="currentStep" value="${dish.fkStep}" />--%>
<%--                        </c:if>--%>
<%--                    </c:if>--%>
<%--                    <!-- Aquí va el código para mostrar cada plato -->--%>
<%--                    <div class="product">--%>
<%--                        <c:url value="/getImage/${dish.fkImage}" var="chefImageUrl" />--%>
<%--                        <div data-bs-toggle="modal"  onclick="mostrarModal('${dish.name}', ${dish.price}, ${dish.stock}, '${dish.description}','${chefImageUrl}')" style="cursor: pointer">--%>
<%--                            <div style="max-width: 100%; height: 120px; overflow: hidden;">--%>

<%--                                <img src="${chefImageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">--%>
<%--                            </div>--%>

<%--                            <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">${dish.name}</h3>--%>
<%--                            <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">Precio: $${dish.price}</p>--%>
<%--                        </div>--%>
<%--                        <div class="row">--%>
<%--                            <div class="col">--%>
<%--                                <input type="number" id="cantidadInput${dish.id}" placeholder="Cantidad" />--%>
<%--                            </div>--%>
<%--                            <div class="col">--%>
<%--                                <button class="button2 mt-2"  onclick="agregar('${dish.name}', document.getElementById('cantidadInput${dish.id}').value, ${dish.id}, parseInt('${dish.price}'.replace(/\./g, '')), ${dish.stock})" style="padding: 10px 20px; font-size: 16px;font-weight: bold;color: #fff;background-color: #ff0101;border: none;border-radius: 5px;cursor: pointer;transition: background-color 0.3s ease;">--%>
<%--                                    Agregar--%>
<%--                                </button>--%>
<%--                            </div>--%>
<%--                            <p>Quedan ${dish.stock} porciones</p>--%>
<%--                        </div>--%>
<%--                    </div>--%>

<%--                </c:forEach>--%>

<%--            </div>--%>
<%--        </div>--%>

        <div class="col-3">
            <div class="card" style="margin:10px;">
                 <div class="card-body text-center">
                      <h2 class="card-title">Chef: ${user.name}</h2>
                     <c:url value="/getImage/${user.fkImage}" var="chefImageUrl" />
                     <img src="${chefImageUrl}" class="img-fluid mb-3" alt="Foto de Perfil" style="width: 150px; height: 150px;">
                     <p>${user.description}</p>
                     <div class="col">
                         <button id="compartirBtn" class="button">Compartir Chef</button>
                     </div>
                 </div>
            </div>


            <h3>Mi carrito: </h3>
            <ol class="list-group list-group-numbered" id="carrito">


            </ol>
            <h4>Total: $<b id="precio-total"> 0 </b></h4>
            <c:url value="/chefMenu/makeOrder" var="makeOrder"/>
            <form:form action="${makeOrder}" method="post" modelAttribute="json">
                <input type="hidden" id="orderInput" name="json" value="">
                <input type="submit" class="button" value="Pedir" id="pedirBtn" disabled>

            </form:form>
        </div>
    </div>
</c:if>
                <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="noStockToast" role="alert" aria-live="assertive" aria-atomic="true" data-bs-delay="5000" data-bs-autohide="true" style="background-color: #ff0101;">
                    <div class="d-flex">
                        <div class="toast-body">
                            No hay suficiente stock.
                        </div>
                        <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
                    </div>
                </div>
                <div class="toast align-items-center text-white fixed-bottom mx-auto mb-3" id="copiedToast" role="alert" aria-live="assertive" aria-atomic="true" data-bs-delay="5000" data-bs-autohide="true" style="background-color: #ff0101;">
                    <div class="d-flex">
                        <div class="toast-body">
                            La URL se ha copiado al portapapeles.
                        </div>
                        <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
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
                                        <img src="" alt="Imagen" class="img-fluid">
                                    </div>
                                    <div class="col-md-6">
                                        <p><strong>Precio:</strong> <span id="modalDishPrice"></span></p>
                                        <p><strong>Quedan:</strong> <span id="modalDishStock"></span></p>
                                        <!-- Otros detalles del plato aquí -->
                                        <hr>
                                        <!-- Descripción del plato -->
                                        <p><span id="modalDishDescription"></span></p>
                                    </div>
                                </div>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
                            </div>
                        </div>
                    </div>
                </div>



                <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
<script>

    function mostrarModal(nombre, precio, stock, descripcion, img) {
        // Actualizar el contenido del modal con la información del plato seleccionado
        document.getElementById("modalDishName").textContent = nombre;
        document.getElementById("modalDishPrice").textContent = "$" + precio;
        document.getElementById("modalDishStock").textContent = "Quedan: " + stock + " porciones";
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
        var Toast3 = new bootstrap.Toast(document.getElementById('copedToast'));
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
