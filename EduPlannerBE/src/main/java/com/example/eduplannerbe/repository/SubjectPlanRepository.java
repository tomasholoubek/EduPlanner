package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.SubjectPlan;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectPlanRepository extends MongoRepository<SubjectPlan, Integer> {

}
