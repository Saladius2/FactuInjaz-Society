package com.factuinjaz.society.repository;

import com.factuinjaz.society.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    Page<Client> findByActiveTrue(Pageable pageable);

    Page<Client> findByNameContainingIgnoreCaseAndActiveTrue(String name, Pageable pageable);
}
