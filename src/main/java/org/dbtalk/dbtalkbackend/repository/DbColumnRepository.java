package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.DbColumn;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DbColumnRepository extends JpaRepository<DbColumn, Long> {

    void deleteByDatabaseId(Long databaseId);
}