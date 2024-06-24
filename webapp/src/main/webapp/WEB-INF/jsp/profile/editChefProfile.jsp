<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>

    <head>
        <c:url var="cssCreateDishUrl" value="/css/createDish.css" />
        <link href="${cssCreateDishUrl}" rel="stylesheet"/>
        <c:url var="cssUrl" value="/css/style.css" />
        <link href="${cssUrl}" rel="stylesheet"/>

        <title>LunchBox</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
        <%@ include file="../components/favicon.jsp" %>
    </head>
    <c:url var="backgroundImgUrl" value="/media/landingPhoto.png" />
    <body style="background-image: url('${backgroundImgUrl}'); background-size: cover; background-repeat: no-repeat;">

        <div class="container-createDish">
            <h2><spring:message code="profile.registerChef.editChef"/></h2>
            <c:url value="/profile/editChefProfile" var="reg"/>
            <form:form action="${reg}" method="post" modelAttribute="EditChefForm" enctype="multipart/form-data">
                <div class="row">
                    <label for="firstName" class="form-label">
                        <spring:message code="main.createUser.name"/>
                        <spring:message code="main.createUser.name1" var="name"/>
                        <form:input path="firstName" placeholder="${name}" type="text" class="form-control"/>
                    </label>
                    <form:errors path="firstName" element="p" cssClass="error"/>
                </div>

                <div class="row">
                    <div class="col-6">
                        <label for="lastName" class="form-label">
                            <spring:message code="main.createUser.lname"/>
                            <spring:message code="main.createUser.lname1" var="lname"/>
                            <form:input path="lastName" placeholder="${lname}" type="text" class="form-control"/>
                        </label>
                        <form:errors path="lastName" element="p" cssClass="error"/>
                    </div>
                    <div class="col-6">
                        <label for="phone">
                            <spring:message code="main.createUser.phone"/>
                            <spring:message code="main.createUser.phone1" var="phone"/>
                            <form:input path="phone" placeholder="${phone}" type="text"/>
                        </label>
                        <form:errors path="phone" element="p" cssClass="error"/>
                    </div>
                </div>



                <div class="row">
                    <div class="col-6">
                        <label for="address" class="form-label">
                            <spring:message  code="profile.registerChef.address"/>
                            <spring:message  code="profile.registerChef.address1" var="address"/>
                            <form:input path="address" placeholder="${address}" type="text" class="form-control"/>
                        </label>
                        <form:errors path="address" element="p" cssClass="error"/>
                    </div>
                    <div class="col-6">
                        <label>
                            <spring:message code="profile.registerChef.neighborhood"/>
                        </label>
                        <form:select path="fkNeighborhood">
                            <c:forEach var="neighborhood" items="${neighborhoods}">
                                <c:if test="${EditChefForm.fkNeighborhood == neighborhood.id}">
                                    <option value="<c:out value="${neighborhood.id}"/>" selected><c:out value="${neighborhood.name}"/></option>
                                </c:if>
                                <c:if test="${EditChefForm.fkNeighborhood != neighborhood.id}">
                                    <option value="<c:out value="${neighborhood.id}"/>"><c:out value="${neighborhood.name}"/></option>
                                </c:if>
                            </c:forEach>
                        </form:select>
                    </div>
                </div>

                <div class="row">
                    <label for="description">
                        <spring:message code="dish.createDish.description"/>
                        <spring:message  code="profile.registerChef.description1" var="desc"/>
                        <form:textarea path="description" placeholder="${desc}" class="form-control w-100"/>
                    </label>
                    <form:errors path="description" element="p" cssClass="error"/>
                </div>

                <div class="row">
                    <h4>
                        <spring:message code="profile.registerChef.paymentMethods"/>
                    </h4>
                </div>

                <div class="row">
                    <label for="cash">
                        <spring:message code="profile.registerChef.cash"/>
                        <form:checkbox path="cash" cssStyle="margin-top: 5px"/>
                    </label>
                </div>

                <div class="row">
                    <label for="transfer">
                        <spring:message code="profile.registerChef.transfer"/>
                        <form:checkbox path="transfer" id="transferCheckbox" cssStyle="margin-top: 5px"/>
                    </label>
                </div>

                    <c:if test="${EditChefForm.transfer}">
                <div class="row" id="cbuRow" style="display: block">
                    </c:if>
                    <c:if test="${EditChefForm.transfer == false}">
                <div class="row" id="cbuRow" style="display: none">
                    </c:if>
                    <label for="cbu" class="form-label">
                        <spring:message  code="profile.registerChef.cbu"/>
                        <spring:message  code="profile.registerChef.cbu" var="cbu"/>
                        <form:input path="cbu" placeholder="${cbu}" type="text" class="form-control" />
                    </label>
                </div>
                        <form:errors path="cbu" element="p" cssClass="error"/>
                <br/>
                <br/>

                <div class="row">
                    <label for="image"><spring:message code="dish.createDish.photo"/></label>

                    <form:input path="image" id="image" name="image" type="file" accept=".jpg, .jpeg, .png"/>
                    <b><spring:message code="dish.createDish.updateImage"/></b>
                </div>

            <div class="row">
                <div class="col text-center">
                        <input type="submit" class="button2 mt-4" value=<spring:message code="profile.editProfile.saveChanges"/>>
                    </div>
            </div>
            </form:form>

            <div class="row">
                <div class="col text-center">
                        <c:url value="/profile/myProfile" var="goBack"/>
                            <a href="${goBack}">
                                <button style="font-size:16px; font-weight: bold; color: #ff0101; background-color: white; border: none; cursor:pointer;" >
                                    <u><spring:message code="dish.updateDish.cancel"/></u>
                                </button>
                            </a>
                    </div>
                </div>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

        <script>
            document.getElementById('transferCheckbox').addEventListener('change', function() {
                var cbuRow = document.getElementById('cbuRow');
                if (this.checked) {
                    cbuRow.style.display = 'block';
                } else {
                    cbuRow.style.display = 'none';
                }
            });
        </script>
    </body>
</html>



