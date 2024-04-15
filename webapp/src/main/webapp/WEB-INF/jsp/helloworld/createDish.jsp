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
                const mail = validarMail();
                const dni = validarDNI();
                const nombre = validarNombre();
                const telefono = validarTelefono();
                const desc = validarDescripcion();
                const stock = validarStock();
                const precio = validarPrecio();
                const img = validarImagen();
                return mail && dni && nombre && telefono && desc && stock && precio && img;
            }

            function validarDNI(){
                var dni = document.getElementById("dni").value;
                var dniRequired = document.getElementById("dniRequired");
                var dniLength = document.getElementById("dniLength");

                // Validación del campo email
                if (dni.trim() === "") {
                    dniRequired.style.display = "block";
                    dniLength.style.display = "none";
                    return false;
                } else if (!validarNumeroEnteroMayorACero(dni) || dni < 1000000 || dni > 1000000000) {
                    dniRequired.style.display = "none";
                    dniLength.style.display = "block";
                    return false;
                }
                dniRequired.style.display = "none";
                dniLength.style.display = "none";
                return true;
            }

            function validarImagen() {
                var fileInput = document.getElementById('image');
                var filePath = fileInput.value;
                var extension = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
                var imgRequired = document.getElementById("imgRequired");

                if (extension == "jpg") {
                    imgRequired.style.display = "block";
                    return true;
                } else {
                    imgRequired.style.display = "none";
                    return false;
                }
            }

            function validarMail(){
                var email = document.getElementById("mail").value;
                var mailRequired = document.getElementById("mailRequired");
                var mailLength = document.getElementById("mailLength");

                // Validación del campo email
                if (email.trim() === "") {
                    mailRequired.style.display = "block";
                    mailLength.style.display = "none";
                    return false;
                } else if (!validarFormatoEmail(email)) {
                    mailRequired.style.display = "none";
                    mailLength.style.display = "block";
                    return false;
                }
                mailRequired.style.display = "none";
                mailLength.style.display = "none";
                return true;
            }

            function validarNombre() {
                var name = document.getElementById("name").value;
                var nameRequired = document.getElementById("nameRequired");
                var nameLength = document.getElementById("nameLength");

                if (name.trim() === "") {
                    nameRequired.style.display = "block";
                    nameLength.style.display = "none";
                    return false;
                } else if (name.length > 255) {
                    nameRequired.style.display = "none";
                    nameLength.style.display = "block";
                    return false;
                } else {
                    nameRequired.style.display = "none";
                    nameLength.style.display = "none";
                    return true;
                }
            }

            function validarTelefono(){
                var phone = document.getElementById("phone").value;
                var phoneRequired = document.getElementById("phoneRequired");
                var phoneLength = document.getElementById("phoneLength");
                if (phone.trim() === "") {
                    phoneRequired.style.display = "block";
                    phoneLength.style.display = "none";
                    return false;
                } else if(!validarFormatoTelefono(phone)){
                    phoneRequired.style.display = "none";
                    phoneLength.style.display = "block";
                    return false;
                }
                phoneRequired.style.display = "none";
                phoneLength.style.display = "none";
                return true;
            }

            function validarDescripcion(){
                var desc = document.getElementById("description").value;
                var descRequired = document.getElementById("descRequired");
                if (desc.trim() === "") {
                    descRequired.style.display = "block";
                    return false;
                }
                descRequired.style.display = "none";
                return true;
            }

            function validarStock(){
                var stock = document.getElementById("stock").value;
                var stockRequired = document.getElementById("stockRequired");
                var stockLength = document.getElementById("stockLength");

                if (stock.trim() === "") {
                    stockRequired.style.display = "block";
                    stockLength.style.display = "none";
                    return false;
                } if(!validarNumeroEnteroMayorACero(stock)){
                    stockRequired.style.display = "none";
                    stockLength.style.display = "block";
                    return false;
                }
                stockRequired.style.display = "none";
                stockLength.style.display = "none";
                return true;
            }

            function validarPrecio(){
                var price = document.getElementById("price").value;
                var priceRequired = document.getElementById("priceRequired");
                var priceLength = document.getElementById("priceLength");

                if (price.trim() === "") {
                    priceRequired.style.display = "block";
                    priceLength.style.display = "none";
                    return false;
                } if(!validarNumeroRealMayorACero(price)){
                    priceRequired.style.display = "none";
                    priceLength.style.display = "block";
                    return false;
                }
                priceRequired.style.display = "none";
                priceLength.style.display = "none";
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
                        <label for="name" class="form-label">Nombre del plato</label>
                        <input type="text" class="form-control" id="name" name="name">
                        <div id="nameRequired" class="invalid-feedback">
                            Por favor, ingresa tu nombre.
                        </div>
                        <div id="nameLength" class="invalid-feedback">
                            El nombre debe tener menos de 255 caracteres.
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="description">Descripción:</label>
                        <textarea id="description" name="description"></textarea>
                        <div id="descRequired" class="invalid-feedback">
                            Por favor, ingresa una descripcion.
                        </div>

                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="dni" class="form-label">DNI</label>
                        <input type="number" class="form-control" id="dni" name="dni" >
                        <div id="dniRequired" class="invalid-feedback">
                            Por favor, ingresa un DNI.
                        </div>
                        <div id="dniLength" class="invalid-feedback">
                            Por favor, ingrese un DNI valido (sin puntos en el medio).
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="mail">Mail:</label>
                        <input type="text" id="mail" name="mail">
                        <div id="mailRequired" class="invalid-feedback">
                            Por favor, ingresa un mail.
                        </div>
                        <div id="mailLength" class="invalid-feedback">
                            Por favor, ingrese un mail valido.
                        </div>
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
                        <input type="number" id="stock" name="stock" min="0">
                        <div id="stockRequired" class="invalid-feedback">
                            Por favor, ingresa un stock.
                        </div>
                        <div id="stockLength" class="invalid-feedback">
                            Por favor, ingrese un stock valido.
                        </div>
                    </div>

                    <div class="col">
                        <label for="phone">Teléfono:</label>
                        <input type="text" id="phone" name="phone">
                        <div id="phoneRequired" class="invalid-feedback">
                            Por favor, ingresa un telefono.
                        </div>
                        <div id="phoneLength" class="invalid-feedback">
                            Por favor, ingrese un telefono valido.
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col">
                        <label for="price">Precio:</label>
                        <input type="number" id="price" name="price" step="0.01" min="0.01">
                        <div id="priceRequired" class="invalid-feedback">
                            Por favor, ingresa un precio.
                        </div>
                        <div id="priceLength" class="invalid-feedback">
                            Por favor, ingrese un precio valido.
                        </div>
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
                    <div id="imgRequired" class="invalid-feedback">
                        Por favor, carga una imagen con extensión .jpg
                    </div>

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



