<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>
    <head>
        <c:url var="cssDishUrl" value="/css/showDish.css" />
        <link href="${cssDishUrl}" rel="stylesheet"/>
        <title>LunchBox</title>
    </head>
    <body>
        <div class="container">
            <!-- Contenedor para los filtros -->
            <div class="filters">
                <!-- Dropdown para filtrar por barrio -->
                <label for="filtroBarrio">Filtrar por Barrio:</label>
                <select class="filter-select" id="filtroBarrio">
                    <!-- todo traer dinamicamente los barrios-->
                    <option value="barrio1">Barrio 1</option>
                    <option value="barrio2">Barrio 2</option>
                    <!-- Agrega más opciones de barrio según necesites -->
                </select>

                <!-- Dropdown para filtrar por categoría -->
                <label for="filtroCategoria">Filtrar por Categoria:</label>
                <select class="filter-select" id="filtroCategoria">
                    <!-- todo traer dinamicamente las categorias-->
                    <option value="categoria1">Categoria 1</option>
                    <option value="categoria2">Categoria 2</option>
                    <!-- Agrega más opciones de categoría según necesites -->
                </select>

                <button class="apply-button">Aplicar Filtros</button>
            </div>

            <!-- Grilla de productos -->
            <div class="grid-container" >
                <c:forEach var="dish" items="${dishes}">
                    <div class="product">
                        <!--TODO: traer img de la BD-->
                        <c:url var="landingImg" value="/media/landingPhoto.png" />
                        <img src="${landingImg}" alt="Imagen de la landing page">

                        <h3>${dish.name}</h3>
                        <p>${dish.description}</p>
                        <p>Precio: $${dish.price}</p>
                        <button onclick="modal.show()">Ver Mas</button>
                    </div>
                </c:forEach>
            </div>

            <dialog id="modal" class="modal-dialog">
                <div class="product_card">
                    <!--TODO: traer img de la BD-->
                    <c:url var="landingImg" value="/media/landingPhoto.png" />
                    <img src="${landingImg}" alt="Imagen de la landing page">

                    <h3>${dish.name}</h3>
                    <p>Descripcion: ${dish.description}</p>
                    <p>Precio: $${dish.price}</p>
                    <button>Pedir</button>
                </div>
                <form method="dialog">
                    <button>Cerrar</button>
                </form>
            </dialog>

        </div>
    </body>
</html>
