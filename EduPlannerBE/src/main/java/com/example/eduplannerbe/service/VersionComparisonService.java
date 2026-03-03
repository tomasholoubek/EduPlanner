package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.comparison.ComparisonSummaryDto;
import com.example.eduplannerbe.dto.comparison.DiffSegmentDto;
import com.example.eduplannerbe.dto.comparison.FieldChangeDto;
import com.example.eduplannerbe.dto.comparison.MonthlyPlanDiffDto;
import com.example.eduplannerbe.dto.comparison.TopicDiffDto;
import com.example.eduplannerbe.dto.comparison.VersionComparisonDto;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.enums.ChangeType;
import com.example.eduplannerbe.enums.DiffSegmentType;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Patch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VersionComparisonService {

  private final SubjectPlanVersionService subjectPlanVersionService;

  public VersionComparisonDto compareVersions(String sourceVersionId, String targetVersionId) {
    SubjectPlanVersion source = subjectPlanVersionService.getSubjectPlanVersionById(sourceVersionId);
    SubjectPlanVersion target = subjectPlanVersionService.getSubjectPlanVersionById(targetVersionId);

    validateSameSubjectPlan(source, target);

    Map<SchoolMonth, MonthlyPlan> sourceMonthlyPlans = indexByMonth(source.getMonthlyPlans());
    Map<SchoolMonth, MonthlyPlan> targetMonthlyPlans = indexByMonth(target.getMonthlyPlans());

    EnumSet<SchoolMonth> allMonths = EnumSet.noneOf(SchoolMonth.class);
    allMonths.addAll(sourceMonthlyPlans.keySet());
    allMonths.addAll(targetMonthlyPlans.keySet());

    List<MonthlyPlanDiffDto> monthlyPlanDiffs = new ArrayList<>();
    int topicsAdded = 0;
    int topicsRemoved = 0;
    int topicsModified = 0;

    for (SchoolMonth month : SchoolMonth.values()) {
      if (!allMonths.contains(month)) {
        continue;
      }

      MonthlyPlan sourcePlan = sourceMonthlyPlans.get(month);
      MonthlyPlan targetPlan = targetMonthlyPlans.get(month);

      FieldChangeDto descriptionDiff = compareFields(
          Objects.nonNull(sourcePlan) ? sourcePlan.getDescription() : null,
          Objects.nonNull(targetPlan) ? targetPlan.getDescription() : null
      );

      FieldChangeDto outcomeDiff = compareFields(
          Objects.nonNull(sourcePlan) ? sourcePlan.getOutcome() : null,
          Objects.nonNull(targetPlan) ? targetPlan.getOutcome() : null
      );

      List<TopicDiffDto> topicDiffs = compareTopics(
          Objects.nonNull(sourcePlan) ? sourcePlan.getTopics() : Collections.emptyList(),
          Objects.nonNull(targetPlan) ? targetPlan.getTopics() : Collections.emptyList()
      );

      boolean hasChanges = descriptionDiff.isChanged() || outcomeDiff.isChanged()
          || topicDiffs.stream().anyMatch(t -> t.getChangeType() != ChangeType.UNCHANGED);

      for (TopicDiffDto topicDiff : topicDiffs) {
        switch (topicDiff.getChangeType()) {
          case ADDED -> topicsAdded++;
          case REMOVED -> topicsRemoved++;
          case MODIFIED -> topicsModified++;
          case UNCHANGED -> {}
        }
      }

      monthlyPlanDiffs.add(MonthlyPlanDiffDto.builder()
          .month(month)
          .description(descriptionDiff)
          .outcome(outcomeDiff)
          .topicDiffs(topicDiffs)
          .hasChanges(hasChanges)
          .build());
    }

    ComparisonSummaryDto summary = ComparisonSummaryDto.builder()
        .topicsAdded(topicsAdded)
        .topicsRemoved(topicsRemoved)
        .topicsModified(topicsModified)
        .build();

    return VersionComparisonDto.builder()
        .sourceVersionId(source.getId())
        .sourceVersionLabel(source.getLabel())
        .sourceVersionStatus(source.getStatus())
        .targetVersionId(target.getId())
        .targetVersionLabel(target.getLabel())
        .targetVersionStatus(target.getStatus())
        .subjectPlanId(source.getSubjectPlan().getId())
        .monthlyPlanDiffs(monthlyPlanDiffs)
        .summary(summary)
        .build();
  }

  private void validateSameSubjectPlan(SubjectPlanVersion source, SubjectPlanVersion target) {
    if (!source.getSubjectPlan().getId().equals(target.getSubjectPlan().getId())) {
      throw new EduPlannerException(
          HttpStatus.BAD_REQUEST,
          EduPlannerErrorKey.VERSIONS_NOT_SAME_PLAN,
          "Both versions must belong to the same subject plan"
      );
    }
  }

  private Map<SchoolMonth, MonthlyPlan> indexByMonth(List<MonthlyPlan> monthlyPlans) {
    if (Objects.isNull(monthlyPlans)) {
      return Collections.emptyMap();
    }
    return monthlyPlans.stream()
        .collect(Collectors.toMap(
            MonthlyPlan::getMonth,
            Function.identity(),
            (a, b) -> a,
            LinkedHashMap::new
        ));
  }

  FieldChangeDto compareFields(String sourceValue, String targetValue) {
    boolean changed = !Objects.equals(sourceValue, targetValue);
    List<DiffSegmentDto> diffSegments = changed ? generateDiffSegments(sourceValue, targetValue) : null;
    return FieldChangeDto.builder()
        .changed(changed)
        .sourceValue(sourceValue)
        .targetValue(targetValue)
        .diffSegments(diffSegments)
        .build();
  }

  private List<DiffSegmentDto> generateDiffSegments(String sourceValue, String targetValue) {
    String safeSource = Objects.nonNull(sourceValue) ? sourceValue : "";
    String safeTarget = Objects.nonNull(targetValue) ? targetValue : "";

    List<String> sourceWords = tokenize(safeSource);
    List<String> targetWords = tokenize(safeTarget);

    Patch<String> patch = DiffUtils.diff(sourceWords, targetWords);
    List<DiffSegmentDto> segments = new ArrayList<>();

    int sourcePos = 0;
    for (AbstractDelta<String> delta : patch.getDeltas()) {
      int equalEnd = delta.getSource().getPosition();
      if (equalEnd > sourcePos) {
        segments.add(DiffSegmentDto.builder()
            .type(DiffSegmentType.EQUAL)
            .text(String.join("", sourceWords.subList(sourcePos, equalEnd)))
            .build());
      }

      if (!delta.getSource().getLines().isEmpty()) {
        segments.add(DiffSegmentDto.builder()
            .type(DiffSegmentType.DELETE)
            .text(String.join("", delta.getSource().getLines()))
            .build());
      }

      if (!delta.getTarget().getLines().isEmpty()) {
        segments.add(DiffSegmentDto.builder()
            .type(DiffSegmentType.INSERT)
            .text(String.join("", delta.getTarget().getLines()))
            .build());
      }

      sourcePos = delta.getSource().getPosition() + delta.getSource().size();
    }

    if (sourcePos < sourceWords.size()) {
      segments.add(DiffSegmentDto.builder()
          .type(DiffSegmentType.EQUAL)
          .text(String.join("", sourceWords.subList(sourcePos, sourceWords.size())))
          .build());
    }

    return segments;
  }

  private List<String> tokenize(String text) {
    if (text.isEmpty()) {
      return Collections.emptyList();
    }
    // Split into tokens preserving whitespace as separate tokens
    return Arrays.asList(text.split("(?<=\\s)|(?=\\s)"));
  }

  private List<TopicDiffDto> compareTopics(List<Topic> sourceTopics, List<Topic> targetTopics) {
    List<Topic> safeSource = Objects.nonNull(sourceTopics) ? sourceTopics : Collections.emptyList();
    List<Topic> safeTarget = Objects.nonNull(targetTopics) ? targetTopics : Collections.emptyList();

    Map<String, Topic> sourceByTitle = safeSource.stream()
        .collect(Collectors.toMap(
            Topic::getTitle,
            Function.identity(),
            (a, b) -> a,
            LinkedHashMap::new
        ));

    Map<String, Topic> targetByTitle = safeTarget.stream()
        .collect(Collectors.toMap(
            Topic::getTitle,
            Function.identity(),
            (a, b) -> a,
            LinkedHashMap::new
        ));

    List<TopicDiffDto> diffs = new ArrayList<>();

    // Process source topics (UNCHANGED, MODIFIED, REMOVED)
    for (Map.Entry<String, Topic> entry : sourceByTitle.entrySet()) {
      String title = entry.getKey();
      Topic sourceTopic = entry.getValue();
      Topic targetTopic = targetByTitle.get(title);

      if (Objects.isNull(targetTopic)) {
        diffs.add(TopicDiffDto.builder()
            .changeType(ChangeType.REMOVED)
            .title(title)
            .sourceEstimatedLessons(sourceTopic.getEstimatedLessons())
            .targetEstimatedLessons(null)
            .build());
      } else if (!Objects.equals(sourceTopic.getEstimatedLessons(), targetTopic.getEstimatedLessons())) {
        diffs.add(TopicDiffDto.builder()
            .changeType(ChangeType.MODIFIED)
            .title(title)
            .sourceEstimatedLessons(sourceTopic.getEstimatedLessons())
            .targetEstimatedLessons(targetTopic.getEstimatedLessons())
            .build());
      } else {
        diffs.add(TopicDiffDto.builder()
            .changeType(ChangeType.UNCHANGED)
            .title(title)
            .sourceEstimatedLessons(sourceTopic.getEstimatedLessons())
            .targetEstimatedLessons(targetTopic.getEstimatedLessons())
            .build());
      }
    }

    // Process added topics (only in target)
    for (Map.Entry<String, Topic> entry : targetByTitle.entrySet()) {
      if (!sourceByTitle.containsKey(entry.getKey())) {
        diffs.add(TopicDiffDto.builder()
            .changeType(ChangeType.ADDED)
            .title(entry.getKey())
            .sourceEstimatedLessons(null)
            .targetEstimatedLessons(entry.getValue().getEstimatedLessons())
            .build());
      }
    }

    return diffs;
  }
}
