
package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import org.hibernate.query.Query;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure()
                .buildSessionFactory();

        Session session = factory.openSession();

        Laptop laptop = session.getReference(Laptop.class,102);

        if (laptop != null) {
            System.out.println(laptop.getBrand());
        } else {
            System.out.println("Laptop not found");
        }

        session.close();
        factory.close();
    }
}
