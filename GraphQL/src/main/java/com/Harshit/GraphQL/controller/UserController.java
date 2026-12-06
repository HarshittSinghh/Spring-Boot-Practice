package com.Harshit.GraphQL.controller;

import com.Harshit.GraphQL.entity.User;
import com.Harshit.GraphQL.service.UserService;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @QueryMapping
    public List<User> getAllUsers() {
        return userService.getAllUser();
    }

    // Get user by ID
    @QueryMapping
    public User getUserById(@Argument String id) {
        int userId = Integer.parseInt(id);

        return userService.findUserById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));
    }

    // Create user
    @MutationMapping
    public User createUser(
            @Argument String name,
            @Argument String phone,
            @Argument String email,
            @Argument String password) {

        User user = new User();

        user.setName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setPassword(password);

        return userService.createUser(user);
    }

    // Delete user
    @MutationMapping
    public Boolean deleteUser(@Argument String userId) {

        userService.deleteById(Integer.parseInt(userId));

        return true;
    }
}
