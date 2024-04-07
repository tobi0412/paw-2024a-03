<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>



<html>
<head>
    <c:url var="cssDishUrl" value="/css/showDish.css" />
    <link href="${cssDishUrl}" rel="stylesheet"/>
    <title>LB - <c:out value="${dish.name}"/></title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
</head>

<body>
    <div class="product_card">
        <div class="row">
            <!--TODO: traer img de la BD-->
            <c:url var="landingImg" value="/media/landingPhoto.png" />
            <img src="${landingImg}" alt="Imagen de la landing page">

            <h3> <c:out value="${dish.name}"/></h3>
            <p>Descripción: <c:out value="${dish.description}"/> </p>
            <p>Precio: $<c:out value="${dish.price}"/></p>
            <p>Mail de contacto: <c:out value="${dish.mail}"/></p>
            <p>Teléfono de contacto: <c:out value="${dish.phone}"/></p>
        </div>
        <div class="row">
            <div class="col">
                <c:url var="goBack" value="/showDish"/>
                <a href="${goBack}">
                    <button>Volver</button>
                </a>
            </div>
            <div class="col">
                <button id="compartirBtn">Compartir</button>
            </div>
            <div class="col">
                <a id="pedirBtn" href="#">Pedir por Whatsapp</a>
            </div>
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
