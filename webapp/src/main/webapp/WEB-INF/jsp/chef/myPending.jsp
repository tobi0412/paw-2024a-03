<h4 style="text-align: center;">Pedidos recibidos</h4>
<div class="col-md-6 mx-auto" style="margin-top:20px">
    <c:if test="${sales.size() == 0}">
        <div class="text-center">
            <h2>No tienes pedidos pendientes de confirmacion</h2>
            <c:url var="goHome" value="/landing" />
            <a href="${goHome}">
                <div class="col">
                    <button class="button2" style="width:80%; margin-top:10px;">Volver al inicio</button>
                </div>
            </a>
        </div>
    </c:if>
</div>
<div class="row">
        <div class="col-md-8">
            <div class="grid-container">
                <h4>Pedidos pendientes a confirmacion</h4>
                <c:forEach var="sale" items="${sales}" varStatus="loop">
                    <c:url var="goToSelectedOrder" value="/order/saleDetail/${sale.id_order}" />
                    <div class="product" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <h5 class="mb-1">${sale.client.name}</h5>
                            <small>${sale.date}</small>
                        </div>
                        <h6>Platos pedidos: </h6>
                        <c:forEach var="subItem" items="${sale.details}">
                            <p> <b>${subItem.quantity}</b> ${subItem.dish_name}</p>
                        </c:forEach>
                        <div class="row">
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment" var="reg"/>
                                <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                                    <input type="hidden" name="idDish" value="${sale.id_order}">
                                    <input type="hidden" name="newStatus" value="3">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Aceptar pedido">
                                </form:form>
                            </div>
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment" var="reg"/>
                                <form:form action="${reg}" method="post" modelAttribute="updateStatusPayment" enctype="multipart/form-data">
                                    <input type="hidden" name="idDish" value="${sale.id_order}">
                                    <input type="hidden" name="newStatus" value="2">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value="Rechazar pedido">
                                </form:form>
                            </div>
                        </div>
                    </div>
                </c:forEach>

            </div>
        </div>
</div>
