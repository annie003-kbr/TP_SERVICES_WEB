package com.api.api.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.api.api.model.Cours;

public interface CoursRepository extends JpaRepository<Cours, Long> {
}