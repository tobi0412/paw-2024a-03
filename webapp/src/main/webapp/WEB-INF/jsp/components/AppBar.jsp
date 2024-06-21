<nav class="navbar navbar-expand-lg" style="background-color: #ff0101">
    <div class="container-fluid">
        <c:url var="goHome" value="/" />
        <a class="navbar-brand" href="${goHome}" style="color:white;font-family:'Bitter', Georgia, Times, 'Times New Roman', serif;"><strong>LUNCHBOX</strong></a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="d-flex flex-row-reverse">
            <div class="collapse navbar-collapse" id="navbarSupportedContent" >
                <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                    <c:if test="${currentUser != null}">
                        <c:if test="${currentUser.isChef == true}">
                            <li class="nav-item">
                                <c:url var="createDish" value="/dish/createDish" />
                                <a class="nav-link active" aria-current="page" href="${createDish}" style="color:white"><spring:message code="components.AppBar.createDish"/></a>
                            </li>
                        </c:if>
                        <c:if test="${currentUser.isChef == false}">
                            <li class="nav-item">
                                <c:url var="registerChef" value="/profile/registerChef" />
                                <a class="nav-link active" aria-current="page" href="${registerChef}" style="color:white"><spring:message code="components.AppBar.iWantToCook"/></a>
                            </li>
                        </c:if>
                    </c:if>
                    <c:if test="${currentUser == null}">
                        <c:url var="login" value="/login" />
                        <li><a class="dropdown-item" href="${login}" style="color:white; margin-right: 15px;"><spring:message code="components.AppBar.login"/></a></li>
                        <c:url var="register" value="/register" />
                        <li><a class="dropdown-item" href="${register}" style="color:white"><spring:message code="components.AppBar.signUp"/></a></li>
                    </c:if>
                    <c:if test="${currentUser != null}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false" style="color:white">
                                    <c:out value="${currentUser.name}"/>
                            </a>
                            <ul class="dropdown-menu">
                                <c:url var="myProfile" value="/profile/myProfile" />
                                <li><a class="dropdown-item" href="${myProfile}"><spring:message code="components.AppBar.myProfile"/></a></li>
                                <c:if test="${currentUser.isChef == true}">
                                    <c:url var="myDishes" value="/chef/myDishes" />
                                    <li><a class="dropdown-item" href="${myDishes}"><spring:message code="components.AppBar.myDishes"/></a></li>
                                    <c:url var="mySales" value="/chef/mySales" />
                                    <li><a class="dropdown-item" href="${mySales}"><spring:message code="components.AppBar.mySales"/></a></li>
                                </c:if>
                                <c:url var="myOrders" value="/profile/myOrders/1" />
                                <li><a class="dropdown-item" href="${myOrders}"><spring:message code="components.AppBar.myOrders"/></a></li>
                                <c:if test="${currentUser != null}">
                                    <c:url var="logout" value="/logout" />
                                    <li><hr class="dropdown-divider"></li>
                                    <li><a class="dropdown-item" href="${logout}"><spring:message code="components.AppBar.logout"/></a></li>
                                </c:if>
                            </ul>
                        </li>
                    </c:if>
                </ul>

            </div>
        </div>
    </div>
</nav>