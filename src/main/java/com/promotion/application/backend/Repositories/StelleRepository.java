package com.promotion.application.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.promotion.application.backend.Entities.Stelle;

import java.util.List;

@Repository
public interface StelleRepository extends JpaRepository<Stelle, Long> {
    List<Stelle> findByUnternehmen_Id(Long unternehmenId);
}
