<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<html>
<head>
    <title>Finalizar pedido</title>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
    <%@ include file="../components/favicon.jsp" %>
</head>
<body>
<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
    <div class="container">
        <h3 class="subtitle">¡Estás más cerca de recibir tu LunchBox! Podes contactarte con el cocinero mediante mail o teléfono.</h3>
        <h3 class="subtitle">Teléfono: <c:out value="${dish.phone}"/></h3>
        <h3 class="subtitle">Mail: <c:out value="${dish.mail}"/></h3>
        <div class="row">
            <div class="col"></div>
<%--            <div class="col">--%>
<%--                <a id="pedirBtn"  href="#"><button class="button">Pedir por Whatsapp</button></a>--%>
<%--            </div>--%>

<%--            <div class="col">--%>
<%--                <a  href="mailto:${dish.mail}?subject=Consulta sobre ${dish.name}&body=Buen día, me gustaría pedir el plato ${dish.name}."> <button class="button">Pedir por Mail</button></a>--%>
<%--            </div>--%>

<%--            <div class="col">--%>
<%--                <c:url var="goBack" value="/"/>--%>
<%--                <a href="${goBack}">--%>
<%--                    <button class=" button w-100">Volver al inicio</button>--%>
<%--                </a>--%>
<%--            </div>--%>
            <div class="col"></div>
        </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
</body>
</html>

<script>

    document.getElementById('pedirBtn').addEventListener('click', function() {
        // Número de teléfono de contacto de dish
        var phoneNumber = "<c:out value="${dish.phone}"/>";

        // Nombre del plato
        var dishName = "<c:out value="${dish.name}"/>";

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