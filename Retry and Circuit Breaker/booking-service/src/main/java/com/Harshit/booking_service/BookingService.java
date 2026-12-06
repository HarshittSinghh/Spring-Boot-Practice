
package com.Harshit.booking_service;

import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BookingService {

    private final RestTemplate restTemplate;
    private final String paymentUrl;

    public BookingService(
            @Value("${payment.url}") String paymentUrl) {
        this.restTemplate = new RestTemplate();
        this.paymentUrl = paymentUrl;
    }

    @CircuitBreaker(name = "paymentCircuit", fallbackMethod = "fallback")
    @Retry(name = "paymentRetry")
    public String bookTicket() {
        System.out.println("Attempting payment request...");

        String response = restTemplate.getForObject(
                paymentUrl, String.class);

        return "Booking confirmed: " + response;
    }

    public String fallback(Exception e) {
        return "Payment service is currently unavailable. Please try again later.";
    }
}
