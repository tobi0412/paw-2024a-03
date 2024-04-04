<%@page contentType="text/html;charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>

<html>

<head>
    <c:url var="cssUrl" value="/css/style.css" />
    <link href="${cssUrl}" rel="stylesheet"/>
    <title>LunchBox</title>
</head>
<body>

<div class="imagen-con-borde">
    <c:url var="landingImg" value="/media/landingPhoto.png" />
    <img src="${landingImg}" alt="Imagen de la landing page">
</div>
<div class="container">
    <h1 class="title"> <b>LunchBox</b></h1>
    <h3 class="subtitle">El sitio para comprar comida sana y casera, como si fuera de la abuela.</h3>
    <c:url var="createDishURL" value="/createDish" />
    <a href="${createDishURL}">
        <button class="button">Soy Cocinero</button>
    </a>
    <c:url var="showDishURL" value="/showDish" />
    <a href="${showDishURL}">
        <button class="button">Soy Comprador</button>
    </a>
</div>
</body>
</html>

<!--
<html>
<head>
    <meta charset="utf-8">
    <title>LunchBox</title>

    <link href="https://assets.website-files.com/604b35876a71cbbd84768e36/css/az-bold.webflow.bb17c491f.css" rel="stylesheet" type="text/css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css?family=Open+Sans:300,300italic,400,400italic,600,600italic,700,700italic,800,800italic%7CManrope:200,300,regular,500,600,700,800" media="all">

</head>
<body>
<div data-collapse="medium" data-animation="default" data-duration="400" data-easing="ease" data-easing2="ease" role="banner" class="fixed-nav w-nav" style="opacity: 1;">
    <div class="container nav-container w-container">
        <a href="/" aria-current="page" class="brand w-nav-brand w--current" aria-label="home"><img src="https://mma.prnewswire.com/media/1887653/Lunchbox_Logo.jpg?p=facebook" alt="" class="nav-logo"></a>
        <nav role="navigation" class="nav-menu w-nav-menu">
            <a href="#FeatureList" class="nav-link w-inline-block">
                <div class="nav-link-text">Feature List</div>
            </a>
            <a href="#About" class="nav-link w-inline-block">
                <div class="nav-link-text">About LunchBox</div>
            </a>
            <div class="nav-cta-button"><a href="https://webflow.com/templates/html/bold-app-website-template" target="_blank" class="button w-button">Iniciar Sesion</a></div>
        </nav>
        <div class="menu-button w-nav-button" style="-webkit-user-select: text;" aria-label="menu" role="button" tabindex="0" aria-controls="w-nav-overlay-0" aria-haspopup="menu" aria-expanded="false"><img src="https://assets.website-files.com/604b35876a71cbbd84768e36/604b35876a71cb400b768e66_menu-icon-white.svg" loading="lazy" alt=""></div>
    </div>
    <div class="w-nav-overlay" data-wf-ignore="" id="w-nav-overlay-0"></div>
</div>
<div class="section-hero">
    <div style="opacity: 1;" class="ellipses-holder">
        <div style="transform: translate3d(0px, 0px, 0px) scale3d(1, 1, 1) rotateX(0deg) rotateY(0deg) rotateZ(105.203deg) skew(0deg, 0deg); transform-style: preserve-3d; will-change: transform;" class="ellipse-right"></div>
        <div style="transform: translate3d(0px, 0px, 0px) scale3d(1, 1, 1) rotateX(0deg) rotateY(0deg) rotateZ(105.203deg) skew(0deg, 0deg); transform-style: preserve-3d; will-change: transform;" class="ellipse-left"></div>
    </div>
    <div class="main-hero-container">
        <div class="small-container">
            <div class="text-center">
                <h1 style="transform: translate3d(0px, 0px, 0px) scale3d(1, 1, 1) rotateX(0deg) rotateY(0deg) rotateZ(0deg) skew(0deg, 0deg); transform-style: preserve-3d; opacity: 1;" class="main-heading">LunchBox</h1>
                <div class="w-layout-grid grid-10-columns">
                    <p id="w-node-_72db7d5e-67ba-1361-b1aa-1a07ac8f1178-ac768e33" style="transform: translate3d(0px, 0px, 0px) scale3d(1, 1, 1) rotateX(0deg) rotateY(0deg) rotateZ(0deg) skew(0deg, 0deg); transform-style: preserve-3d; opacity: 1;" class="hero-description">El sitio para comer comida sana y casera, como si fuera de la abuela.</p>
                </div>
                <div style="transform: translate3d(0px, 0px, 0px) scale3d(1, 1, 1) rotateX(0deg) rotateY(0deg) rotateZ(0deg) skew(0deg, 0deg); transform-style: preserve-3d; opacity: 1;" class="download-buttons hero-download-buttons">
                    <div class="download-button">
                        <a target="_blank" class="button download w-inline-block">
                            <div> Soy Cocinero</div>
                        </a>
                    </div>
                    <div class="download-button last">
                        <a target="_blank" class="button download w-inline-block">
                            <div> Soy Usuario</div>
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>

</div>
</div>
</div>
-->

</body>
</html>
