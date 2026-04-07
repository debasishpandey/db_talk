package org.dbtalk.dbtalkbackend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.dbtalk.dbtalkbackend.enums.RelationType;

import java.time.LocalDateTime;

@Entity
@Table(name = "db_relationships")
@Data
public class DbRelationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_name")
    private String tableName;

    @Column(name = "column_name")
    private String columnName;

    @Column(name = "referenced_table_name")
    private String referencedTableName;

    @Column(name = "referenced_column_name")
    private String referencedColumnName;
    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type")
    private RelationType relationType;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "database_id", nullable = false)
    private UserDatabase database;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters & Setters
}
