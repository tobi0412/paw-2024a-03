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
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="favicon.jsp" %>
</head>
<script>
    var order = [];

    function enviarPedido() {

        var xhr = new XMLHttpRequest();
        var url = "/makeOrder";
        xhr.open("POST", url, true);
        xhr.setRequestHeader("Content-Type", "application/json");

        // Manejar la respuesta del servidor
        xhr.onreadystatechange = function () {
            if (xhr.readyState === 4 && xhr.status === 200) {
                // Manejar la respuesta del servidor si es necesario
                console.log("Pedido realizado exitosamente.");
            }
        };

        // Convertir el vector order a JSON y enviarlo al servidor
        xhr.send(JSON.stringify(order));
    }

    function agregar(name, cant, id, price, stock) {
        if (cant > 0) {
            // Verificar si el elemento ya está en el carrito
            var index = order.findIndex(item => item.id === id);
            if (index !== -1) {
                // Si el elemento ya está en el carrito, actualizar la cantidad y el subtotal
                order[index].cant += parseInt(cant);
                if(order[index].cant > parseInt(stock)){
                    let disp = parseInt(stock) - order[index].cant;
                    disp += parseInt(cant);
                    alert("No hay stock disponible para "+order[index].cant+" unidades, quedan disponibles "+disp+" unidades");
                    order[index].cant -= parseInt(cant);
                }else{
                    var totalPrice = order[index].cant * price;
                    var item = document.getElementById("item_" + id);
                    var itemContent = item.querySelector(".ms-2");
                    var badge = item.querySelector(".badge");
                    var subtotal = item.querySelector("p");
                    itemContent.innerHTML = '<div class="fw-bold">' + name + '</div> Cantidad: ' + order[index].cant;
                    badge.textContent = order[index].cant;
                    subtotal.textContent = 'Subtotal: $' + totalPrice.toFixed(0);
                }
            } else {
                // Si el elemento no está en el carrito, agregarlo
                if(parseInt(cant) > parseInt(stock)){
                    alert("No hay suficiente stock, stock disponible: "+stock);
                }else{
                    order.push({ id: id, cant: parseInt(cant) });
                    var totalPrice = cant * price; // Calcula el precio total
                    var newItem = document.createElement("li");
                    newItem.className = "list-group-item d-flex justify-content-between align-items-start";
                    newItem.id = "item_" + id;

                    // Creamos el contenido interno del elemento
                    var itemContent = '<div class="ms-2"><div class="fw-bold" style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">' + name + '</div> Cantidad: ' + cant + '</div>';
                    itemContent += '<p>Subtotal: $' + totalPrice.toFixed(0) + '</p>'; // Precio total en una línea separada
                    itemContent += '<span class="badge bg-primary rounded-pill">' + cant + '</span>';
                    itemContent += '<button onclick="eliminarDelCarrito(' + id + ')"><i class="fas fa-times text-muted"></i></button>'; // Botón con ícono de cruz gris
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
            var subtotalString = item.querySelector("p").textContent;
            var subtotal = parseFloat(subtotalString.replace("Subtotal: $", ""));
            total += subtotal;
        });
        document.getElementById("precio-total").textContent = total.toFixed(0);
    }

</script>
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
                            <input type="number" id="cantidadInput${dish.id}" placeholder="Cantidad" />
                        </div>
                        <div class="col">
                            <button class="button3" onclick="agregar('${dish.name}', document.getElementById('cantidadInput${dish.id}').value, ${dish.id}, ${dish.price}, ${dish.stock})">Agregar</button>
                        </div>
                        <p>Quedan ${dish.stock} porciones</p>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    <div class="col-4">
        <div class="card mt-5">
             <div class="card-body text-center">
                  <h2 class="card-title">Chef: ${user.name}</h2>
                 <c:url value="/getImage/${user.fk_image}" var="chefImageUrl" />
                 <img src="${chefImageUrl}" class="img-fluid rounded-circle mb-3" alt="Foto de Perfil" style="width: 150px; height: 150px;">
             </div>
        </div>


        <h3>Mi carrito: </h3>
        <ol class="list-group list-group-numbered" id="carrito">


        </ol>
        <h4>Total: $<b id="precio-total"> 0 </b></h4>
        <button class="button" onclick="enviarPedido()">Pedir</button>
    </div>
</div>


<%--    <br/>--%>
<%--    <br/>--%>
<%--    <div class="row fixed-bottom">--%>
<%--        <nav aria-label="Page navigation example">--%>
<%--            <ul class="pagination justify-content-center">--%>
<%--                <li class="page-item">--%>
<%--                    <c:choose>--%>
<%--                        <c:when test="${page > 1}">--%>
<%--                            <a class="page-link" href="${prevPage}" aria-label="Previous">--%>
<%--                                <span aria-hidden="true">&laquo;</span>--%>
<%--                            </a>--%>
<%--                        </c:when>--%>
<%--                        <c:otherwise>--%>
<%--                            <span class="page-link" aria-hidden="true">&laquo;</span>--%>
<%--                        </c:otherwise>--%>
<%--                    </c:choose>--%>
<%--                </li>--%>

<%--                <li class="page-item">--%>
<%--                    <c:url var="currentPage" value="/showDish/${page}" />--%>
<%--                    <a class="page-link" href="#" aria-label="Current">${page}</a>--%>
<%--                </li>--%>

<%--                <li class="page-item">--%>
<%--                    <c:choose>--%>
<%--                        <c:when test="${dishes.size() > 0}">--%>
<%--                            <a class="page-link" href="${nextPage}" aria-label="Next">--%>
<%--                                <span aria-hidden="true">&raquo;</span>--%>
<%--                            </a>--%>
<%--                        </c:when>--%>
<%--                        <c:otherwise>--%>
<%--                            <span class="page-link" aria-hidden="true">&raquo;</span>--%>
<%--                        </c:otherwise>--%>
<%--                    </c:choose>--%>
<%--                </li>--%>
<%--            </ul>--%>
<%--        </nav>--%>
<%--    </div>--%>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>
