package com.example.springmodels.repos;

import com.example.springmodels.models.Membership;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MembershipRepository extends CrudRepository<Membership, Long> {
    Membership findByType(String type);
    List<Membership> findAll();
}