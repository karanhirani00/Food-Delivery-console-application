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



    public String getAddressName() {
        return addressName;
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