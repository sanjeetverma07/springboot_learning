package com.zrent.authentication.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.zrent.authentication.Model.User;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
     User findByEmail(String email);
}
