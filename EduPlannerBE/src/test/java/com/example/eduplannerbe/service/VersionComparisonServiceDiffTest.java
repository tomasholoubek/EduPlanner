package com.example.eduplannerbe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.example.eduplannerbe.dto.comparison.DiffSegmentDto;
import com.example.eduplannerbe.dto.comparison.FieldChangeDto;
import com.example.eduplannerbe.enums.DiffSegmentType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VersionComparisonServiceDiffTest {

  private VersionComparisonService service;

  @BeforeEach
  void setUp() {
    SubjectPlanVersionService mockVersionService = mock(SubjectPlanVersionService.class);
    service = new VersionComparisonService(mockVersionService);
  }

  @Test
  void shouldReturnNullDiffSegmentsWhenFieldsAreIdentical() {
    FieldChangeDto result = service.compareFields("Same text", "Same text");

    assertThat(result.isChanged()).isFalse();
    assertThat(result.getDiffSegments()).isNull();
  }

  @Test
  void shouldReturnNullDiffSegmentsWhenBothNull() {
    FieldChangeDto result = service.compareFields(null, null);

    assertThat(result.isChanged()).isFalse();
    assertThat(result.getDiffSegments()).isNull();
  }

  @Test
  void shouldDetectInsertedWord() {
    FieldChangeDto result = service.compareFields("Úvod do algebry", "Úvod do lineární algebry");

    assertThat(result.isChanged()).isTrue();
    assertThat(result.getDiffSegments()).isNotNull();

    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).extracting(DiffSegmentDto::getType)
        .containsExactly(DiffSegmentType.EQUAL, DiffSegmentType.INSERT, DiffSegmentType.EQUAL);
    assertThat(segments.get(0).getText()).isEqualTo("Úvod do ");
    assertThat(segments.get(1).getText()).isEqualTo("lineární ");
    assertThat(segments.get(2).getText()).isEqualTo("algebry");
  }

  @Test
  void shouldDetectDeletedWord() {
    FieldChangeDto result = service.compareFields("Úvod do lineární algebry", "Úvod do algebry");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).extracting(DiffSegmentDto::getType)
        .containsExactly(DiffSegmentType.EQUAL, DiffSegmentType.DELETE, DiffSegmentType.EQUAL);
    assertThat(segments.get(1).getText()).isEqualTo("lineární ");
  }

  @Test
  void shouldDetectReplacedWord() {
    FieldChangeDto result = service.compareFields("Old description", "New description");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).extracting(DiffSegmentDto::getType)
        .containsExactly(DiffSegmentType.DELETE, DiffSegmentType.INSERT, DiffSegmentType.EQUAL);
    assertThat(segments.get(0).getText()).isEqualTo("Old");
    assertThat(segments.get(1).getText()).isEqualTo("New");
    assertThat(segments.get(2).getText()).isEqualTo(" description");
  }

  @Test
  void shouldHandleSourceNull() {
    FieldChangeDto result = service.compareFields(null, "New text");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).hasSize(1);
    assertThat(segments.get(0).getType()).isEqualTo(DiffSegmentType.INSERT);
    assertThat(segments.get(0).getText()).isEqualTo("New text");
  }

  @Test
  void shouldHandleTargetNull() {
    FieldChangeDto result = service.compareFields("Old text", null);

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).hasSize(1);
    assertThat(segments.get(0).getType()).isEqualTo(DiffSegmentType.DELETE);
    assertThat(segments.get(0).getText()).isEqualTo("Old text");
  }

  @Test
  void shouldHandleEmptySourceToNonEmpty() {
    FieldChangeDto result = service.compareFields("", "New text");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).hasSize(1);
    assertThat(segments.get(0).getType()).isEqualTo(DiffSegmentType.INSERT);
    assertThat(segments.get(0).getText()).isEqualTo("New text");
  }

  @Test
  void shouldHandleNonEmptyToEmpty() {
    FieldChangeDto result = service.compareFields("Old text", "");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).hasSize(1);
    assertThat(segments.get(0).getType()).isEqualTo(DiffSegmentType.DELETE);
    assertThat(segments.get(0).getText()).isEqualTo("Old text");
  }

  @Test
  void shouldHandleCompletelyDifferentTexts() {
    FieldChangeDto result = service.compareFields("Hello world", "Foo bar baz");

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).isNotEmpty();
    boolean hasDelete = segments.stream().anyMatch(s -> s.getType() == DiffSegmentType.DELETE);
    boolean hasInsert = segments.stream().anyMatch(s -> s.getType() == DiffSegmentType.INSERT);
    assertThat(hasDelete).isTrue();
    assertThat(hasInsert).isTrue();
  }

  @Test
  void shouldHandleMultipleWordsInsertedInMiddle() {
    FieldChangeDto result = service.compareFields(
        "Žák rozumí základům",
        "Žák dobře rozumí všem základům"
    );

    assertThat(result.isChanged()).isTrue();
    List<DiffSegmentDto> segments = result.getDiffSegments();
    assertThat(segments).isNotEmpty();
    assertThat(segments.stream().anyMatch(s -> s.getType() == DiffSegmentType.INSERT)).isTrue();
    assertThat(segments.stream().anyMatch(s -> s.getType() == DiffSegmentType.EQUAL)).isTrue();

    // Reconstruct target from segments (EQUAL + INSERT parts)
    String reconstructedTarget = segments.stream()
        .filter(s -> s.getType() != DiffSegmentType.DELETE)
        .map(DiffSegmentDto::getText)
        .reduce("", String::concat);
    assertThat(reconstructedTarget).isEqualTo("Žák dobře rozumí všem základům");

    // Reconstruct source from segments (EQUAL + DELETE parts)
    String reconstructedSource = segments.stream()
        .filter(s -> s.getType() != DiffSegmentType.INSERT)
        .map(DiffSegmentDto::getText)
        .reduce("", String::concat);
    assertThat(reconstructedSource).isEqualTo("Žák rozumí základům");
  }

  @Test
  void shouldPreserveSourceAndTargetValues() {
    FieldChangeDto result = service.compareFields("source text", "target text");

    assertThat(result.getSourceValue()).isEqualTo("source text");
    assertThat(result.getTargetValue()).isEqualTo("target text");
    assertThat(result.isChanged()).isTrue();
    assertThat(result.getDiffSegments()).isNotNull();
  }
}
