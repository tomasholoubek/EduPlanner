package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.SchoolMonth;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class MonthlyPlan {

  private SchoolMonth month;

  private List<Topic> topics;

  private String description;

  private String outcome;
}
