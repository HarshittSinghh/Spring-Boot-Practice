package com.Harshit.GraphQL.helper;

public class ExceptionHelper {
    public  static RuntimeException throwResourceNotFound(){
        return new RuntimeException("User Not Found..!! Error 404");
    }

    public  static RuntimeException throwOrderNotFound(){
        return new RuntimeException("Order Not Found..!! Error 404");
    }
}
