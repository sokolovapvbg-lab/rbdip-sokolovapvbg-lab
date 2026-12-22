
package com.rbdip.bookstore.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findFirstByFullNameAndAddressAndPhone(
            String fullName,
            String address,
            String phone);
}
