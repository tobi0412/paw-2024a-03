package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderPatchRequest;
import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.interfaces.OrderStatisticsService;
import ar.edu.itba.paw.interfaces.SecurityService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.OrderDto;
import ar.edu.itba.paw.webapp.form.OrderCountsQueryParams;
import ar.edu.itba.paw.webapp.form.OrderPatchFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.util.Map;

@Component
@Path("/api/orders")
public class OrderResource {

    private static final int CACHE_MAX_AGE = 0; // Cache desactivada para reflejar cambios inmediatamente
    private static final String FRONTEND_BASE_URL = "http://pawserver.it.itba.edu.ar/paw-2024a-03";

    private final OrderService orderService;
    private final SecurityService securityService;
    private final OrderStatisticsService orderStatisticsService;

    @Autowired
    public OrderResource(OrderService orderService,
                         SecurityService securityService,
                         OrderStatisticsService orderStatisticsService) {
        this.orderService = orderService;
        this.securityService = securityService;
        this.orderStatisticsService = orderStatisticsService;
    }

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/counts")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOrdersCounts(@Valid @BeanParam OrderCountsQueryParams params) {
        Chef chef = securityService.getCurrentChef().orElseThrow(() -> 
            new IllegalStateException("Chef should be authenticated at this point"));
        Map<Integer, Integer> countsMap = orderStatisticsService.getChefOrderCounts(chef);
        return Response.ok(countsMap)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
    }

    @GET
    @Path("/{orderId}")
    @Produces(MediaType.APPLICATION_JSON)
   public Response getOrderById(@PathParam("orderId") int orderId, @Context Request request) {
        OrderDto orderDto = OrderDto.fromOrder(uriInfo, orderService.getOrderByIdWithDetailOrThrow(orderId));

        return Response.ok(orderDto)
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, true, true, true, true))
                .build();
    }

    @PATCH
    @Path("/{orderId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchOrder(
            @PathParam("orderId") int orderId,
            @Valid @BeanParam OrderPatchFormData formData) throws IOException {

        User currentUser = securityService.getCurrentUser().orElseThrow(() -> 
            new IllegalStateException("User should be authenticated at this point"));

        // Convertir OrderPatchFormData a OrderPatchRequest
        OrderPatchRequest request = new OrderPatchRequest();
        request.setBaseUrl(FRONTEND_BASE_URL);
        request.setLocale(LocaleContextHolder.getLocale());
        request.setStatus(formData.getStatus());
        request.setPaymentAction(formData.getPaymentAction());
        request.setRating(formData.getRating());
        request.setComment(formData.getComment());
        request.setPaymentReceiptImageFromInputStream(
            formData.getImageInputStream(), 
            SimpleMultipartFile::new
        );


        Order updatedOrder = orderService.patchOrder(orderId, request, currentUser);

        return Response.ok(OrderDto.fromOrder(uriInfo, updatedOrder))
                .cacheControl(CacheUtils.createCacheControl(0, true, true, true, true))
                .build();
    }

}
