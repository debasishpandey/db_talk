package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.UserDatabase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDatabaseRepository extends JpaRepository<UserDatabase, Long> {
}
