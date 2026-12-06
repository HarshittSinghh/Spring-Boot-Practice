package org.example;

import org.example.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            Alien a1 = context.getBean(Alien.class);
            a1.setAge(21);
            a1.setName("Messi");
            System.out.println(a1.getAge());
            System.out.println(a1.getName());

            Desktop obj = context.getBean(Desktop.class);
            obj.coding();

            Laptop obj1 = context.getBean(Laptop.class);
            obj1.coding();
        }
    }
}