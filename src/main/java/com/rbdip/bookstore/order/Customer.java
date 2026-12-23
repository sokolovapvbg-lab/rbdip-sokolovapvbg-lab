package com.rbdip.bookstore.order;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String address;

    private String phone;

    protected Customer() {
    }

    public Customer(String fullName, String address, String phone) {
        String normalizedName = fullName == null ? "" : fullName.trim();
        int separator = normalizedName.indexOf(' ');

        if (separator < 0) {
            this.firstName = normalizedName;
            this.lastName = "";
        } else {
            this.firstName = normalizedName.substring(0, separator);
            this.lastName = normalizedName.substring(separator + 1).trim();
        }

        this.address = address;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return (firstName + " " + lastName).trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }
}