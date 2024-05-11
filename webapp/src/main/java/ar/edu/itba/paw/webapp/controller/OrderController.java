package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.webapp.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.exception.OrderNotFoundException;

import java.util.List;
import java.util.Optional;

@Controller
public class OrderController {


    private final OrderDetailsService orderDetailsService;
    private final ChefService chefService;
    private final OrderService orderService;



    @Autowired
    public OrderController(final OrderDetailsService orderDetailsService, final ChefService chefService, final OrderService orderService) {
        this.orderDetailsService = orderDetailsService;
        this.chefService = chefService;
        this.orderService = orderService;

    }
    @RequestMapping(method = RequestMethod.GET, path = "/order/orderDetail/{orderId:\\d+}")
    public ModelAndView myOrder(@PathVariable("orderId") int orderId){

        final ModelAndView mav = new ModelAndView("order/orderDetail");

        List<OrderDetails> orderDetails = orderDetailsService.getOrderDetails(orderId);
        Order order = orderService.getOrderById(orderId).orElseThrow(OrderNotFoundException::new);
        Optional<Chef> chefOpt = chefService.findChefById(order.getChef());
        chefOpt.ifPresent(chef -> mav.addObject("chef", chef));
        mav.addObject("orderDetails", orderDetails);
        return mav;
    }

    @RequestMapping(method = RequestMethod.GET, path = "/order/saleDetail/{saleId:\\d+}")
    public ModelAndView mySale(@PathVariable("saleId") int saleId){

        final ModelAndView mav = new ModelAndView("order/saleDetail");
        mav.addObject("orderDetails", orderDetailsService.getOrderDetails(saleId));
        return mav;
    }


}
