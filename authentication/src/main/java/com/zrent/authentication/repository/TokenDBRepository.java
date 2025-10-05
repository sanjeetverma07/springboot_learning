package com.zrent.authentication.repository;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import com.zrent.authentication.Model.TokenDB;

@Repository
public interface TokenDBRepository extends MongoRepository<TokenDB, String> {
     TokenDB findByToken(String token);
     @Query("{ 'userId' : ?0 }")
     TokenDB findByUserId(String userId);
     List<TokenDB> findByIsUsedTrueOrExpiresAtLessThan(String currentTime);
}
