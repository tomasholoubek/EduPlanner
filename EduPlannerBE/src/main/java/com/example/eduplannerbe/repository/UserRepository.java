package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {

}
