
package com.Harshit.GraphQL.service;

import com.Harshit.GraphQL.entity.Orders;
import com.Harshit.GraphQL.entity.User;
import com.Harshit.GraphQL.helper.ExceptionHelper;
import com.Harshit.GraphQL.repo.OrderRepo;
import com.Harshit.GraphQL.repo.UserRepo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepo orderRepo;
    private final UserRepo userRepo;

    public OrderService(OrderRepo orderRepo, UserRepo userRepo) {
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
    }

    // Create Order and associate it with a User
    @Transactional
    public Orders createOrder(Orders order, Integer userId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        order.setUser(user);

        return orderRepo.save(order);
    }

    // Find all orders
    public List<Orders> wiewAllOrder() {
        return orderRepo.findAll();
    }

    // Find order by ID
    public Optional<Orders> findById(Long id) {
        return orderRepo.findById(id);
    }

    // Delete order by ID
    public Boolean deleteOrder(Long id) {

        Orders order = orderRepo.findById(id)
                .orElseThrow(ExceptionHelper::throwOrderNotFound);

        orderRepo.delete(order);

        return true;
    }
}
