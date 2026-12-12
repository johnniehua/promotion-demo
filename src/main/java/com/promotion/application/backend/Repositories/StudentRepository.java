package com.promotion.application.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.promotion.application.backend.Entities.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
}
