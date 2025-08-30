// package ar.edu.itba.paw.webapp.controller;

// import ar.edu.itba.paw.interfaces.*;
// import ar.edu.itba.paw.models.Chef;
// import ar.edu.itba.paw.models.Order;
// import ar.edu.itba.paw.models.OrderDetails;
// import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
// import ar.edu.itba.paw.webapp.form.UploadPaymentForm;
// import ar.edu.itba.paw.webapp.form.UserForm;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Controller;
// import org.springframework.validation.BindingResult;
// import org.springframework.web.bind.annotation.ModelAttribute;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestMethod;
// import org.springframework.web.servlet.ModelAndView;
// import ar.edu.itba.paw.models.User;
// import ar.edu.itba.paw.webapp.exception.OrderNotFoundException;

// import javax.servlet.http.HttpServletRequest;
// import javax.validation.Valid;
// import java.io.IOException;
// import java.util.List;
// import java.util.Optional;

// @Controller
// public class OrderController extends AbstractController{


//     private final OrderDetailsService orderDetailsService;
//     private final OrderService orderService;



//     @Autowired
//     public OrderController(final OrderDetailsService orderDetailsService, final OrderService orderService, final ChefService chefService, final UserService userService) {
//         super(userService, chefService);
//         this.orderDetailsService = orderDetailsService;
//         this.orderService = orderService;

//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/order/orderDetail/{orderId:\\d+}")
//     public ModelAndView myOrder(@PathVariable("orderId") int orderId,
//                                 @ModelAttribute("UploadPaymentForm") UploadPaymentForm form){

//         final ModelAndView mav = new ModelAndView("order/orderDetail");

//         List<OrderDetails> orderDetails = orderDetailsService.getOrderDetails(orderId);
//         Order order = orderService.getOrderById(orderId).orElseThrow(OrderNotFoundException::new);
//         mav.addObject("order",order);
//         mav.addObject("orderDetails", orderDetails);
//         return mav;
//     }

//     @RequestMapping(method = RequestMethod.POST, path = "/order/orderDetail/{orderId:\\d+}")
//     public ModelAndView myOrder(@PathVariable("orderId") int orderId,
//                                 @Valid @ModelAttribute("UploadPaymentForm") UploadPaymentForm form,
//                                 final BindingResult errors,
//                                 HttpServletRequest request) throws IOException {
//
//         if(errors.hasErrors()){
//             return myOrder(orderId,form);
//         }
//         orderService.uploadPaymentReceipt(orderId,form.getImage(),getBaseUrl(request),request.getLocale());
//         return myOrder(orderId,form);
//     }

//     @RequestMapping(method = RequestMethod.GET, path = "/order/saleDetail/{saleId:\\d+}")
//     public ModelAndView mySale(@PathVariable("saleId") int saleId){

//         final ModelAndView mav = new ModelAndView("order/saleDetail");
//         mav.addObject("orderDetails", orderDetailsService.getOrderDetails(saleId));
//         return mav;
//     }
//     private String getBaseUrl(HttpServletRequest req) {
//         return req.getScheme() + "://" +
//                 req.getServerName() + ":" +
//                 req.getServerPort() +
//                 req.getContextPath();
//     }
// }
