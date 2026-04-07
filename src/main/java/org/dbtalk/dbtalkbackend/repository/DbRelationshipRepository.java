package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.DbRelationship;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DbRelationshipRepository extends JpaRepository<DbRelationship, Long> {

    void deleteByDatabaseId(Long databaseId);
}