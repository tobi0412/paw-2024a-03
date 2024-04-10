<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

    <head>
        <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
        <link href="${cssCreateDishUrl}" rel="stylesheet"/>
        <c:url var="cssUrl" value="/css/style.css" />
        <link href="${cssUrl}" rel="stylesheet"/>

        <title>LunchBox</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">


        <script type="text/javascript">
            function validarFormulario() {
                return validarMail() && validarDNI() && validarImagen() && validarNombre() && validarTelefono() && validarDescripcion() && validarStock() && validarPrecio();
            }

            function validarDNI(){
                var dni = document.getElementById("dni").value;

                // Validación del campo email
                if (dni.trim() === "") {
                    alert("Por favor, ingresa tu DNI.");
                    return false;
                } else if (!validarNumeroEnteroMayorACero(dni) || dni.length < 7) {
                    alert("Por favor, ingresa un DNI valido");
                    return false;
                }

                return true;
            }

            function validarImagen() {
                var fileInput = document.getElementById('image');
                var filePath = fileInput.value;
                var extension = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();

                if (extension == "jpg") {
                    return true;
                } else {
                    alert("Por favor, carga una imagen con extensión .jpg");
                    return false;
                }
            }

            function validarMail(){
                var email = document.getElementById("mail").value;

                // Validación del campo email
                if (email.trim() === "") {
                    alert("Por favor, ingresa tu correo electrónico.");
                    return false;
                } else if (!validarFormatoEmail(email)) {
                    alert("Por favor, ingresa un correo electrónico válido.");
                    return false;
                }

                return true;
            }

            function validarNombre(){
                var name = document.getElementById("name").value;

                if (name.trim() === "") {
                    alert("Por favor, ingresa tu nombre.");
                    return false;
                } else if (name.length >255 ) {
                    alert("El nombre debe tener menos de 255 caracteres.");
                    return false;
                }

                return true;
            }

            function validarTelefono(){
                var phone = document.getElementById("phone").value;

                if (phone.trim() === "") {
                    alert("Por favor, ingresa tu telefono.");
                    return false;
                } else if (phone.length >16 ) {
                    alert("El telefono debe tener menos de 16 caracteres.");
                    return false;
                } else if(!validarFormatoTelefono(phone)){
                    alert("Por favor, ingresa un numero de telefono valido");
                    return false;
                }

                return true;
            }

            function validarDescripcion(){
                var desc = document.getElementById("description").value;

                if (desc.trim() === "") {
                    alert("Por favor, ingresa una descripcion.");
                    return false;
                }
                return true;
            }

            function validarStock(){
                var stock = document.getElementById("stock").value;

                if (stock.trim() === "") {
                    alert("Por favor, ingresa el stock.");
                    return false;
                } if(!validarNumeroEnteroMayorACero(stock)){
                    alert("El stock debe ser un numero entero mayor a 0");
                    return false;
                }

                return true;
            }

            function validarPrecio(){
                var price = document.getElementById("price").value;

                if (price.trim() === "") {
                    alert("Por favor, ingresa el precio.");
                    return false;
                } if(!validarNumeroRealMayorACero(price)){
                    alert("El precio debe ser mayor a 0");
                    return false;
                }

                return true;
            }

            function validarNumeroEnteroMayorACero(numero) {
                // Expresión regular para verificar que el número consista solo en dígitos
                var re = /^\d+$/;
                // Verificar si el número coincide con la expresión regular y si es mayor que cero
                return re.test(numero) && parseInt(numero) > 0;
            }

            function validarNumeroRealMayorACero(numero) {
                // Expresión regular para verificar que el número consista solo en dígitos y un punto decimal opcional
                var re = /^\d+(\.\d+)?$/;
                // Verificar si el número coincide con la expresión regular y si es mayor que cero
                return re.test(numero) && parseFloat(numero) > 0;
            }

            function validarFormatoEmail(email) {
                var re = /\S+@\S+\.\S+/;
                return re.test(email);
            }

            function validarFormatoTelefono(telefono) {
                var re = /^\d{7,15}$/;
                return re.test(telefono);
            }

        </script>
    </head>
    <c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
    <body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">
    <!-- TODO: poner tildes sin que se rompa -->

        <div class="container-createDish">
            <h2>Crear plato</h2>
            <c:url value="/createDish" var="dish"/>
            <form action="${dish}" method="post" enctype="multipart/form-data" onsubmit="return validarFormulario()">
                <div class="row">
                    <div class="col">
                        <label for="name">Nombre del Plato:</label>
                        <input type="text" id="name" name="name" required>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="description">Descripción:</label>
                        <textarea id="description" name="description" required></textarea>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="dni" class="form-label">DNI</label>
                        <input type="number" class="form-control" id="dni" name="dni" required>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="mail">Mail:</label>
                        <input type="text" id="mail" name="mail" required>
                    </div>
                    <div class="col">
                        <label for="phone">Teléfono:</label>
                        <input type="text" id="phone" name="phone" required>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="category">Categoría:</label>
                        <select id="category" name="category">
                            <c:forEach var="category" items="${categories}">
                                <option value="${category.id}">${category.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col">
                        <label for="step">Paso:</label>
                        <select id="step" name="step">
                            <option value="1">Entrada</option>
                            <option value="2">Plato Principal</option>
                            <option value="3">Postre</option>
                        </select>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="stock">Stock:</label>
                        <input type="number" id="stock" name="stock" min="0" required>
                    </div>
                    <div class="col">
                        <label for="status">Estado:</label>
                        <select id="status" name="status">
                            <option value="true">Disponible</option>
                            <option value="false">No disponible</option>
                        </select>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="price">Precio:</label>
                        <input type="number" id="price" name="price" step="0.01" min="0.01" required>
                    </div>
                    <div class="col">
                        <label for="neighborhood">Barrio:</label>
                        <select id="neighborhood" name="neighborhood">
                            <c:forEach var="neighborhood" items="${neighborhoods}">
                                <option value="${neighborhood.id}">${neighborhood.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="row">
                    <label for="image">Foto:</label>
                    <input type="file" id="image" name="image" accept=".jpg" class="img_btn" style="margin-bottom: 40px">
                </div>
                <div class="row">
                    <div class="position-relative">
                        <div class="position-absolute top-50 start-50 translate-middle">
                            <input type="submit" class="button" value="Enviar">
                        </div>
                    </div>
                </div>
            </form>
        </div>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.9.2/dist/umd/popper.min.js" integrity="sha384-IQsoLXl5PILFhosVNubq5LC7Qb9DXgDA9i+tQ8Zj3iwWAwPtgFTxbJ8NT4GN1R8p" crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.min.js" integrity="sha384-cVKIPhGWiC2Al4u+LWgxfKTRIcfu0JTxR+EQDz/bgldoEyl4H0zUF0QKbrJ0EcQF" crossorigin="anonymous"></script>

    </body>
</html>



