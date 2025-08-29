//package ar.edu.itba.paw.webapp.controller;
//
//import ar.edu.itba.paw.interfaces.ChefService;
//import ar.edu.itba.paw.interfaces.OrderDetailsService;
//import ar.edu.itba.paw.interfaces.OrderService;
//import ar.edu.itba.paw.interfaces.UserService;
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.models.Order;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.webapp.dto.OrderDto;
//import org.glassfish.jersey.media.multipart.FormDataParam;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.ws.rs.*;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.logging.Logger;
//
//@Component
//@Path("/api/orders")
//public class OrderActionsResource {
//
//    public static class CreateOrderRequest { public int chefId; public int[] dishIds; public int[] quantities; }
//
//    private final OrderService orderService;
//    private final OrderDetailsService orderDetailsService;
//    private final UserService userService;
//    private final ChefService chefService;
//
//    private Logger logger = Logger.getLogger(OrderActionsResource.class.getName());
//
//    @Autowired
//    public OrderActionsResource(OrderService orderService, OrderDetailsService orderDetailsService, UserService userService, ChefService chefService) {
//        this.orderService = orderService;
//        this.orderDetailsService = orderDetailsService;
//        this.userService = userService;
//        this.chefService = chefService;
//    }
//
//    @POST
//    @Consumes(MediaType.APPLICATION_JSON)
//    @Produces(MediaType.APPLICATION_JSON)
//    public Response createOrder(CreateOrderRequest req) {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//        User user = userService.findByMail(auth.getName()).orElse(null);
//        if (user == null) return Response.status(Response.Status.UNAUTHORIZED).build();
//
//        Chef chef = chefService.findChefById(req.chefId).orElse(null);
//        if (chef == null) return Response.status(Response.Status.BAD_REQUEST).entity("invalid chefId").build();
//        if (req.dishIds == null || req.quantities == null || req.dishIds.length != req.quantities.length || req.dishIds.length == 0) {
//            return Response.status(Response.Status.BAD_REQUEST).entity("invalid items").build();
//        }
//
//        Order order = orderService.create(user, chef, LocalDateTime.now(), req.dishIds, req.quantities);
//        return Response.status(Response.Status.CREATED).entity(OrderDto.fromOrder(order)).build();
//    }
//
////    @POST
////    @Path("/{orderId}/payment-receipt")
////    @Consumes(MediaType.MULTIPART_FORM_DATA)
////    public Response uploadReceipt(@PathParam("orderId") int orderId,
////                                  @FormDataParam("image") MultipartFile image) throws IOException {
////        orderService.uploadPaymentReceipt(orderId, image, null, null);
////        return Response.noContent().build();
////    }
//}
//
//
