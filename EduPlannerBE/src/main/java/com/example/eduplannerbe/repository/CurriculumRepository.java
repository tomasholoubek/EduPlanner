package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.Curriculum;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CurriculumRepository extends MongoRepository<Curriculum, String> {

  Optional<Curriculum> findBySchoolYear(Integer schoolYear);

  boolean existsBySchoolYear(Integer schoolYear);
}
