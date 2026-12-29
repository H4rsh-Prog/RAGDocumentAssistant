package com.h4rsh.ingestion_service.v1.repository.entity;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "tenant", schema = "rda_schema")
public class TenantEntity {
    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String tenantId = UUID.randomUUID().toString();
    @Column(name = "name")
    private String tenantName;
    @Column(name = "password")
    private String tenantPassword;
    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<DocumentEntity> tenantDocuments;
}
