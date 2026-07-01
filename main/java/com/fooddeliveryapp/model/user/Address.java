package com.fooddeliveryapp.model.user;

import java.io.Serializable;

public class Address implements Serializable {

    private static int counter = 0;

    private int id;
    private String addressName;
    private int customerId;

    public Address() {

    }

    public Address(String addressName, int customerId) {

        this.id = ++counter;
        this.addressName = addressName;
        this.customerId = customerId;

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAddressName() {
        return addressName;
    }

    public void setAddressName(String addressName) {
        this.addressName = addressName;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public static int getCounter() {
        return counter;
    }

    public static void setCounter(int counter) {
        Address.counter = counter;
    }

    @Override
    public String toString() {

        return "Address{" +
                "id=" + id +
                ", addressName='" + addressName + '\'' +
                ", customerId=" + customerId +
                '}';

    }
}