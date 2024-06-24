<div style="margin-top:20px">
    <c:if test="${empty sales}">
        <div class="text-center">
            <h4><spring:message code="chef.myPending.noPending"/></h4>
        </div>
    </c:if>
</div>

<div class="row row-cols-1 row-cols-md-2 g-4">
    <c:forEach var="sale" items="${sales}" varStatus="loop">
        <c:url var="goToSelectedOrder" value="/order/saleDetail/${sale.idOrder}" />
        <div class="col">
            <div class="card h-100" style="cursor: pointer" >
                <div class="card-body">
                    <div class="d-flex w-100 justify-content-between align-items-center">
                        <h6 class="card-title mb-1" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'"><c:out value="${sale.user.name}"/></h6>
                        <small class="text-muted">
                            <i class="bi bi-clock"></i>
                            <fmt:parseDate value="${sale.date}" pattern="yyyy-MM-dd" var="parsedDate"/>
                            <fmt:formatDate value="${parsedDate}" pattern="MM-dd-yyyy" var="formattedDate"/>
                            <c:out value="${formattedDate}"/>
                        </small>
                    </div>
                    <c:if test="${sale.paymentMethod.code == 1}">
                        <span class="badge bg-success">
                            <spring:message code="chef.mySales.cash"/>
                        </span>
                    </c:if>
                    <c:if test="${sale.paymentMethod.code == 2}">
                        <span class="badge bg-success">
                            <spring:message code="chef.mySales.transfer"/>
                        </span>
                    </c:if>
                    <c:set var="itemCount" value="0"/>
                    <c:set var="totalPrice" value="0"/>
                    <c:forEach var="subItem" items="${sale.details}">
                        <c:set var="itemCount" value="${itemCount + subItem.quantity}"/>
                        <c:set var="totalPrice" value="${totalPrice + (subItem.dish.price * subItem.quantity)}"/>
                    </c:forEach>
                    <div class="mt-3">
                        <div class="d-flex justify-content-between align-items-center">
                            <h5 class="mb-0">
                                <i class="bi bi-list-ul"></i> <b><c:out value=" ${itemCount}"/></b> <spring:message code="chef.myPaidOrders.dishes"/>
                            </h5>
                            <h5 class="mb-0">
                                <i class="bi bi-currency-dollar"></i><fmt:formatNumber value="${totalPrice}" type="number" />
                            </h5>
                        </div>
                    </div>
                    <br/>
                    <div class="row justify-content-center">
                        <c:if test="${sale.paymentMethod.code == 2}">
                            <div class="col-md-6 text-center">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/2" var="reg2"/>
                                <form:form action="${reg2}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="btn btn-block btn-outline-danger mt-2" value="<spring:message code='chef.myPending.declineOrder'/>">
                                </form:form>
                            </div>
                            <div class="col-md-6 text-center">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/3" var="reg3"/>
                                <form:form action="${reg3}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="btn btn-block btn-outline-primary mt-2" value="<spring:message code='chef.myPending.acceptOrder'/>">
                                </form:form>
                            </div>
                        </c:if>
                        <c:if test="${sale.paymentMethod.code != 2}">
                            <div class="col-md-6 text-center">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/2" var="reg"/>
                                <form:form action="${reg}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="btn btn-block btn-outline-danger mt-2" value="<spring:message code='chef.myPending.declineOrder'/>">
                                </form:form>
                            </div>
                            <div class="col-md-6 text-center">
                                <c:url value="/chef/updateStatusPayment/${sale.idOrder}/3" var="reg"/>
                                <form:form action="${reg}" method="post" enctype="multipart/form-data">
                                    <input type="submit" class="btn btn-block btn-outline-primary mt-2" value="<spring:message code='chef.myPending.acceptOrder'/>">
                                </form:form>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<!-- Añade estos enlaces a los estilos de Bootstrap si aún no los tienes -->
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-rbsA2VBKQhggwzxH7pPCaAqO46MgnOM80zW1RWuH61DGLwZJEdK2Kadq2F9CUG65" crossorigin="anonymous">
<link href="https://cdnjs.cloudflare.com/ajax/libs/bootstrap-icons/1.9.1/font/bootstrap-icons.min.css" rel="stylesheet">

<style>
    .list-with-dots {
        list-style-type: none;
        padding-left: 0;
    }
    .list-with-dots .list-group-item {
        position: relative;
        padding-left: 1.5rem;
    }
    .list-with-dots .dot {
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        height: 0.5rem;
        width: 0.5rem;
        background-color: #000;
        border-radius: 50%;
        display: inline-block;
    }
</style>
