package com.example.eduplannerbe.controller;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import com.example.eduplannerbe.AbstractIntegrationTest;
import com.example.eduplannerbe.dto.export.BulkExportRequestDto;
import com.example.eduplannerbe.dto.export.ExportSettingsDto;
import com.example.eduplannerbe.dto.export.TitlePageSettingsDto;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.ExportFormat;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.testbuilder.SubjectPlanTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectPlanVersionTestBuilder;
import com.example.eduplannerbe.testbuilder.SubjectTestBuilder;
import com.example.eduplannerbe.testbuilder.UserTestBuilder;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ExportControllerIntegrationTest extends AbstractIntegrationTest {

  @Test
  void shouldExportSinglePdfWithDefaultSettings() {
    // Given - Create test data
    User user = mongoTemplate.save(UserTestBuilder.teacher());
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Mathematics"));
    SubjectPlan subjectPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(subject));
    SubjectPlanVersion version = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(subjectPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(version.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(new ExportSettingsDto(true, null, true, true, null))
        .build();

    // When
    byte[] responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk()
        .expectHeader().contentType("application/pdf")
        .expectBody(byte[].class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.length > 0);
  }

  @Test
  void shouldExportSinglePdfWithCustomTitlePage() {
    // Given
    User user = mongoTemplate.save(UserTestBuilder.teacher());
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Physics"));
    SubjectPlan subjectPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(subject));
    SubjectPlanVersion version = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(subjectPlan, user));

    TitlePageSettingsDto titlePageSettings = TitlePageSettingsDto.builder()
        .title("Tématické plány - Fyzika")
        .subtitle("Školní rok 2024/2025")
        .author("Mgr. Jan Novák")
        .school("Základní škola Test")
        .schoolYear("2024/2025")
        .additionalInfo("Schváleno ředitelem")
        .build();

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(version.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(new ExportSettingsDto(true, titlePageSettings, true, true, null))
        .build();

    // When
    byte[] responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk()
        .expectHeader().contentType("application/pdf")
        .expectBody(byte[].class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.length > 0);
  }

  @Test
  void shouldExportSinglePdfWithoutTitlePage() {
    // Given
    User user = mongoTemplate.save(UserTestBuilder.teacher());
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Chemistry"));
    SubjectPlan subjectPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(subject));
    SubjectPlanVersion version = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(subjectPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(version.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(new ExportSettingsDto(false, null, false, false, null))
        .build();

    // When
    byte[] responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk()
        .expectHeader().contentType("application/pdf")
        .expectBody(byte[].class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.length > 0);
  }

  @Test
  void shouldExportMultipleVersionsAsSinglePdf() {
    // Given - Create multiple versions
    User user = mongoTemplate.save(UserTestBuilder.teacher());
    Subject mathSubject = mongoTemplate.save(SubjectTestBuilder.minimal("Mathematics"));
    Subject physicsSubject = mongoTemplate.save(SubjectTestBuilder.minimal("Physics"));

    SubjectPlan mathPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(mathSubject));
    SubjectPlan physicsPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(physicsSubject));

    SubjectPlanVersion mathVersion = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(mathPlan, user));
    SubjectPlanVersion physicsVersion = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(physicsPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(mathVersion.getId(), physicsVersion.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(new ExportSettingsDto(true, null, true, true, null))
        .build();

    // When
    byte[] responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk()
        .expectHeader().contentType("application/pdf")
        .expectBody(byte[].class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.length > 0);
  }

  @Test
  void shouldExportAsZipArchive() throws Exception {
    // Given - Create multiple versions
    User user = mongoTemplate.save(UserTestBuilder.teacher());
    Subject mathSubject = mongoTemplate.save(SubjectTestBuilder.minimal("Mathematics"));
    Subject physicsSubject = mongoTemplate.save(SubjectTestBuilder.minimal("Physics"));

    SubjectPlan mathPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(mathSubject));
    SubjectPlan physicsPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(physicsSubject));

    SubjectPlanVersion mathVersion = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(mathPlan, user));
    SubjectPlanVersion physicsVersion = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(physicsPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(mathVersion.getId(), physicsVersion.getId()))
        .exportFormat(ExportFormat.ZIP_ARCHIVE)
        .exportSettings(new ExportSettingsDto(true, null, true, true, null))
        .build();

    // When
    byte[] responseBody = webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk()
        .expectHeader().contentType("application/zip")
        .expectBody(byte[].class)
        .returnResult()
        .getResponseBody();

    // Then
    Assertions.assertNotNull(responseBody);
    Assertions.assertTrue(responseBody.length > 0);

    // Verify ZIP structure
    try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(responseBody))) {
      int entryCount = 0;
      while (zis.getNextEntry() != null) {
        entryCount++;
        zis.closeEntry();
      }
      Assertions.assertEquals(2, entryCount, "ZIP should contain 2 PDF files");
    }
  }

  @Test
  void shouldReturnBadRequestWhenSubjectPlanVersionIdsEmpty() {
    // Given
    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of())
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(null)
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isBadRequest();
  }

  @Test
  void shouldReturnNotFoundWhenSubjectPlanVersionDoesNotExist() {
    // Given
    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of("nonexistent-id"))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(null)
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.TEACHER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isNotFound();
  }

  @Test
  void shouldAllowAdminToExport() {
    // Given
    User user = mongoTemplate.save(UserTestBuilder.admin());
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("Biology"));
    SubjectPlan subjectPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(subject));
    SubjectPlanVersion version = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(subjectPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(version.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(null)
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.ADMIN)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk();
  }

  @Test
  void shouldAllowHeadmasterToExport() {
    // Given
    User user = mongoTemplate.save(UserTestBuilder.headmaster());
    Subject subject = mongoTemplate.save(SubjectTestBuilder.minimal("History"));
    SubjectPlan subjectPlan = mongoTemplate.save(
        SubjectPlanTestBuilder.minimal(subject));
    SubjectPlanVersion version = mongoTemplate.save(
        SubjectPlanVersionTestBuilder.approved(subjectPlan, user));

    BulkExportRequestDto request = BulkExportRequestDto.builder()
        .subjectPlanVersionIds(List.of(version.getId()))
        .exportFormat(ExportFormat.SINGLE_PDF)
        .exportSettings(null)
        .build();

    // When & Then
    webTestClient.post()
        .uri(apiConfig.getApiPrefix() + "/export/bulk")
        .header(AUTHORIZATION, getTokenWithRoles(Set.of(UserRole.HEADMASTER)))
        .bodyValue(request)
        .exchange()
        .expectStatus().isOk();
  }
}
