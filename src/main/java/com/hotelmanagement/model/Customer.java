package com.hotelmanagement.model;

import java.time.LocalDate;

public class Customer extends Person implements Comparable<Customer> {
    private transient LocalDate primaryCheckIn;

    public Customer() {
        // For serializers.
    }

    public Customer(String fullName, String email, String phone) {
        super(fullName, email, phone);
    }

    @Override
    public int compareTo(Customer other) {
        if (other == null) {
            return 1;
        }
        String thisName = getFullName() == null ? "" : getFullName();
        String otherName = other.getFullName() == null ? "" : other.getFullName();
        int nameCompare = thisName.compareToIgnoreCase(otherName);
        if (nameCompare != 0) {
            return nameCompare;
        }
        LocalDate thisDate = primaryCheckIn == null ? LocalDate.MAX : primaryCheckIn;
        LocalDate otherDate = other.primaryCheckIn == null ? LocalDate.MAX : other.primaryCheckIn;
        return thisDate.compareTo(otherDate);
    }

    public LocalDate getPrimaryCheckIn() {
        return primaryCheckIn;
    }

    public void setPrimaryCheckIn(LocalDate primaryCheckIn) {
        this.primaryCheckIn = primaryCheckIn;
    }
}
