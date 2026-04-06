package com.factuinjaz.society.repository;

import com.factuinjaz.society.entity.Society;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SocietyRepository extends JpaRepository<Society, UUID> {
}
