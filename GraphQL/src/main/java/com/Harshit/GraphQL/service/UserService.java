package com.Harshit.GraphQL.service;

import com.Harshit.GraphQL.entity.User;
import com.Harshit.GraphQL.helper.ExceptionHelper;
import com.Harshit.GraphQL.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    public UserService(UserRepo userRepo){
        this.userRepo = userRepo;
    }

    // creating user
    public User createUser(User user){
        return userRepo.save(user);
    }

    // getting all user
    public List<User> getAllUser(){
        return userRepo.findAll();
    }

    // getting user by ID
    public Optional<User> findUserById(int id){
            return userRepo.findById(id);
    }

    // updating user by ID
    public User updateById(int id, User user){
        User existingUser = userRepo
                .findById(id)
                .orElseThrow((ExceptionHelper::throwResourceNotFound));

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());

        return userRepo.save(existingUser);
    }

    // deleting user
    public void deleteById(int id){
        User user = userRepo
                .findById(id)
                .orElseThrow((ExceptionHelper::throwResourceNotFound));

        userRepo.delete(user);
    }

}
