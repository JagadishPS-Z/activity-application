package com.activity.googlefitservice.repository;

import com.activity.googlefitservice.model.GoogleToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GoogleTokenRepository extends MongoRepository<GoogleToken, String> {
    Optional<GoogleToken> findByUserId(String userId);
}
