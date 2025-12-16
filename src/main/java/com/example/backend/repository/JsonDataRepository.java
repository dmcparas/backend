package com.example.backend.repository;

import com.example.backend.entity.JsonData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JsonDataRepository extends JpaRepository<JsonData, String> {
}

