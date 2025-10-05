package com.zrent.authentication.repository;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.zrent.authentication.Model.UserDetails;

@Repository
public interface UserDetailsRepository extends MongoRepository<UserDetails, String> {
     // UserDetails findByEmail(String email);
     Optional<UserDetails> findByUserId(String userId);
}
