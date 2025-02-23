package com.example.eduplannerbe.entity;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.MongoId;

public class AbstractEntity {
  private @MongoId ObjectId id;
}
