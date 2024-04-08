<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LunchBox - <c:out value="${dish.name}"/></title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
</head>

<body>
    <div class="container product-card">
        <div class="row">
            <c:if test="${empty errorMessage}">
                <div class="col-md-6">
                <!--TODO: traer img de la BD-->
                    <c:url value="/getImage/${dish.fk_image}" var="imageUrl" />
                    <div style="max-width: 100%; height: 320px; overflow: hidden;">
                        <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                    </div>

                </div>
                <div class="col-md-6">
                    <h3> <c:out value="${dish.name}"/></h3>
                    <p><b>Descripción:</b> <c:out value="${dish.description}"/> </p>
                    <p><b>Precio:</b> $<c:out value="${dish.price}"/></p>
                    <p><b>Mail de contacto:</b> <c:out value="${dish.mail}"/></p>
                    <p><b>Teléfono de contacto:</b> <c:out value="${dish.phone}"/></p>
                </div>

            </div>
            <div class="row mt-4">
                <div class="col">
                    <c:url var="goBack" value="/showDish"/>
                    <a href="${goBack}">
                        <button class="w-100">Volver</button>
                    </a>
                </div>
                <div class="col">
                    <button id="compartirBtn" class="w-100">Compartir</button>
                </div>
                <div class="col">
                    <a id="pedirBtn" href="#"><button class="w-100">Pedir por Whatsapp</button></a>
                </div>
                <div class="col">
                    <a href="mailto:${dish.mail}?subject=Consulta sobre ${dish.name}&body=Buen día, me gustaría pedir el plato ${dish.name}."> <button class="w-100">Pedir por Mail</button></a>
                </div>
            </c:if>
            <c:if test="${not empty errorMessage}">
                <h2>${errorMessage}</h2>
                <c:url var="goBack" value="/showDish"/>
                <a href="${goBack}">
                    <button>Volver al inicio</button>
                </a>
            </c:if>
        </div>
    </div>
</body>
</html>

<script>
    document.getElementById('compartirBtn').addEventListener('click', function() {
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
        alert('La URL se ha copiado al portapapeles.');
    });

    document.getElementById('pedirBtn').addEventListener('click', function() {
        // Número de teléfono de contacto de dish
        var phoneNumber = "${dish.phone}";

        // Nombre del plato
        var dishName = "${dish.name}";

        // Mensaje predeterminado con el nombre del plato
        var message = "Buen día, me gustaría pedir el plato '" + dishName + "'";

        // URL de WhatsApp con el número de teléfono y el mensaje
        var whatsappUrl = "https://wa.me/" + phoneNumber + "?text=" + encodeURIComponent(message);

        // Abrir la ventana de chat de WhatsApp en una nueva pestaña
        window.open(whatsappUrl, '_blank');

        // Prevenir el comportamiento predeterminado del enlace
        return false;
    });
</script>
