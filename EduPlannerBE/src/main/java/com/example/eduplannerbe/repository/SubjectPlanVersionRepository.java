package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.SubjectPlanVersion;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectPlanVersionRepository extends MongoRepository<SubjectPlanVersion, String> {

  List<SubjectPlanVersion> findBySubjectPlanId(String subjectPlanId);

  void deleteAllBySubjectPlanId(String subjectPlanId);
}
