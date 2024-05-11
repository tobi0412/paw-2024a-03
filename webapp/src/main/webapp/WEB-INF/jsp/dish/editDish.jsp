<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>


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
    <h2><spring:message code="dish.createDish.editDish"/> ${dish.name}</h2>
    <c:url value="/chef/editDish/${dish.id}" var="dish"/>
    <form:form action="${dish}" method="post" modelAttribute="updateDishForm" enctype="multipart/form-data">
        <div class="row">
            <label for="name" class="form-label">
                <spring:message code="dish.createDish.dishName"/>
                <spring:message code="dish.createDish.dishName.placeholder" var="placeholderText" />
                <form:input path="name" placeholder="${placeholderText}" type="text" class="form-control"/>
            </label>
            <form:errors path="name" element="p" cssClass="error"/>
        </div>

        <div class="row">
            <label for="description">
                <spring:message code="dish.createDish.description"/>
                <spring:message code="dish.createDish.description.placeholder" var="placeholderText" />
                <form:textarea path="description" placeholder="${placeholderText}" class="form-control w-100"/>
            </label>
            <form:errors path="description" element="p" cssClass="error"/>
        </div>


        <div class="row">
            <div class="col">
                <label for="category">
                    <spring:message code="dish.createDish.category"/>
                </label>
                <select id="category" name="category">
                    <c:forEach var="category" items="${categories}">
                        <c:if test="${updateDishForm.category == category.id}">
                            <option value="${category.id}" selected>${category.name}</option>
                        </c:if>
                        <c:if test="${updateDishForm.category != category.id}">
                            <option value="${category.id}" >${category.name}</option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>

            <div class="col">
                <label for="step">
                    <spring:message code="dish.createDish.step"/>
                </label>
                <select id="step" name="step">
                    <c:if test="${updateDishForm.step == 1}">
                        <option value="1" selected>
                            <spring:message code="dish.createDish.step1"/>
                        </option>
                    </c:if>
                    <c:if test="${updateDishForm.step != 1}">
                        <option value="1">
                            <spring:message code="dish.createDish.step1"/>
                        </option>
                    </c:if>
                    <c:if test="${updateDishForm.step == 2}">
                        <option value="2" selected>
                            <spring:message code="dish.createDish.step2"/>
                        </option>
                    </c:if>
                    <c:if test="${updateDishForm.step != 2}">
                        <option value="2">
                            <spring:message code="dish.createDish.step2"/>
                        </option>
                    </c:if>
                    <c:if test="${updateDishForm.step == 3}">
                        <option value="3" selected>
                            <spring:message code="dish.createDish.step3"/>
                        </option>
                    </c:if>
                    <c:if test="${updateDishForm.step != 3}">
                        <option value="3">
                            <spring:message code="dish.createDish.step3"/>
                        </option>
                    </c:if>
                </select>
            </div>
        </div>
        <br/>
        <div class="row">
            <div class="col">
                <label for="stock">
                    <spring:message code="dish.createDish.stock"/>
                    <form:input path="stock" type="number" placeholder="Stock" />
                </label>
                <form:errors path="stock" element="p" cssClass="error"/>
            </div>
            <div class="col">
                <label for="price">
                    <spring:message code="dish.createDish.price"/>
                    <spring:message code="dish.createDish.price.placeholder" var="placeholderText" />
                    <form:input path="price" placeholder="${placeholderText}" type="number"/>
                </label>
                <form:errors path="price" element="p" cssClass="error" />
            </div>
        </div>
        <div class="row">
            <label for="image">
                <spring:message code="dish.createDish.image"/>

            </label>
            <br/>
            <label>
                <spring:message code="dish.createDish.updateImage"/>
            </label>
                <%--                    <input type="file" id="image" name="image" accept=".jpg" class="img_btn" style="margin-bottom: 40px">--%>
            <form:input path="image" id="image" name="image" type="file" accept=".jpg, .jpeg, .png" style="margin-bottom: 40px"/>
            <form:errors path="image" element="p" cssClass="error" />
            <br/>
<%--            <span><spring:message code="dish.createDish.prevImage"/></span>--%>
<%--            <c:url value="/getImage/${dish.fkImage}" var="imagen" />--%>
<%--            <img src="${imagen}" alt="Imagen" style="width: auto; height: 100%; display: block; margin: 0 auto;">--%>
        </div>

        <div class="row">
            <div class="position-relative">
                <div class="position-absolute top-50 start-50 translate-middle">
                    <input type="submit" class="button" value="<spring:message code="dish.updateDish.send"/> ">
                </div>
            </div>
        </div>
        <br/>
        <br/>

    </form:form>
    <div class="row">
        <div class="position-relative">
            <div class="position-absolute top-50 start-50 translate-middle">
                <c:url value="/chef/myDishes" var="myDishes"/>
                <a href="${myDishes}">
                    <button class="button2">
                        <spring:message code="dish.updateDish.cancel"/>
                    </button>
                </a>
            </div>
        </div>
    </div>
    <br/>
    <br/>
</div>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.6/dist/umd/popper.min.js" integrity="sha384-oBqDVmMz9ATKxIep9tiCxS/Z9fNfEXiDAYTujMAeBAsjFuCZSmKbSSUnQlmh/jp3" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.min.js" integrity="sha384-cuYeSxntonz0PPNlHhBs68uyIAVpIIOZZ5JqeqvYYIcEL727kskC66kF92t6Xl2V" crossorigin="anonymous"></script>

</body>
</html>



