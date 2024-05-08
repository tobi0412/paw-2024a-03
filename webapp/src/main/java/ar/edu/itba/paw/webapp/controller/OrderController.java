package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.OrderDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class OrderController {


    private final OrderDetailsService order_details_service;



    @Autowired
    public OrderController(final OrderDetailsService order_details_service) {

        this.order_details_service = order_details_service;

    }
    //Orders
    @RequestMapping(method = RequestMethod.GET, path = "/order/orderDetail/{orderId:\\d+}")
    public ModelAndView myOrder(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("order/orderDetail");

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
