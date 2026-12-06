package org.example.config;

import org.example.Alien;
import org.example.Desktop;
import org.example.Laptop;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class AppConfig {

    @Bean
    public Desktop desktop(){
        return new Desktop();
    }

    @Bean
    public Laptop laptop(){
        return new Laptop();
    }

    @Bean
    public Alien alien(){
        return new Alien();
    }
}
