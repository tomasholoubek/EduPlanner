package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.Subject;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectRepository extends MongoRepository<Subject, String> {

  Optional<Subject> findByName(String name);

  List<Subject> findAllByOrderByNameAsc();
}
