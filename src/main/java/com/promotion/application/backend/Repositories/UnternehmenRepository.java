package com.promotion.application.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.promotion.application.backend.Entities.Unternehmen;

@Repository
public interface UnternehmenRepository extends JpaRepository<Unternehmen, Long> {
}
