package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.OrderDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class OrderController extends MainAbstractController {

    @Autowired
    public OrderController( final UserService user_service, final DishService dish_service, final ImageService image_service, final CategoryService category_service, final NeighborhoodService neighborhood_service, final OrderService order_service, final OrderDetailsService order_details_service, final EmailService email_service, final ChefService chef_service) {
        super(user_service, dish_service, image_service, category_service, neighborhood_service, order_service, order_details_service, email_service, chef_service);
    }

    //Orders
    @RequestMapping(method = RequestMethod.GET, path = "/order/orderDetail/{orderId:\\d+}")
    public ModelAndView myOrder(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("helloworld/orderDetail");

        List<OrderDetails> orderDetails = order_details_service.getOrderDetails(orderId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }

    // Orders
    @RequestMapping(method = RequestMethod.GET, path = "/order/saleDetail/{saleId:\\d+}")
    public ModelAndView mySale(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("helloworld/saleDetail");

        List<OrderDetails> orderDetails = order_details_service.getOrderDetails(orderId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }


}
