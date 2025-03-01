package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.Month;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class MonthlyPlan extends AbstractEntity {

  private Month month;

  private List<Topic> topics;

  private String description;

  private String outcome;
}
