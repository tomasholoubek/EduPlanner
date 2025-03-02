package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectRepository extends MongoRepository<Subject, String> {

}
