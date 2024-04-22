<nav class="navbar navbar-expand-lg" style="background-color: #ff0101">
    <div class="container-fluid">
        <c:url var="goHome" value="/" />
        <a class="navbar-brand" href="${goHome}" style="color:white">LunchBox</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarSupportedContent">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <c:url var="createDish" value="/createDish" />
                    <a class="nav-link active" aria-current="page" href="${createDish}" style="color:white">Crear Plato</a>
                </li>
                <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false" style="color:white">
                        Cuenta
                    </a>
                    <ul class="dropdown-menu">
                        <c:url var="myProfile" value="/myProfile/1" />
                        <li><a class="dropdown-item" href="${myProfile}">Mi perfil</a></li>
                        <c:url var="myDishes" value="/myDishes/1" />
                        <li><a class="dropdown-item" href="${myDishes}">Mis platos</a></li>
                        <c:url var="myOrders" value="/myOrders/1" />
                        <li><a class="dropdown-item" href="${myOrders}">Mis pedidos</a></li>
                    </ul>
                </li>
            </ul>

        </div>
    </div>
</nav>