<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

    <head>
        <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
        <link href="${cssCreateDishUrl}" rel="stylesheet"/>
        <c:url var="cssUrl" value="/css/style.css" />
        <link href="${cssUrl}" rel="stylesheet"/>

        <title>LunchBox</title>

        <script type="text/javascript">
            function validarFormulario() {
                // Obtiene los valores de los campos
                var nombre = document.getElementById("name").value;
                var email = document.getElementById("mail").value;

                // Validación del campo nombre
                if (nombre.trim() === "") {
                    alert("Por favor, ingresa tu nombre.");
                    return false;
                }

                // Validación del campo email
                if (email.trim() === "") {
                    alert("Por favor, ingresa tu correo electrónico.");
                    return false;
                } else if (!validarEmail(email)) {
                    alert("Por favor, ingresa un correo electrónico válido.");
                    return false;
                }

                // Si pasa todas las validaciones, retorna true
                return true;
            }

            // Función para validar el formato del correo electrónico
            function validarEmail(email) {
                var re = /\S+@\S+\.\S+/;
                return re.test(email);
            }
        </script>
    </head>
    <c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
    <body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">
    <!-- TODO: poner tildes sin que se rompa -->

        <div class="container-createDish">
            <h2>Crear plato</h2>
            <c:url value="/createDish" var="dish"/>
            <form action="${dish}" method="post" enctype="multipart/form-data">
                <label for="name">Nombre del Plato:</label>
                <input type="text" id="name" name="name" required>

                <label for="mail">Mail:</label>
                <input type="text" id="mail" name="mail" required>

                <label for="phone">Teléfono:</label>
                <input type="text" id="phone" name="phone" required>


                <label for="category">Categoría:</label>
                <select id="category" name="category">
                    <c:forEach var="category" items="${categories}">
                        <option value="${category.id}">${category.name}</option>
                    </c:forEach>
                </select>

                <label for="description">Descripción:</label>
                <textarea id="description" name="description" required></textarea>

                <label for="stock">Stock:</label>
                <input type="number" id="stock" name="stock" min="0" required>

                <label for="status">Estado:</label>
                <select id="status" name="status">
                    <option value="true">Disponible</option>
                    <option value="false">No disponible</option>
                </select>

                <label for="price">Precio:</label>
                <input type="number" id="price" name="price" step="0.01" min="0.01" required>

                <label for="step">Paso:</label>
                <select id="step" name="step">
                    <option value="1">Entrada</option>
                    <option value="2">Plato Principal</option>
                    <option value="3">Postre</option>
                </select>

                <label for="neighborhood">Barrio:</label>
                <select id="neighborhood" name="neighborhood">
                    <c:forEach var="neighborhood" items="${neighborhoods}">
                        <option value="${neighborhood.id}">${neighborhood.name}</option>
                    </c:forEach>
                </select>

                <label for="image">Foto:</label>
                <input type="file" id="image" name="image" accept=".jpg">

                <br/>
                <!-- TODO: hacerlo mejor (sacar el center) -->
                <center>
                    <input type="submit" class="button" value="Enviar">
                </center>
            </form>
        </div>
    </body>
</html>



