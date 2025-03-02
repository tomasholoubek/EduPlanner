package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.SubjectPlanVersion;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectPlanVersionRepository extends MongoRepository<SubjectPlanVersion, Integer> {

}
