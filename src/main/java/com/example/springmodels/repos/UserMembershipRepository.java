package com.example.springmodels.repos;

import com.example.springmodels.models.Membership;
import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.UserMembershipModel;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface UserMembershipRepository extends CrudRepository<UserMembershipModel, Long> {
    List<UserMembershipModel> findByUserAndActiveTrue(ModelUser user);
    List<UserMembershipModel> findByUser(ModelUser user);
    boolean existsByUserAndMembershipAndActiveTrue(ModelUser user, Membership membership);

}