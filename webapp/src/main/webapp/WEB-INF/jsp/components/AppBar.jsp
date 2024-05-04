<nav class="navbar navbar-expand-lg" style="background-color: #ff0101">
    <div class="container-fluid">
        <c:url var="goHome" value="/landing" />
        <a class="navbar-brand" href="${goHome}" style="color:white">LunchBox</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarSupportedContent">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <c:if test="${currentUser.is_chef == true}">
                    <li class="nav-item">
                        <c:url var="createDish" value="/dish/createDish" />
                        <a class="nav-link active" aria-current="page" href="${createDish}" style="color:white">Crear Plato</a>
                    </li>
                </c:if>
                <c:if test="${currentUser.is_chef == false}">
                    <li class="nav-item">
                        <c:url var="registerChef" value="/profile/registerChef" />
                        <a class="nav-link active" aria-current="page" href="${registerChef}" style="color:white">Quiero Cocinar</a>
                    </li>
                </c:if>
                <c:if test="${currentUser == null}">
                    <c:url var="login" value="/login" />
                    <li><a class="dropdown-item" href="${login}" style="color:white; margin-right: 15px;">Iniciar Sesion</a></li>
                    <c:url var="register" value="/register" />
                    <li><a class="dropdown-item" href="${register}" style="color:white">Registrarse</a></li>
                </c:if>
                <c:if test="${currentUser != null}">
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false" style="color:white">
                            Cuenta
                        </a>
                        <ul class="dropdown-menu">
                            <c:url var="myProfile" value="/profile/myProfile" />
                            <li><a class="dropdown-item" href="${myProfile}">Mi perfil</a></li>
                            <c:if test="${currentUser.is_chef == true}">
                                <c:url var="myDishes" value="/chef/myDishes" />
                                <li><a class="dropdown-item" href="${myDishes}">Mis platos</a></li>
                                <c:url var="mySales" value="/chef/mySales" />
                                <li><a class="dropdown-item" href="${mySales}">Mis ventas</a></li>
                                <c:url var="mySales" value="/chef/myPending" />
                                <li><a class="dropdown-item" href="${mySales}">Pendientes a confirmacion</a></li>
                                <c:url var="myPaid" value="/chef/myPaidOrders" />
                                <li><a class="dropdown-item" href="${myPaid}">Pedidos pagos</a></li>
                                <c:url var="finished" value="/chef/myFinishedOrders" />
                                <li><a class="dropdown-item" href="${finished}">Pedidos finalizados</a></li>
                            </c:if>
                            <c:url var="myOrders" value="/profile/myOrders" />
                            <li><a class="dropdown-item" href="${myOrders}">Mis pedidos</a></li>
                            <c:if test="${currentUser != null}">
                                <c:url var="logout" value="/logout" />
                                <li><hr class="dropdown-divider"></li>
                                <li><a class="dropdown-item" href="${logout}">Cerrar sesion</a></li>
                            </c:if>
                        </ul>
                    </li>
                </c:if>
            </ul>

        </div>
    </div>
</nav>