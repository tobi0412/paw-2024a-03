<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

<head>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
<div class="container">
    <h1 class="title"> <b>LunchBox</b></h1>
    <h3 class="subtitle">¡Gracias por compartir tu contenido en LunchBox! Nos emociona verte en nuestra plataforma. Si alguien muestra interés en tu plato, se contactara contigo. ¡Gracias por ser parte de nuestra comunidad!</h3>
    <c:url var="backToHome" value="/" />
    <a href="${backToHome}">
        <button class="button">Volver a la home</button>
    </a>

</div>
</body>
</html>



</body>
</html>
