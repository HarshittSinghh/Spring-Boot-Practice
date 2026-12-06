package com.Harshit.GraphQL.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Data
@NoArgsConstructor
@AllArgsConstructor


public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    private String orderDetail;
    private String address;
    private int price;

    @ManyToOne
    private User user;

}
