<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

<head>
    <link href="/css/createDish.css" rel="stylesheet"/>
    <link href="/css/style.css" rel="stylesheet"/>
    <title>LunchBox</title>
</head>
<body>
<!-- TODO: poner tildes sin que se rompa -->

    <div class="container-createDish">
        <h2>Crear plato</h2>
        <c:url value="/dishcreated" var="dish"/>
        <form action="${dish}" method="post">
            <label for="nombre_plato">Nombre del Plato:</label>
            <input type="text" id="nombre_plato" name="nombre_plato" required>

            <label for="mail">Mail:</label>
            <input type="text" id="mail" name="mail" required>

            <label for="phone">Telefono:</label>
            <input type="text" id="phone" name="phone" required>

            <label for="categoria">Categoria:</label>
            <input type="text" id="categoria" name="categoria" required>

            <label for="descripcion">Descripcion:</label>
            <textarea id="descripcion" name="descripcion" required></textarea>

            <label for="stock">Stock:</label>
            <input type="number" id="stock" name="stock" min="0" required>

            <label for="estado">Estado:</label>
            <select id="estado" name="estado">
                <option value="true">Disponible</option>
                <option value="false">No disponible</option>
            </select>

            <label for="precio">Precio:</label>
            <input type="number" id="precio" name="precio" step="0.01" min="0.01" required>

            <label for="paso">Paso:</label>
            <select id="paso" name="paso">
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



