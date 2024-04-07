<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>
    <head>
        <c:url var="cssDishUrl" value="/css/showDish.css" />
        <link href="${cssDishUrl}" rel="stylesheet"/>
        <title>LunchBox</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    </head>
    <body>
        <div class="container">
            <div class="row">
                <div class="col-2">
                    <form method="get">
                        <div class="row">
                            <label>Filtrar por Barrio:</label>
                        </div>
                        <div class="row">
                            <c:forEach var="neighborhood" items="${neighborhoods}">
                                <input type="checkbox" name="neighborhood" value="${neighborhood.id}" id="${neighborhood.id}">${neighborhood.name}<br>
                            </c:forEach>

                        </div>
                        <div class="row">
                            <label>Filtrar por Categoría:</label>
                        </div>
                        <div class="row">
                            <c:forEach var="category" items="${categories}">
                                <input type="radio" name ="category" value="${category.id}" id="${category.id}">${category.name}<br>
                            </c:forEach>
                        </div>
                        <div class="row">
                            <button class="apply-button">Aplicar Filtros</button>
                        </div>
                    </form>
                </div>


                <!-- Grilla de productos -->
                <div class="col-10">
                    <div class="grid-container" >

                        <c:forEach var="dish" items="${dishes}">
                            <div class="product">
                                <!--TODO: traer img de la BD-->
                                <c:url var="landingImg" value="/media/landingPhoto.png" />
                                <img src="${landingImg}" alt="Imagen de la landing page">

                                <h3>${dish.name}</h3>
                                <p>${dish.description}</p>
                                <p>Precio: $${dish.price}</p>
                                <button onclick="modal.showModal()">Ver Más</button>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>



            <dialog id="modal" class="modal-dialog">
                <div class="product_card">
                    <div class="row">
                        <!--TODO: traer img de la BD-->
                        <c:url var="landingImg" value="/media/landingPhoto.png" />
                        <img src="${landingImg}" alt="Imagen de la landing page">

                        <h3>${dish.name}</h3>
                        <p>Descripción: ${dish.description}</p>
                        <p>Precio: $${dish.price}</p>
                    </div>
                    <div class="row">
                        <div class="col">
                            <form method="dialog">
                                <button onclick="modal.close()">Cerrar</button>
                            </form>
                        </div>
                        <div class="col">
                            <button>Compartir</button>
                        </div>
                        <div class="col">
                            <button>Pedir</button>
                        </div>
                    </div>
                </div>
            </dialog>



        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.2/dist/umd/popper.min.js" integrity="sha384-IQsoLXl5PILFhosVNubq5LC7Qb9DXgDA9i+tQ8Zj3iwWAwPtgFTxbJ8NT4GN1R8p" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.min.js" integrity="sha384-cVKIPhGWiC2Al4u+LWgxfKTRIcfu0JTxR+EQDz/bgldoEyl4H0zUF0QKbrJ0EcQF" crossorigin="anonymous"></script>
    </body>

</html>
