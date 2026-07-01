package com.fooddeliveryapp.model.payment;

public class UpiPayment implements IPaymentStrategy {

    @Override
    public PaymentResult pay(double amount) {
        System.out.println("Processing UPI payment of ₹" + amount + "...");
        return new PaymentResult(true, "UPI payment of ₹" + amount + " successful");
    }
}