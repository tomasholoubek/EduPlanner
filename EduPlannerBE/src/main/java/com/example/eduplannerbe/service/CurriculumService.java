package com.example.eduplannerbe.service;

import com.example.eduplannerbe.dto.curriculum.CurriculumCompletionDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumEntryDto;
import com.example.eduplannerbe.dto.curriculum.CurriculumStatusEntryDto;
import com.example.eduplannerbe.entity.Curriculum;
import com.example.eduplannerbe.entity.CurriculumEntry;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.enums.CurriculumEntryStatus;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.exception.EduPlannerErrorKey;
import com.example.eduplannerbe.exception.EduPlannerException;
import com.example.eduplannerbe.repository.CurriculumRepository;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.repository.SubjectRepository;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurriculumService {

  private final CurriculumRepository curriculumRepository;
  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;
  private final SubjectRepository subjectRepository;

  public Optional<Curriculum> getCurriculumByYear(Integer schoolYear) {
    return curriculumRepository.findBySchoolYear(schoolYear);
  }

  public Curriculum upsertCurriculum(Integer schoolYear, List<CurriculumEntryDto> entries) {
    List<CurriculumEntry> curriculumEntries = entries.stream()
        .map(dto -> CurriculumEntry.builder()
            .subjectId(dto.getSubjectId())
            .grade(dto.getGrade())
            .build())
        .toList();

    Optional<Curriculum> existing = curriculumRepository.findBySchoolYear(schoolYear);
    if (existing.isPresent()) {
      Curriculum curriculum = existing.get();
      curriculum.setEntries(curriculumEntries);
      return curriculumRepository.save(curriculum);
    }

    Curriculum curriculum = Curriculum.builder()
        .schoolYear(schoolYear)
        .entries(curriculumEntries)
        .build();
    return curriculumRepository.save(curriculum);
  }

  public CurriculumCompletionDto getCompletionStatus(Integer schoolYear) {
    Optional<Curriculum> curriculumOpt = curriculumRepository.findBySchoolYear(schoolYear);
    if (curriculumOpt.isEmpty()) {
      return CurriculumCompletionDto.builder()
          .schoolYear(schoolYear)
          .allApproved(false)
          .entries(Collections.emptyList())
          .build();
    }

    Curriculum curriculum = curriculumOpt.get();
    List<CurriculumStatusEntryDto> statusEntries = curriculum.getEntries().stream()
        .filter(entry -> subjectRepository.existsById(entry.getSubjectId()))
        .map(entry -> buildStatusEntry(entry, schoolYear))
        .toList();

    boolean allApproved = !statusEntries.isEmpty() && statusEntries.stream()
        .allMatch(e -> e.getStatus() == CurriculumEntryStatus.APPROVED);

    return CurriculumCompletionDto.builder()
        .schoolYear(schoolYear)
        .allApproved(allApproved)
        .entries(statusEntries)
        .build();
  }

  private CurriculumStatusEntryDto buildStatusEntry(CurriculumEntry entry, Integer schoolYear) {
    String subjectName = subjectRepository.findById(entry.getSubjectId())
        .map(Subject::getName)
        .orElse(null);

    Optional<SubjectPlan> planOpt = subjectPlanRepository.findBySubjectIdAndSchoolYearAndGrade(
        entry.getSubjectId(), schoolYear, entry.getGrade());

    if (planOpt.isEmpty()) {
      return CurriculumStatusEntryDto.builder()
          .subjectId(entry.getSubjectId())
          .subjectName(subjectName)
          .grade(entry.getGrade())
          .status(CurriculumEntryStatus.NO_PLAN)
          .approvedVersionId(null)
          .build();
    }

    SubjectPlan plan = planOpt.get();
    Optional<SubjectPlanVersion> approvedVersion = subjectPlanVersionRepository
        .findBySubjectPlanId(plan.getId()).stream()
        .filter(v -> v.getStatus() == Status.APPROVED)
        .findFirst();

    if (approvedVersion.isPresent()) {
      return CurriculumStatusEntryDto.builder()
          .subjectId(entry.getSubjectId())
          .subjectName(subjectName)
          .grade(entry.getGrade())
          .status(CurriculumEntryStatus.APPROVED)
          .approvedVersionId(approvedVersion.get().getId())
          .build();
    }

    return CurriculumStatusEntryDto.builder()
        .subjectId(entry.getSubjectId())
        .subjectName(subjectName)
        .grade(entry.getGrade())
        .status(CurriculumEntryStatus.NO_APPROVED_VERSION)
        .approvedVersionId(null)
        .build();
  }

  public void validateEntryInCurriculum(String subjectId, Integer schoolYear, Grade grade) {
    Optional<Curriculum> curriculumOpt = curriculumRepository.findBySchoolYear(schoolYear);
    if (curriculumOpt.isEmpty()) {
      throw new EduPlannerException(HttpStatus.FORBIDDEN, EduPlannerErrorKey.CURRICULUM_NOT_FOUND,
          "No curriculum found for school year " + schoolYear);
    }

    Curriculum curriculum = curriculumOpt.get();
    boolean entryExists = curriculum.getEntries().stream()
        .anyMatch(e -> e.getSubjectId().equals(subjectId) && e.getGrade() == grade);

    if (!entryExists) {
      throw new EduPlannerException(HttpStatus.FORBIDDEN,
          EduPlannerErrorKey.CURRICULUM_ENTRY_NOT_FOUND,
          "No curriculum entry found for subject " + subjectId + " and grade " + grade);
    }
  }
}
