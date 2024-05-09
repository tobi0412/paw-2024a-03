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


    private final OrderDetailsService orderDetailsService;



    @Autowired
    public OrderController(final OrderDetailsService orderDetailsService) {

        this.orderDetailsService = orderDetailsService;

    }
    //Orders
    @RequestMapping(method = RequestMethod.GET, path = "/order/orderDetail/{orderId:\\d+}")
    public ModelAndView myOrder(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("order/orderDetail");

        List<OrderDetails> orderDetails = orderDetailsService.getOrderDetails(orderId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }

    // Orders
    @RequestMapping(method = RequestMethod.GET, path = "/order/saleDetail/{saleId:\\d+}")
    public ModelAndView mySale(@PathVariable("saleId") int saleId){

        final ModelAndView mav = new ModelAndView("order/saleDetail");
//        final ModelAndView mav = new ModelAndView("order/orderDetail");

        List<OrderDetails> orderDetails = orderDetailsService.getOrderDetails(saleId);
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }


}
