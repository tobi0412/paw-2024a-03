<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<html>
<head>
    <title>Gracias por comprar con LunchBox</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</head>
<c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
<body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">
    <div class="container">
        <h2>Muchas gracias por comprar con LunchBox! Contactate con tu cocinero</h2>
        <div class="row">
            <div class="col"></div>
            <div class="col">
                <a id="pedirBtn"  href="#"><button class="btn btn-danger w-100">Pedir por Whatsapp</button></a>
            </div>
            <div class="col">
                <a  href="mailto:${mail}?subject=Consulta sobre ${name}&body=Buen día, me gustaría pedir el plato ${name}."> <button class="btn btn-danger w-100">Pedir por Mail</button></a>
            </div>
            <div class="col"></div>
        </div>
    </div>
</body>
</html>

<script>

    document.getElementById('pedirBtn').addEventListener('click', function() {
        // Número de teléfono de contacto de dish
        var phoneNumber = "${phone}";

        // Nombre del plato
        var dishName = "${name}";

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