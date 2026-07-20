package com.fooddeliveryapp.model.payment;

public interface IPaymentStrategy {
    PaymentResult pay(double amount);
}