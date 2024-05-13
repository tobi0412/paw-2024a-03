<div class="col-md-6 mx-auto" style="margin-top:20px">
    <c:if test="${sales.size() == 0}">
        <div class="text-center">
            <h2><spring:message code="chef.myPending.noPending"/></h2>
        </div>
    </c:if>
</div>
<div class="container-fluid">
    <div class="row">
        <div class="col-md-12">
            <div class="grid-container">
                <c:forEach var="sale" items="${sales}" varStatus="loop">
                    <c:url var="goToSelectedOrder" value="/order/saleDetail/${sale.idOrder}" />
                    <div class="product" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                        <div class="d-flex w-100 justify-content-between">
                            <h5 class="mb-1">${sale.client.name}</h5>
                            <small>${sale.date}</small>
                        </div>
                        <h6>Platos pedidos: </h6>
                        <c:forEach var="subItem" items="${sale.details}">
                            <p> <b>${subItem.quantity}</b> ${subItem.dishName}</p>
                        </c:forEach>
                        <div class="row">
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/3" var="reg"/>
                                <form:form action="${reg}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value=<spring:message code="chef.myPending.acceptOrder"/>>
                                </form:form>
                            </div>
                            <div class="col-md-6 col-sm-12">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/2" var="reg"/>
                                <form:form action="${reg}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="button2" style="width:80%; margin-top:10px;" value=<spring:message code="chef.myPending.declineOrder"/>>
                                </form:form>
                            </div>
                        </div>
                    </div>
                </c:forEach>

            </div>
        </div>
    </div>
</div>
