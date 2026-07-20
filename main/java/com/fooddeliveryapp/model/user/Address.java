package com.fooddeliveryapp.model.user;

public class Address {

    private int id;
    private String addressName;
    private int customerId;

    public Address() {

    }

    public Address(String addressName, int customerId) {

        this.addressName = addressName;
        this.customerId = customerId;

    }

    public Address(int id, String addressName, int customerId) {

        this.id = id;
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

    public int getCustomerId() {
        return customerId;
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
