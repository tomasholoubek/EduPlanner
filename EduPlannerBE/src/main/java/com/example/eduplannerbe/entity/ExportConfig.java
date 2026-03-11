package com.example.eduplannerbe.entity;

import com.example.eduplannerbe.enums.PageOrientation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Document(collection = "export_config")
public class ExportConfig extends AbstractEntity {

  private Boolean includeTitlePage;
  private TitlePageSettings titlePageSettings;
  private Boolean includeTableOfContents;
  private Boolean includePageNumbers;
  private PageOrientation pageOrientation;
}
