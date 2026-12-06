package com.telusko.SpringBootFirst;

import org.springframework.stereotype.Component;

@Component
public class CPU {
    public void process(){
        System.out.println("Processing");
    }
}
