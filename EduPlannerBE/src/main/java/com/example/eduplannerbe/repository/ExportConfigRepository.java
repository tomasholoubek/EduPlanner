package com.example.eduplannerbe.repository;

import com.example.eduplannerbe.entity.ExportConfig;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ExportConfigRepository extends MongoRepository<ExportConfig, String> {

  Optional<ExportConfig> findFirstBy();
}
