<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>


<html>
    <head>
        <c:url var="cssDishUrl" value="/css/showDish.css" />
        <link href="${cssDishUrl}" rel="stylesheet"/>
        <title>LunchBox - <c:out value="${dish.name}"/></title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">

        <%@ include file="../components/favicon.jsp" %>
        <script type="text/javascript">
            function validarFormulario() {
                return validarMail() && validarTelefono() && validarDNI();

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

            function validarNumeroEnteroMayorACero(numero) {
                // Expresión regular para verificar que el número consista solo en dígitos
                var re = /^\d+$/;
                // Verificar si el número coincide con la expresión regular y si es mayor que cero
                return re.test(numero) && parseInt(numero) > 0;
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

    <body>
    <%@ include file="../components/AppBar.jsp" %>
        <div class="container product-card">
            <div class="row">
                <c:if test="${empty errorMessage}">
                    <div class="col-md-6">
                        <c:url value="/getImage/${dish.fk_image}" var="imageUrl" />
                        <div style="max-width: 100%; height: 320px; overflow: hidden;">
                            <img src="${imageUrl}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">
                        </div>

                    </div>
                    <div class="col-md-6">
                        <h3 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><c:out value="${dish.name}"/></h3>
                        <h4 style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;">$<c:out value="${dish.price}"/></h4>
                        <p style="max-width: 100%; overflow: hidden; white-space: nowrap; text-overflow: ellipsis;"><c:out value="${dish.description}"/></p>
                    </div>


                </div>
                <div class="row mt-4">
                    <div class="col">
                        <c:url var="goBack" value="/showDish"/>
                        <a href="${goBack}">
                            <button class="w-100 button">Volver</button>
                        </a>
                    </div>
                    <div class="col">
                        <button id="compartirBtn" class="w-100 button">Compartir</button>
                    </div>
                    <div class="col">
                        <c:url var="goToChef" value="/chefMenu/${chef.id}"/>
                        <a href="${goToChef}">
                            <button type="button" class="w-100 button">
                                Hacer pedido
                            </button>
                        </a>
                    </div>

                </c:if>
                <c:if test="${not empty errorMessage}">
                    <h2>${errorMessage}</h2>
                    <c:url var="goBack" value="/showDish"/>
                    <a href="${goBack}">
                        <button>Volver al inicio</button>
                    </a>
                </c:if>
            </div>
        </div>



<%--        <div class="modal" id="myModal">--%>
<%--            <div class="modal-dialog">--%>
<%--                <div class="modal-content">--%>

<%--                    <div class="modal-header">--%>
<%--                        <h4 class="modal-title">Hacer pedido</h4>--%>
<%--                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>--%>
<%--                    </div>--%>

<%--                    <div class="modal-body">--%>
<%--                        <c:url value="/uploadUser/${dish.id}" var="p"/>--%>
<%--                        <form action="${p}" method="post" enctype="multipart/form-data" onsubmit="return validarFormulario()">--%>
<%--                            <div class="row">--%>
<%--                                <label for="dni" class="form-label">DNI</label>--%>
<%--                                <input type="number" class="form-control" id="dni" name="dni" required>--%>
<%--                            </div>--%>


<%--                            <div class="row">--%>
<%--                                    <label for="mail" class="form-label">Email:</label>--%>
<%--                                    <input type="email" class="form-control" id="mail" name="mail" required>--%>

<%--                            </div>--%>
<%--                            <div class="row">--%>
<%--                                    <label for="phone" class="form-label">Teléfono:</label>--%>
<%--                                    <input type="text" class="form-control" id="phone" name="phone" required>--%>
<%--                            </div>--%>

<%--                            <div class="row">--%>
<%--                                    <label for="neighborhood" class="form-label">Barrio:</label>--%>
<%--                                    <select id="neighborhood" class="form-select" name="neighborhood">--%>
<%--                                        <c:forEach var="neighborhood" items="${neighborhoods}">--%>
<%--                                            <option value="${neighborhood.id}">${neighborhood.name}</option>--%>
<%--                                        </c:forEach>--%>
<%--                                    </select>--%>
<%--                            </div>--%>

<%--                            <br/>--%>
<%--                                <div class="position-relative">--%>
<%--                                    <div class="position-absolute top-50 start-50 translate-middle">--%>
<%--                                        <input type="submit" class="button" value="Enviar" style="margin-top: 15px">--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                        </form>--%>
<%--                    </div>--%>
<%--                </div>--%>
<%--            </div>--%>
<%--        </div>--%>
    <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>
    </body>
</html>

<script>
    document.getElementById('compartirBtn').addEventListener('click', function() {
        // Obtener la URL actual del navegador
        var url = window.location.href;

        // Crear un elemento de entrada de texto temporal
        var input = document.createElement('input');
        input.setAttribute('value', url);
        document.body.appendChild(input);

        // Seleccionar y copiar el contenido del elemento de entrada de texto
        input.select();
        document.execCommand('copy');

        // Eliminar el elemento de entrada de texto temporal
        document.body.removeChild(input);

        // Mostrar un mensaje de éxito (opcional)
        alert('La URL se ha copiado al portapapeles.');
    });

    document.getElementById('pedirBtn').addEventListener('click', function() {
        // Número de teléfono de contacto de dish
        var phoneNumber = "${dish.phone}";

        // Nombre del plato
        var dishName = "${dish.name}";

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
