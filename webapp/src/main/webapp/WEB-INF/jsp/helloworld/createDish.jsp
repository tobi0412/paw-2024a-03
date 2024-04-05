<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

<head>
    <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
    <link href="${cssCreateDishUrl}" rel="stylesheet"/>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>

    <title>LunchBox</title>
</head>
<c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
<body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">
<!-- TODO: poner tildes sin que se rompa -->

    <div class="container-createDish">
        <h2>Crear plato</h2>
        <c:url value="/createDish" var="dish"/>
        <form action="${dish}" method="post">
            <label for="name">Nombre del Plato:</label>
            <input type="text" id="name" name="name" required>

            <label for="mail">Mail:</label>
            <input type="text" id="mail" name="mail" required>

            <label for="phone">Telefono:</label>
            <input type="text" id="phone" name="phone" required>

            <label for="category">Categoria:</label>
            <input type="text" id="category" name="category" required>

            <label for="description">Descripcion:</label>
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
                <option value="entrada">Entrada</option>
                <option value="principal">Plato Principal</option>
                <option value="postre">Postre</option>
            </select>

            <label for="barrio">Barrio:</label>
            <select id="barrio" name="barrio">
                <option value="1">Barrio 1</option>
                <option value="2">Barrio 2</option>
            </select>

            <label for="foto">Foto:</label>
            <input type="file" id="foto" name="foto" accept=".jpg">

            <br/>
            <!-- TODO: hacerlo mejor (sacar el center) -->
            <center>
                <input type="submit" class="button" value="Enviar">
            </center>
        </form>
    </div>

</body>
</html>



