package com.factuinjaz.society.repository;

import com.factuinjaz.society.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    Page<Supplier> findByActiveTrue(Pageable pageable);

    Page<Supplier> findByNameContainingIgnoreCaseAndActiveTrue(String name, Pageable pageable);
}
