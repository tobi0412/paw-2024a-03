<nav class="navbar navbar-light" style="background-color: #ff0101">
    <c:url var="goHome" value="/" />
    <a href="${goHome}" class="navbar-brand" style="color: #ffffff; padding-left: 10px;"><h4>LunchBox</h4></a>

    <c:url var="createDish" value="/createDish" />
    <a href="${createDish}" class="navbar-brand" style="color: #ffffff; border: 1px solid #ffffff; border-radius: 5px; padding: 5px 10px; margin-left: 10px; text-decoration: none; transition: background-color 0.3s, color 0.3s;">
        <span style="font-size: 16px;">Crear Plato</span>
    </a>

        <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="navbarDropdown" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                Mi Perfil
            </a>
            <div class="dropdown-menu" aria-labelledby="navbarDropdown">
                <c:url var="myProfile" value="/myProfile" />
                <a class="dropdown-item" href="${myProfile}">Mi perfil</a>
                <c:url var="myDishes" value="/myDishes/" />
                <a class="dropdown-item" href="${myDishes}">Mis platos</a>
                <c:url var="myOrders" value="/myOrders" />
                <a class="dropdown-item" href="${myOrders}">Mis pedidos</a>
            </div>
        </li>
    </a>
</nav>
