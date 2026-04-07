package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.DbTable;
import org.dbtalk.dbtalkbackend.entity.UserDatabase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DbTableRepository extends JpaRepository<DbTable, Long> {
    List<DbTable> findByDatabase(UserDatabase db);

    void deleteByDatabaseId(Long databaseId);
}
