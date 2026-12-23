package com.rbdip.bookstore.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findFirstByFirstNameAndLastNameAndAddressAndPhone(
            String firstName,
            String lastName,
            String address,
            String phone);
}