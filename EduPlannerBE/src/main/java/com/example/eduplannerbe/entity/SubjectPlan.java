package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.Grade;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Document(collection = "subject_plan")
public class SubjectPlan extends AbstractEntity {

  private Integer schoolYear;

  @DBRef
  private Subject subject;

  private Grade grade;

  @DBRef
  private List<SubjectPlanVersion> versions;

}
