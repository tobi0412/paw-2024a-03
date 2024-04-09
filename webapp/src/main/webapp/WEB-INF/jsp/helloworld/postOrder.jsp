<html>
<head>
    <title>Title</title>
</head>
<body>
    <h2>MUCHAS GRACIAS POR PEDIR CON LUNCHBOX, CONTACTATE CON TU COCINERO</h2>
    <div class="col">
        <a id="pedirBtn" href="#"><button>Pedir por Whatsapp</button></a>
    </div>
    <div class="col">
        <a href="mailto:${mail}?subject=Consulta sobre ${name}&body=Buen día, me gustaría pedir el plato ${name}."> <button>Pedir por Mail</button></a>
    </div>
</body>
</html>

<script>

    document.getElementById('pedirBtn').addEventListener('click', function() {
        // Número de teléfono de contacto de dish
        var phoneNumber = "${phone}";

        // Nombre del plato
        var dishName = "${name}";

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