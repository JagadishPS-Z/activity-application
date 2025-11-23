package com.activity.aiservice.repository;

import com.activity.aiservice.model.Recommendation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecommendationRepository extends MongoRepository<Recommendation,String> {

    Optional<Recommendation> findByActivityId(String activityId);

    List<Recommendation> findByUserId(String userId);
}
