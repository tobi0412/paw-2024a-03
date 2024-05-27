<div style="margin-top:20px">
    <c:if test="${empty sales}">
        <div class="text-center">
            <h4><spring:message code="chef.myFinishedOrders.noFinishedOrders"/></h4>
        </div>
    </c:if>
</div>

<div class="grid-container">
     <c:forEach var="sale" items="${sales}" varStatus="loop">
     <c:url var="goToSelectedOrder" value="/order/saleDetail/${sale.idOrder}" />
            <div class="product" style="cursor: pointer" onclick="window.location='${goToSelectedOrder}'" style="cursor: pointer">
                  <div class="d-flex w-100 justify-content-between">
                       <h5 class="mb-1">${sale.client.name}</h5>
                       <small><fmt:formatDate value="${sale.date}" pattern="HH:mm dd/MM/yyyy" /></small>
                  </div>
                  <h6>Platos pedidos: </h6>
                  <c:forEach var="subItem" items="${sale.details}">
                  <p> <b>${subItem.quantity}</b> ${subItem.dishName}</p>
                  </c:forEach>
            </div>
    </c:forEach>
</div>

