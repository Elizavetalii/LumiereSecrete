package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.Address;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    @Query("SELECT COUNT(s) > 0 FROM Store s WHERE s.address.id = :id")
    boolean isAddressReferenced(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("DELETE FROM Address a WHERE a.id = :id")
    void delete(@Param("id") Long id);
}
