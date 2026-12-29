package com.h4rsh.ingestion_service.v1.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.h4rsh.ingestion_service.v1.repository.entity.DocumentEntity;

public interface DocumentRepository extends JpaRepository<DocumentEntity, String> {   
}
