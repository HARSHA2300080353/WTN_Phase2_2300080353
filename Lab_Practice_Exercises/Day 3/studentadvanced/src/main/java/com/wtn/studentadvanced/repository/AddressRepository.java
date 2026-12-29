
package com.wtn.studentadvanced.repository;

import com.wtn.studentadvanced.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository
        extends JpaRepository<Address, Long> {
}
