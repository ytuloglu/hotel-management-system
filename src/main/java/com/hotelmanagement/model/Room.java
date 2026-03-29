package com.hotelmanagement.model;

public class Room {
    private int id;
    private String name;
    private String type;
    private int capacity;
    private double price;

    public Room() {
        // For serializers.
    }

    public Room(int id, String name, String type, int capacity, double price) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
