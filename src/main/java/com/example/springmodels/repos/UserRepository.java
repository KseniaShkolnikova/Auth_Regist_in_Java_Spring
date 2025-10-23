package com.example.springmodels.repos;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends CrudRepository<ModelUser, Long> {
    ModelUser findByUsername(String username);
    boolean existsByUsername(String username);

    @Query("SELECT u FROM ModelUser u JOIN u.roles r WHERE r = :role")
    List<ModelUser> findByRole(@Param("role") RoleEnum role);

    @Query("SELECT DISTINCT u FROM ModelUser u WHERE :role MEMBER OF u.roles")
    List<ModelUser> findUsersByRole(@Param("role") RoleEnum role);
}