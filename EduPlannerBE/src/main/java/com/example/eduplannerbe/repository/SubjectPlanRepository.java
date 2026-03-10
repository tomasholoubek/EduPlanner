package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.enums.Grade;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectPlanRepository extends MongoRepository<SubjectPlan, String> {

  List<SubjectPlan> findBySubjectIdAndSchoolYear(String subjectId, Integer schoolYear);

  List<SubjectPlan> findBySubjectIdIn(List<String> subjectIds);

  boolean existsBySubjectIdAndSchoolYearAndGrade(String subjectId, Integer schoolYear, Grade grade);

  Optional<SubjectPlan> findBySubjectIdAndSchoolYearAndGrade(String subjectId, Integer schoolYear, Grade grade);
}
