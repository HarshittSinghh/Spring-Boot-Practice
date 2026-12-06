
package com.Harshit.GraphQL.controller;

import com.Harshit.GraphQL.entity.Orders;
import com.Harshit.GraphQL.service.OrderService;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Get all orders
    @QueryMapping
    public List<Orders> getOrders() {
        return orderService.wiewAllOrder();
    }

    // Get order by ID
    @QueryMapping
    public Orders getOrder(@Argument String orderId) {

        Long id = Long.parseLong(orderId);

        return orderService.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order Not Found"));
    }

    // Create order
    @MutationMapping
    public Orders createOrder(
            @Argument String orderDetail,
            @Argument String address,
            @Argument Integer price,
            @Argument Integer userId) {

        Orders order = new Orders();

        order.setOrderDetail(orderDetail);
        order.setAddress(address);
        order.setPrice(price);

        return orderService.createOrder(order, userId);
    }

    // Delete order
    @MutationMapping
    public Boolean deleteOrder(@Argument String orderId) {

        return orderService.deleteOrder(
                Long.parseLong(orderId));
    }
}
