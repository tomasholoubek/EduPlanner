package com.example.eduplannerbe;

import com.example.eduplannerbe.entity.Curriculum;
import com.example.eduplannerbe.entity.CurriculumEntry;
import com.example.eduplannerbe.entity.ExportConfig;
import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.TitlePageSettings;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.PageOrientation;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.CurriculumRepository;
import com.example.eduplannerbe.repository.ExportConfigRepository;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader {

  private final UserRepository userRepository;
  private final SubjectRepository subjectRepository;
  private final SubjectPlanRepository subjectPlanRepository;
  private final SubjectPlanVersionRepository subjectPlanVersionRepository;
  private final ExportConfigRepository exportConfigRepository;
  private final CurriculumRepository curriculumRepository;
  private final PasswordEncoder passwordEncoder;

  @PostConstruct
  public void init() {
    userRepository.deleteAll();
    subjectRepository.deleteAll();
    subjectPlanRepository.deleteAll();
    subjectPlanVersionRepository.deleteAll();
    exportConfigRepository.deleteAll();
    curriculumRepository.deleteAll();

    Subject subject1 = subjectRepository.save(Subject.builder()
        .name("Český jazyk")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    Subject subject2 = subjectRepository.save(Subject.builder()
        .name("Dějepis")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    Subject subject3 = subjectRepository.save(Subject.builder()
        .name("Zeměpis")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    Subject subject4 = subjectRepository.save(Subject.builder()
        .name("Tělocvik")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    Subject subject5 = subjectRepository.save(Subject.builder()
        .name("Biologie")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    Subject subject6 = subjectRepository.save(Subject.builder()
        .name("Matematika")
        .grades(List.of(Grade.FIRST, Grade.SECOND, Grade.THIRD, Grade.FOURTH))
        .build());

    User user1 = userRepository.save(User.builder()
        .id("testUser1")
        .username("admin")
        .password(passwordEncoder.encode("password"))
        .email("admin@example.com")
        .roles(Set.of(UserRole.ADMIN))
        .name("Ing. Jan Novák")
        .isActive(true)
        .build());

    User user2 = userRepository.save(User.builder()
        .id("testUser2")
        .username("headmaster")
        .password(passwordEncoder.encode("password"))
        .email("headmaster@example.com")
        .roles(Set.of(UserRole.HEADMASTER))
        .name("Mgr. Marie Horáková")
        .isActive(true)
        .build());

    User user3 = userRepository.save(User.builder()
        .id("testUser3")
        .username("teacher")
        .password(passwordEncoder.encode("password"))
        .email("teacher@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .name("Mgr. Petra Svobodová")
        .subjectIds(List.of(subject1.getId(), subject2.getId()))
        .isActive(true)
        .build());

    userRepository.save(User.builder()
        .id("testUser4")
        .username("teacher2")
        .password(passwordEncoder.encode("password"))
        .email("teacher2@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .name("Mgr. Tomáš Dvořák")
        .subjectIds(List.of(subject3.getId(), subject6.getId()))
        .isActive(true)
        .build());

    userRepository.save(User.builder()
        .id("testUser5")
        .username("teacher3")
        .password(passwordEncoder.encode("password"))
        .email("teacher3@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .name("Mgr. Lenka Procházková")
        .subjectIds(List.of(subject5.getId()))
        .isActive(true)
        .build());

    userRepository.save(User.builder()
        .id("testUser6")
        .username("teacher4")
        .password(passwordEncoder.encode("password"))
        .email("teacher4@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .name("Ing. Martin Krejčí")
        .subjectIds(List.of(subject4.getId()))
        .isActive(true)
        .build());

    // === Dějepis - existing plan with 1 version ===
    SubjectPlan dejepisPlan = subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlan1")
        .subject(subject2)
        .schoolYear(2026)
        .grade(Grade.FIRST)
        .build());

    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("version1")
        .label("Skoro hotová verze")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createDejepisMonthlyPlans())
        .subjectPlan(dejepisPlan)
        .createdAt(LocalDateTime.now())
        .createdBy(user3)
        .build());

    // === Český jazyk - 3 versions ===
    SubjectPlan ceskyJazykPlan = subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlanCJ")
        .subject(subject1)
        .schoolYear(2026)
        .grade(Grade.FIRST)
        .build());

    createCeskyJazykVersions(ceskyJazykPlan, user3, user2);

    // === Matematika - 3 versions ===
    SubjectPlan matematikaPlan = subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlanMAT")
        .subject(subject6)
        .schoolYear(2026)
        .grade(Grade.SECOND)
        .build());

    createMatematikaVersions(matematikaPlan, user3, user2);

    // === Biologie - 3 versions ===
    SubjectPlan biologiePlan = subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlanBIO")
        .subject(subject5)
        .schoolYear(2026)
        .grade(Grade.FIRST)
        .build());

    createBiologieVersions(biologiePlan, user3, user2);

    // Zeměpis – 1 plán pro rok 2026
    subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlanZEM")
        .subject(subject3)
        .schoolYear(2026)
        .grade(Grade.SECOND)
        .build());

    // Tělocvik – 1 plán pro rok 2026
    subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlanTEL")
        .subject(subject4)
        .schoolYear(2026)
        .grade(Grade.THIRD)
        .build());

    // === Export config s ukázkovým úvodem ===
    exportConfigRepository.save(ExportConfig.builder()
        .includeTitlePage(true)
        .includePageNumbers(true)
        .pageOrientation(PageOrientation.LANDSCAPE)
        .titlePageSettings(TitlePageSettings.builder()
            .title("Tématické plány")
            .subtitle("Školní rok 2025/2026")
            .author("Mgr. Marie Horáková")
            .school("Gymnázium Jana Nerudy")
            .schoolYear("2025/2026")
            .build())
        .introductionContent(
            "\\vspace*{2cm}\n\n"
            + "\\begin{center}\n"
            + "  {\\Large\\textbf{Gymnázium Jana Nerudy}}\\\\[0.4cm]\n"
            + "  {\\normalsize Školní rok 2025/2026}\\\\[1.2cm]\n"
            + "  \\rule{\\linewidth}{1pt}\\\\[1cm]\n"
            + "  {\\Huge\\textbf{Úvod}}\\\\[1cm]\n"
            + "  \\rule{\\linewidth}{1pt}\\\\[1.5cm]\n"
            + "\\end{center}\n\n"
            + "\\noindent Tento dokument obsahuje souhrnné tématické plány Gymnázia Jana Nerudy "
            + "pro školní rok \\textbf{2025/2026}. Tématické plány představují základní pedagogický "
            + "dokument školy, který stanovuje rozsah a~posloupnost učiva v~jednotlivých předmětech "
            + "a~ročnících. Jsou zpracovány v~souladu s~platnými učebními osnovami, Rámcovým "
            + "vzdělávacím programem pro gymnázia (RVP G) a~Školním vzdělávacím programem.\n\n"
            + "\\vspace{0.6cm}\n\n"
            + "\\noindent Plány vycházejí z~dlouhodobé koncepce rozvoje školy a~reflektují aktuální "
            + "potřeby žáků i~požadavky přijímacích zkoušek na vysoké školy. Při jejich tvorbě byl "
            + "kladen důraz na mezipředmětové vztahy, rozvoj klíčových kompetencí a~propojení "
            + "teoretických znalostí s~praktickými dovednostmi.\n\n"
            + "\\vspace{0.6cm}\n\n"
            + "\\noindent Dokument je uspořádán abecedně podle předmětů. Každý tématický plán "
            + "obsahuje rozložení učiva po~měsících včetně hodinové dotace, stručného popisu "
            + "obsahu probíraného učiva a~očekávaných vzdělávacích výstupů. Výstupy jsou "
            + "formulovány tak, aby byly měřitelné a~ověřitelné v~rámci průběžného i~závěrečného "
            + "hodnocení žáků.\n\n"
            + "\\vspace{0.6cm}\n\n"
            + "\\noindent Tématické plány byly projednány na pedagogické radě dne 2.~září 2025 "
            + "a~schváleny vedením školy. Jsou závazné pro všechny vyučující příslušných předmětů "
            + "v~daném školním roce. Případné odchylky od schváleného plánu jsou vyučující povinni "
            + "zaznamenat a~zdůvodnit v~třídní knize.\n\n"
            + "\\vfill\n\n"
            + "\\begin{center}\n"
            + "  \\rule{0.5\\linewidth}{0.5pt}\\\\[0.4cm]\n"
            + "  \\textbf{Mgr. Marie Horáková}\\\\[0.1cm]\n"
            + "  ředitelka školy\\\\[0.3cm]\n"
            + "  {\\small V~Praze, září 2025}\n"
            + "\\end{center}"
        )
        .build());

    create2025Data(subject1, subject2, subject3, subject4, subject5, subject6, user3, user2);
  }

  // ==================== Český jazyk ====================

  private void createCeskyJazykVersions(SubjectPlan plan, User teacher, User headmaster) {
    // v1: Rozpracovaná verze - DRAFT (only 5 months filled, initial work)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionCJ1")
        .label("Rozpracovaný návrh")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createCeskyJazykHalfFilledPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 8, 15, 10, 0))
        .createdBy(teacher)
        .build());

    // v2: Kompletní verze - DRAFT (complete but not yet submitted)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionCJ2")
        .label("Kompletní plán")
        .status(Status.DRAFT)
        .approved(false)
        .changes("Doplněno druhé pololetí, upraveny výstupy.")
        .monthlyPlans(createCeskyJazykFullPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 9, 1, 9, 0))
        .createdBy(teacher)
        .build());

    // v3: Drobné úpravy - PENDING (submitted for approval)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionCJ3")
        .label("Úpravy pro 2. pololetí")
        .status(Status.PENDING)
        .approved(false)
        .changes("Přesunuty některé tematické celky, upraven počet hodin u slohových prací.")
        .monthlyPlans(createCeskyJazykAdjustedPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2026, 1, 10, 8, 0))
        .createdBy(teacher)
        .build());
  }

  private List<MonthlyPlan> createCeskyJazykHalfFilledPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Opakování učiva z předchozího ročníku, úvod do mluvnice.")
        .outcome("Žáci si zopakují základní gramatická pravidla a připraví se na nové učivo.")
        .topics(List.of(
            Topic.builder().title("Opakování pravopisu").estimatedLessons(4).build(),
            Topic.builder().title("Slovní druhy – opakování").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Podstatná jména – skloňování, vzory.")
        .outcome("Žáci zvládnou správné skloňování podstatných jmen podle vzorů.")
        .topics(List.of(
            Topic.builder().title("Podstatná jména – rody a vzory").estimatedLessons(5).build(),
            Topic.builder().title("Skloňování podstatných jmen").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Přídavná jména a zájmena.")
        .outcome("Žáci rozlišují druhy přídavných jmen a správně používají zájmena.")
        .topics(List.of(
            Topic.builder().title("Přídavná jména – druhy a stupňování").estimatedLessons(5)
                .build(),
            Topic.builder().title("Zájmena – druhy a skloňování").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Slovesa – časování, slovesné tvary.")
        .outcome("Žáci správně určují a tvoří slovesné tvary.")
        .topics(List.of(
            Topic.builder().title("Slovesa – čas, osoba, číslo").estimatedLessons(5).build(),
            Topic.builder().title("Časování sloves").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Větná skladba – podmět a přísudek.")
        .outcome("Žáci určují základní větné členy ve větě.")
        .topics(List.of(
            Topic.builder().title("Podmět a přísudek").estimatedLessons(5).build(),
            Topic.builder().title("Shoda přísudku s podmětem").estimatedLessons(5).build()
        ))
        .build());
    // Months 6-10: empty (half-filled version)
    plans.add(MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MARCH)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.APRIL)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MAY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.JUNE)
        .description("").outcome("").topics(List.of()).build());
    return plans;
  }

  private List<MonthlyPlan> createCeskyJazykFullPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Opakování učiva z předchozího ročníku, úvod do mluvnice.")
        .outcome("Žáci si zopakují základní gramatická pravidla a připraví se na nové učivo.")
        .topics(List.of(
            Topic.builder().title("Opakování pravopisu").estimatedLessons(4).build(),
            Topic.builder().title("Slovní druhy – opakování").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Podstatná jména – skloňování, vzory.")
        .outcome("Žáci zvládnou správné skloňování podstatných jmen podle vzorů.")
        .topics(List.of(
            Topic.builder().title("Podstatná jména – rody a vzory").estimatedLessons(5).build(),
            Topic.builder().title("Skloňování podstatných jmen").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Přídavná jména a zájmena.")
        .outcome("Žáci rozlišují druhy přídavných jmen a správně používají zájmena.")
        .topics(List.of(
            Topic.builder().title("Přídavná jména – druhy a stupňování").estimatedLessons(5)
                .build(),
            Topic.builder().title("Zájmena – druhy a skloňování").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Slovesa – časování, slovesné tvary.")
        .outcome("Žáci správně určují a tvoří slovesné tvary.")
        .topics(List.of(
            Topic.builder().title("Slovesa – čas, osoba, číslo").estimatedLessons(5).build(),
            Topic.builder().title("Časování sloves").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Větná skladba – podmět a přísudek.")
        .outcome("Žáci určují základní větné členy ve větě.")
        .topics(List.of(
            Topic.builder().title("Podmět a přísudek").estimatedLessons(5).build(),
            Topic.builder().title("Shoda přísudku s podmětem").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.FEBRUARY)
        .description("Rozvíjející větné členy – předmět, přívlastek, příslovečné určení.")
        .outcome("Žáci správně určují rozvíjející větné členy.")
        .topics(List.of(
            Topic.builder().title("Předmět a přívlastek").estimatedLessons(5).build(),
            Topic.builder().title("Příslovečné určení").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Sloh – popis, vypravování, charakteristika.")
        .outcome("Žáci zvládnou základní slohové útvary a jejich stavbu.")
        .topics(List.of(
            Topic.builder().title("Popis osoby a předmětu").estimatedLessons(5).build(),
            Topic.builder().title("Vypravování – stavba příběhu").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.APRIL)
        .description("Literatura – poezie a próza, literární pojmy.")
        .outcome("Žáci rozlišují literární žánry a základní pojmy.")
        .topics(List.of(
            Topic.builder().title("Poezie – rým, rytmus, verš").estimatedLessons(5).build(),
            Topic.builder().title("Próza – povídka, pohádka, bajka").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Čtení s porozuměním, práce s textem.")
        .outcome("Žáci zvládnou analyzovat text a vyhledávat klíčové informace.")
        .topics(List.of(
            Topic.builder().title("Práce s uměleckým textem").estimatedLessons(5).build(),
            Topic.builder().title("Práce s naučným textem").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Závěrečné opakování a shrnutí učiva.")
        .outcome("Žáci si upevní znalosti z celého školního roku.")
        .topics(List.of(
            Topic.builder().title("Opakování mluvnice").estimatedLessons(4).build(),
            Topic.builder().title("Opakování literatury a slohu").estimatedLessons(4).build()
        ))
        .build());
    return plans;
  }

  private List<MonthlyPlan> createCeskyJazykAdjustedPlans() {
    List<MonthlyPlan> plans = createCeskyJazykFullPlans();
    // Adjust March: more lessons for writing
    plans.set(6, MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Sloh – popis, vypravování, charakteristika. Rozšířená výuka slohu.")
        .outcome("Žáci zvládnou základní slohové útvary a dokáží napsat souvislý text.")
        .topics(List.of(
            Topic.builder().title("Popis osoby a předmětu").estimatedLessons(4).build(),
            Topic.builder().title("Vypravování – stavba příběhu").estimatedLessons(4).build(),
            Topic.builder().title("Charakteristika postavy").estimatedLessons(3).build()
        ))
        .build());
    // Adjust May: add presentation skills
    plans.set(8, MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Čtení s porozuměním, práce s textem a ústní prezentace.")
        .outcome("Žáci zvládnou analyzovat text a prezentovat své poznatky.")
        .topics(List.of(
            Topic.builder().title("Práce s uměleckým textem").estimatedLessons(4).build(),
            Topic.builder().title("Práce s naučným textem").estimatedLessons(3).build(),
            Topic.builder().title("Ústní prezentace a referát").estimatedLessons(3).build()
        ))
        .build());
    return plans;
  }

  // ==================== Matematika ====================

  private void createMatematikaVersions(SubjectPlan plan, User teacher, User headmaster) {
    // v1: Rozpracovaná - DRAFT (initial half-filled version)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionMAT1")
        .label("Prvotní návrh")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createMatematikaHalfFilledPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 8, 20, 11, 0))
        .createdBy(teacher)
        .build());

    // v2: Kompletní - DRAFT (complete but not yet submitted)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionMAT2")
        .label("Kompletní plán")
        .status(Status.DRAFT)
        .approved(false)
        .changes("Doplněna geometrie, rozšířeny rovnice, přidáno druhé pololetí.")
        .monthlyPlans(createMatematikaFullPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 9, 5, 10, 0))
        .createdBy(teacher)
        .build());

    // v3: Drobné úpravy - APPROVED (final approved version)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionMAT3")
        .label("Úprava rozložení hodin")
        .status(Status.APPROVED)
        .approved(true)
        .approvalComment("Plán je vyvážený a pokrývá celé učivo. Schváleno.")
        .approvedBy(headmaster)
        .approvedAt(LocalDateTime.of(2026, 1, 20, 14, 0))
        .changes("Přerozdělen počet hodin u funkcí a statistiky, přidáno opakování před testy.")
        .monthlyPlans(createMatematikaAdjustedPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2026, 1, 15, 9, 30))
        .createdBy(teacher)
        .build());
  }

  private List<MonthlyPlan> createMatematikaHalfFilledPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Opakování z předchozího ročníku, přirozená čísla.")
        .outcome("Žáci si upevní početní operace a práci s přirozenými čísly.")
        .topics(List.of(
            Topic.builder().title("Opakování – početní operace").estimatedLessons(4).build(),
            Topic.builder().title("Přirozená čísla a jejich vlastnosti").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Zlomky – základní operace.")
        .outcome("Žáci zvládnou sčítání, odčítání, násobení a dělení zlomků.")
        .topics(List.of(
            Topic.builder().title("Zlomky – úvod a krácení").estimatedLessons(5).build(),
            Topic.builder().title("Operace se zlomky").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Desetinná čísla a procenta.")
        .outcome("Žáci převádí zlomky na desetinná čísla a počítají s procenty.")
        .topics(List.of(
            Topic.builder().title("Desetinná čísla – operace").estimatedLessons(5).build(),
            Topic.builder().title("Procenta – základní výpočty").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Celá čísla a základy algebry.")
        .outcome("Žáci pracují s celými čísly a řeší jednoduché výrazy.")
        .topics(List.of(
            Topic.builder().title("Celá čísla – operace").estimatedLessons(5).build(),
            Topic.builder().title("Algebraické výrazy – úvod").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Lineární rovnice.")
        .outcome("Žáci řeší jednoduché lineární rovnice.")
        .topics(List.of(
            Topic.builder().title("Rovnice s jednou neznámou").estimatedLessons(6).build(),
            Topic.builder().title("Slovní úlohy s rovnicemi").estimatedLessons(4).build()
        ))
        .build());
    // Months 6-10: empty
    plans.add(MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MARCH)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.APRIL)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MAY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.JUNE)
        .description("").outcome("").topics(List.of()).build());
    return plans;
  }

  private List<MonthlyPlan> createMatematikaFullPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Opakování z předchozího ročníku, přirozená čísla.")
        .outcome("Žáci si upevní početní operace a práci s přirozenými čísly.")
        .topics(List.of(
            Topic.builder().title("Opakování – početní operace").estimatedLessons(4).build(),
            Topic.builder().title("Přirozená čísla a jejich vlastnosti").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Zlomky – základní operace.")
        .outcome("Žáci zvládnou sčítání, odčítání, násobení a dělení zlomků.")
        .topics(List.of(
            Topic.builder().title("Zlomky – úvod a krácení").estimatedLessons(5).build(),
            Topic.builder().title("Operace se zlomky").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Desetinná čísla a procenta.")
        .outcome("Žáci převádí zlomky na desetinná čísla a počítají s procenty.")
        .topics(List.of(
            Topic.builder().title("Desetinná čísla – operace").estimatedLessons(5).build(),
            Topic.builder().title("Procenta – základní výpočty").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Celá čísla a základy algebry.")
        .outcome("Žáci pracují s celými čísly a řeší jednoduché výrazy.")
        .topics(List.of(
            Topic.builder().title("Celá čísla – operace").estimatedLessons(5).build(),
            Topic.builder().title("Algebraické výrazy – úvod").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Lineární rovnice.")
        .outcome("Žáci řeší jednoduché lineární rovnice.")
        .topics(List.of(
            Topic.builder().title("Rovnice s jednou neznámou").estimatedLessons(6).build(),
            Topic.builder().title("Slovní úlohy s rovnicemi").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.FEBRUARY)
        .description("Poměr, přímá a nepřímá úměrnost.")
        .outcome("Žáci rozumí pojmu poměr a řeší úlohy na úměrnost.")
        .topics(List.of(
            Topic.builder().title("Poměr a měřítko").estimatedLessons(5).build(),
            Topic.builder().title("Přímá a nepřímá úměrnost").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Geometrie – základní útvary, obvody a obsahy.")
        .outcome("Žáci vypočítají obvod a obsah základních rovinných útvarů.")
        .topics(List.of(
            Topic.builder().title("Trojúhelník – vlastnosti a obvod").estimatedLessons(5).build(),
            Topic.builder().title("Čtyřúhelníky – obsah a obvod").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.APRIL)
        .description("Geometrie – kružnice, kruh, objemy těles.")
        .outcome("Žáci počítají obvod kružnice, obsah kruhu a objemy jednoduchých těles.")
        .topics(List.of(
            Topic.builder().title("Kružnice a kruh").estimatedLessons(5).build(),
            Topic.builder().title("Objemy a povrchy těles").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Funkce – lineární funkce a grafy.")
        .outcome("Žáci sestrojí graf lineární funkce a interpretují jej.")
        .topics(List.of(
            Topic.builder().title("Pojem funkce a graf").estimatedLessons(5).build(),
            Topic.builder().title("Lineární funkce").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Statistika, opakování a závěrečné shrnutí.")
        .outcome("Žáci si upevní učivo celého ročníku a zvládnou základy statistiky.")
        .topics(List.of(
            Topic.builder().title("Základy statistiky – průměr, medián").estimatedLessons(4)
                .build(),
            Topic.builder().title("Závěrečné opakování").estimatedLessons(4).build()
        ))
        .build());
    return plans;
  }

  private List<MonthlyPlan> createMatematikaAdjustedPlans() {
    List<MonthlyPlan> plans = createMatematikaFullPlans();
    // Adjust May: redistribute lessons for functions
    plans.set(8, MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Funkce – lineární funkce, grafy a opakování před testem.")
        .outcome("Žáci sestrojí graf lineární funkce a zopakují klíčové učivo.")
        .topics(List.of(
            Topic.builder().title("Pojem funkce a graf").estimatedLessons(4).build(),
            Topic.builder().title("Lineární funkce").estimatedLessons(4).build(),
            Topic.builder().title("Opakování před testem").estimatedLessons(2).build()
        ))
        .build());
    // Adjust June: more focus on statistics
    plans.set(9, MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Statistika a pravděpodobnost, závěrečné shrnutí.")
        .outcome("Žáci zvládnou základy statistiky a pravděpodobnosti.")
        .topics(List.of(
            Topic.builder().title("Základy statistiky – průměr, medián, modus").estimatedLessons(4)
                .build(),
            Topic.builder().title("Úvod do pravděpodobnosti").estimatedLessons(3).build(),
            Topic.builder().title("Závěrečné opakování").estimatedLessons(3).build()
        ))
        .build());
    return plans;
  }

  // ==================== Biologie ====================

  private void createBiologieVersions(SubjectPlan plan, User teacher, User headmaster) {
    // v1: Rozpracovaná - DRAFT (initial half-filled version)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionBIO1")
        .label("Základní osnova")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(createBiologieHalfFilledPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 8, 18, 14, 0))
        .createdBy(teacher)
        .build());

    // v2: Kompletní - DRAFT (complete but not yet submitted)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionBIO2")
        .label("Kompletní plán")
        .status(Status.DRAFT)
        .approved(false)
        .changes("Přidána ekologie, rozšířeno o lidské tělo, doplněno druhé pololetí.")
        .monthlyPlans(createBiologieFullPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2025, 9, 3, 13, 0))
        .createdBy(teacher)
        .build());

    // v3: Drobné úpravy - PENDING (submitted for approval)
    subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
        .id("versionBIO3")
        .label("Aktualizace pro druhé pololetí")
        .status(Status.PENDING)
        .approved(false)
        .changes("Přidány laboratorní práce k botanice, upraveno rozložení ekologie.")
        .monthlyPlans(createBiologieAdjustedPlans())
        .subjectPlan(plan)
        .createdAt(LocalDateTime.of(2026, 1, 12, 10, 0))
        .createdBy(teacher)
        .build());
  }

  private List<MonthlyPlan> createBiologieHalfFilledPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Úvod do biologie, charakteristika živých organismů.")
        .outcome("Žáci pochopí základní znaky živých organismů a metody biologie.")
        .topics(List.of(
            Topic.builder().title("Co je biologie – úvod").estimatedLessons(3).build(),
            Topic.builder().title("Znaky živých organismů").estimatedLessons(3).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Buňka – stavba a funkce.")
        .outcome("Žáci popíší stavbu buňky a rozlišují rostlinnou a živočišnou buňku.")
        .topics(List.of(
            Topic.builder().title("Stavba buňky").estimatedLessons(4).build(),
            Topic.builder().title("Rostlinná vs. živočišná buňka").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Mikroorganismy – bakterie, viry, houby.")
        .outcome("Žáci rozlišují základní skupiny mikroorganismů a jejich význam.")
        .topics(List.of(
            Topic.builder().title("Bakterie a viry").estimatedLessons(4).build(),
            Topic.builder().title("Houby – stavba a význam").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Rostliny – stavba a rozdělení.")
        .outcome("Žáci popíší stavbu rostlinného těla a rozliší hlavní skupiny rostlin.")
        .topics(List.of(
            Topic.builder().title("Stavba rostliny – kořen, stonek, list").estimatedLessons(4)
                .build(),
            Topic.builder().title("Rozdělení rostlin").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Rostliny – rozmnožování a fotosyntéza.")
        .outcome("Žáci vysvětlí proces fotosyntézy a způsoby rozmnožování rostlin.")
        .topics(List.of(
            Topic.builder().title("Fotosyntéza").estimatedLessons(4).build(),
            Topic.builder().title("Rozmnožování rostlin").estimatedLessons(4).build()
        ))
        .build());
    // Months 6-10: empty
    plans.add(MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MARCH)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.APRIL)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.MAY)
        .description("").outcome("").topics(List.of()).build());
    plans.add(MonthlyPlan.builder().month(SchoolMonth.JUNE)
        .description("").outcome("").topics(List.of()).build());
    return plans;
  }

  private List<MonthlyPlan> createBiologieFullPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Úvod do biologie, charakteristika živých organismů.")
        .outcome("Žáci pochopí základní znaky živých organismů a metody biologie.")
        .topics(List.of(
            Topic.builder().title("Co je biologie – úvod").estimatedLessons(3).build(),
            Topic.builder().title("Znaky živých organismů").estimatedLessons(3).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Buňka – stavba a funkce.")
        .outcome("Žáci popíší stavbu buňky a rozlišují rostlinnou a živočišnou buňku.")
        .topics(List.of(
            Topic.builder().title("Stavba buňky").estimatedLessons(4).build(),
            Topic.builder().title("Rostlinná vs. živočišná buňka").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Mikroorganismy – bakterie, viry, houby.")
        .outcome("Žáci rozlišují základní skupiny mikroorganismů a jejich význam.")
        .topics(List.of(
            Topic.builder().title("Bakterie a viry").estimatedLessons(4).build(),
            Topic.builder().title("Houby – stavba a význam").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Rostliny – stavba a rozdělení.")
        .outcome("Žáci popíší stavbu rostlinného těla a rozliší hlavní skupiny rostlin.")
        .topics(List.of(
            Topic.builder().title("Stavba rostliny – kořen, stonek, list").estimatedLessons(4)
                .build(),
            Topic.builder().title("Rozdělení rostlin").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Rostliny – rozmnožování a fotosyntéza.")
        .outcome("Žáci vysvětlí proces fotosyntézy a způsoby rozmnožování rostlin.")
        .topics(List.of(
            Topic.builder().title("Fotosyntéza").estimatedLessons(4).build(),
            Topic.builder().title("Rozmnožování rostlin").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.FEBRUARY)
        .description("Bezobratlí živočichové.")
        .outcome("Žáci rozlišují hlavní skupiny bezobratlých a jejich stavbu těla.")
        .topics(List.of(
            Topic.builder().title("Ploštěnci, hlísti, kroužkovci").estimatedLessons(4).build(),
            Topic.builder().title("Měkkýši a členovci").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Obratlovci – ryby, obojživelníci, plazi.")
        .outcome("Žáci popíší stavbu těla a životní prostředí nižších obratlovců.")
        .topics(List.of(
            Topic.builder().title("Ryby a obojživelníci").estimatedLessons(4).build(),
            Topic.builder().title("Plazi – stavba a zástupci").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.APRIL)
        .description("Obratlovci – ptáci a savci.")
        .outcome("Žáci charakterizují ptáky a savce, popíší přizpůsobení prostředí.")
        .topics(List.of(
            Topic.builder().title("Ptáci – stavba a chování").estimatedLessons(4).build(),
            Topic.builder().title("Savci – řády a zástupci").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Ekologie – ekosystémy a potravní řetězce.")
        .outcome("Žáci pochopí vztahy v ekosystémech a význam biodiverzity.")
        .topics(List.of(
            Topic.builder().title("Ekosystémy a biotopy").estimatedLessons(4).build(),
            Topic.builder().title("Potravní řetězce a sítě").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Ochrana přírody, závěrečné opakování.")
        .outcome("Žáci si uvědomí význam ochrany přírody a upevní učivo celého roku.")
        .topics(List.of(
            Topic.builder().title("Ochrana přírody a životního prostředí").estimatedLessons(3)
                .build(),
            Topic.builder().title("Závěrečné opakování").estimatedLessons(3).build()
        ))
        .build());
    return plans;
  }

  private List<MonthlyPlan> createBiologieAdjustedPlans() {
    List<MonthlyPlan> plans = createBiologieFullPlans();
    // Adjust January: add lab work
    plans.set(4, MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Rostliny – rozmnožování, fotosyntéza a laboratorní práce.")
        .outcome("Žáci vysvětlí fotosyntézu a ověří si poznatky praktickým pozorováním.")
        .topics(List.of(
            Topic.builder().title("Fotosyntéza").estimatedLessons(3).build(),
            Topic.builder().title("Rozmnožování rostlin").estimatedLessons(3).build(),
            Topic.builder().title("Laboratorní práce – mikroskopování").estimatedLessons(2).build()
        ))
        .build());
    // Adjust May: redistribute ecology
    plans.set(8, MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Ekologie – ekosystémy, potravní řetězce a vliv člověka.")
        .outcome("Žáci pochopí vztahy v ekosystémech a vliv lidské činnosti na přírodu.")
        .topics(List.of(
            Topic.builder().title("Ekosystémy a biotopy").estimatedLessons(3).build(),
            Topic.builder().title("Potravní řetězce a sítě").estimatedLessons(3).build(),
            Topic.builder().title("Vliv člověka na životní prostředí").estimatedLessons(2).build()
        ))
        .build());
    return plans;
  }

  // ==================== Dějepis (existing) ====================

  private List<MonthlyPlan> createDejepisMonthlyPlans() {
    List<MonthlyPlan> plans = new ArrayList<>();
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Seznámení se s předmětem, historie lidstva od pravěku po starověk.")
        .outcome(
            "Pochopení základních historických etap, důležitých událostí a jejich vliv na současnost.")
        .topics(List.of(
            Topic.builder().title("Úvod do dějepisu").estimatedLessons(3).build(),
            Topic.builder().title("Pravěk a starověk").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Výuka o vybraných starověkých civilizacích.")
        .outcome(
            "Porozumění významu starověkých civilizací a jejich kulturním a technickým přínosům.")
        .topics(List.of(
            Topic.builder().title("Starověký Egypt").estimatedLessons(5).build(),
            Topic.builder().title("Starověká Mezopotámie").estimatedLessons(5).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Studium vývoje starověkého Řecka a Říma.")
        .outcome("Pochopení vlivu Řecka a Říma na evropskou kulturu a politiku.")
        .topics(List.of(
            Topic.builder().title("Starověké Řecko").estimatedLessons(6).build(),
            Topic.builder().title("Římská říše").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Výuka o náboženstvích a počátcích středověké Evropy.")
        .outcome("Seznámení s náboženskými změnami a politickými strukturami v raném středověku.")
        .topics(List.of(
            Topic.builder().title("Vznik a vývoj křesťanství").estimatedLessons(4).build(),
            Topic.builder().title("Středověk – raný středověk").estimatedLessons(6).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Studium feudálního systému a křížových výprav.")
        .outcome("Pochopení středověkých sociálních a vojenských struktur.")
        .topics(List.of(
            Topic.builder().title("Feudální systém").estimatedLessons(6).build(),
            Topic.builder().title("Křížové výpravy").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.FEBRUARY)
        .description("Seznámení s kulturními a filozofickými změnami v období renesance.")
        .outcome("Porozumění vlivu renesance na evropskou kulturu a vzdělanost.")
        .topics(List.of(
            Topic.builder().title("Renesance").estimatedLessons(6).build(),
            Topic.builder().title("Humanismus a jeho vliv na společnost").estimatedLessons(4)
                .build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Výuka o náboženských konfliktech a politických změnách v Evropě.")
        .outcome("Pochopení náboženských a politických změn během reformace a protireformace.")
        .topics(List.of(
            Topic.builder().title("Reformace a protireformace").estimatedLessons(6).build(),
            Topic.builder().title("Třicetiletá válka").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.APRIL)
        .description("Studium osvícenských myšlenek a významu Francouzské revoluce.")
        .outcome("Porozumění vlivu osvícenství na politické a společenské změny v Evropě.")
        .topics(List.of(
            Topic.builder().title("Osvícenství").estimatedLessons(6).build(),
            Topic.builder().title("Francouzská revoluce").estimatedLessons(4).build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MAY)
        .description("Výuka o napoleonských válkách a přechodu k modernímu státnímu zřízení.")
        .outcome(
            "Seznámení s napoleonskými válkami a jejich vlivem na politické uspořádání Evropy.")
        .topics(List.of(
            Topic.builder().title("Napoleonské války").estimatedLessons(6).build(),
            Topic.builder().title("Vinařská revoluce a vznik moderního státu").estimatedLessons(4)
                .build()
        ))
        .build());
    plans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Studium průmyslové revoluce a ekonomických změn v 19. století.")
        .outcome("Porozumění důsledkům průmyslové revoluce na ekonomiku, společnost a politiku.")
        .topics(List.of(
            Topic.builder().title("Průmyslová revoluce").estimatedLessons(5).build(),
            Topic.builder().title("Vznik moderního kapitalismu").estimatedLessons(5).build()
        ))
        .build());
    return plans;
  }

  // ==================== 2025 data ====================

  private void create2025Data(Subject cj, Subject dej, Subject zem, Subject tel, Subject bio,
      Subject mat, User teacher, User headmaster) {

    record SubjectInfo(Subject subject, String code) {}

    List<SubjectInfo> subjects = List.of(
        new SubjectInfo(cj, "CJ"),
        new SubjectInfo(dej, "DEJ"),
        new SubjectInfo(zem, "ZEM"),
        new SubjectInfo(tel, "TEL"),
        new SubjectInfo(bio, "BIO"),
        new SubjectInfo(mat, "MAT")
    );

    List<CurriculumEntry> entries = new ArrayList<>();

    for (SubjectInfo si : subjects) {
      for (Grade grade : Grade.values()) {
        String gCode = grade.name();

        SubjectPlan plan = subjectPlanRepository.save(SubjectPlan.builder()
            .id("sp2025_" + si.code() + "_" + gCode)
            .subject(si.subject())
            .schoolYear(2025)
            .grade(grade)
            .build());

        subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
            .id("v2025_" + si.code() + "_" + gCode + "_1")
            .label("Návrh plánu 2024/2025")
            .status(Status.DRAFT)
            .approved(false)
            .monthlyPlans(getMonthlyPlans2025(si.code(), grade))
            .subjectPlan(plan)
            .createdAt(LocalDateTime.of(2024, 8, 15, 9, 0))
            .createdBy(teacher)
            .build());

        subjectPlanVersionRepository.save(SubjectPlanVersion.builder()
            .id("v2025_" + si.code() + "_" + gCode + "_2")
            .label("Schválený plán 2024/2025")
            .status(Status.APPROVED)
            .approved(true)
            .approvalComment("Plán je v souladu se ŠVP. Schváleno.")
            .approvedBy(headmaster)
            .approvedAt(LocalDateTime.of(2024, 9, 10, 14, 0))
            .changes("Drobné úpravy hodinové dotace dle aktuální potřeby.")
            .monthlyPlans(getMonthlyPlans2025(si.code(), grade))
            .subjectPlan(plan)
            .createdAt(LocalDateTime.of(2024, 9, 3, 10, 0))
            .createdBy(teacher)
            .build());

        entries.add(CurriculumEntry.builder()
            .subjectId(si.subject().getId())
            .grade(grade)
            .build());
      }
    }

    curriculumRepository.save(Curriculum.builder()
        .schoolYear(2025)
        .entries(entries)
        .build());
  }

  // ==================== CJ 2025 ====================

  private List<MonthlyPlan> createCJPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Opakování z 1. stupně, pravopis a slovní druhy.")
              .outcome("Žáci si upevní znalost slovních druhů a základního pravopisu.")
              .topics(List.of(Topic.builder().title("Opakování pravopisu").estimatedLessons(4).build(),
                  Topic.builder().title("Slovní druhy – přehled").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Podstatná jména – skloňování, vzory.")
              .outcome("Žáci správně skloňují podstatná jména podle vzorů.")
              .topics(List.of(Topic.builder().title("Vzory podstatných jmen").estimatedLessons(5).build(),
                  Topic.builder().title("Shoda v čísle a rodě").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Přídavná jména a zájmena.")
              .outcome("Žáci rozlišují druhy přídavných jmen a správně skloňují zájmena.")
              .topics(List.of(Topic.builder().title("Přídavná jména – druhy").estimatedLessons(5).build(),
                  Topic.builder().title("Zájmena – druhy a skloňování").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Slovesa – časování a slovesné tvary.")
              .outcome("Žáci správně určují a tvoří základní slovesné tvary.")
              .topics(List.of(Topic.builder().title("Slovesa – čas, osoba, číslo").estimatedLessons(5).build(),
                  Topic.builder().title("Slovesný vid a způsob").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Základní větná skladba.")
              .outcome("Žáci určují základní větné členy ve větě.")
              .topics(List.of(Topic.builder().title("Podmět a přísudek").estimatedLessons(5).build(),
                  Topic.builder().title("Shoda přísudku s podmětem").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Rozvíjející větné členy.")
              .outcome("Žáci správně určují a používají předmět, přívlastek a příslovečné určení.")
              .topics(List.of(Topic.builder().title("Předmět a přívlastek").estimatedLessons(5).build(),
                  Topic.builder().title("Příslovečné určení").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Sloh – popis a vypravování.")
              .outcome("Žáci zvládnou napsat popis předmětu a jednoduché vypravování.")
              .topics(List.of(Topic.builder().title("Popis předmětu a osoby").estimatedLessons(5).build(),
                  Topic.builder().title("Vypravování – stavba").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Literatura – pohádka, báje, pověst.")
              .outcome("Žáci rozlišují základní literární žánry a jejich znaky.")
              .topics(List.of(Topic.builder().title("Pohádka a bajka").estimatedLessons(5).build(),
                  Topic.builder().title("Pověst a báje").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Čtení s porozuměním, práce s textem.")
              .outcome("Žáci vyhledávají informace v textu a formulují závěry.")
              .topics(List.of(Topic.builder().title("Umělecký text – analýza").estimatedLessons(5).build(),
                  Topic.builder().title("Naučný text – práce s informacemi").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní klíčové poznatky z celého školního roku.")
              .topics(List.of(Topic.builder().title("Opakování mluvnice").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování literatury a slohu").estimatedLessons(4).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Opakování, souvětí souřadné a podřadné.")
              .outcome("Žáci rozlišují typy souvětí a správně používají spojky.")
              .topics(List.of(Topic.builder().title("Souvětí souřadné – druhy").estimatedLessons(4).build(),
                  Topic.builder().title("Souvětí podřadné – vedlejší věty").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Tvoření slov – předpony, přípony, složeniny.")
              .outcome("Žáci chápou principy tvoření slov a správně je aplikují.")
              .topics(List.of(Topic.builder().title("Slovotvorba – odvozování").estimatedLessons(5).build(),
                  Topic.builder().title("Složeniny a zkratky").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Přímá a nepřímá řeč, interpunkce.")
              .outcome("Žáci správně zapisují přímou řeč a zvládají složitější interpunkci.")
              .topics(List.of(Topic.builder().title("Přímá řeč – zápis a interpunkce").estimatedLessons(5).build(),
                  Topic.builder().title("Nepřímá řeč – transformace").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Literatura – epika: povídka, román.")
              .outcome("Žáci rozlišují epické žánry a analyzují jejich stavbu.")
              .topics(List.of(Topic.builder().title("Povídka – kompozice a jazyk").estimatedLessons(5).build(),
                  Topic.builder().title("Román – děj, postavy, prostředí").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Literatura – lyrika a drama.")
              .outcome("Žáci rozpoznají lyrické a dramatické prvky v textu.")
              .topics(List.of(Topic.builder().title("Lyrika – básnické prostředky").estimatedLessons(5).build(),
                  Topic.builder().title("Drama – stavba a žánry").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Sloh – charakteristika a úvaha.")
              .outcome("Žáci napíší charakteristiku osoby a jednoduchý úvahový text.")
              .topics(List.of(Topic.builder().title("Charakteristika přímá a nepřímá").estimatedLessons(5).build(),
                  Topic.builder().title("Úvaha – struktura a argumentace").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Slohová cvičení – dopis, zpráva, oznámení.")
              .outcome("Žáci ovládají psaní formálních i neformálních písemností.")
              .topics(List.of(Topic.builder().title("Formální dopis").estimatedLessons(5).build(),
                  Topic.builder().title("Zpráva a oznámení").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Česká literatura 19. století.")
              .outcome("Žáci znají hlavní představitele a díla národního obrození a romantismu.")
              .topics(List.of(Topic.builder().title("Národní obrození").estimatedLessons(5).build(),
                  Topic.builder().title("Romantismus v české literatuře").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Světová literatura 19. století.")
              .outcome("Žáci znají klíčová díla světové romantické a realistické literatury.")
              .topics(List.of(Topic.builder().title("Romantismus – světová literatura").estimatedLessons(5).build(),
                  Topic.builder().title("Realismus – přehled děl").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování a shrnutí.")
              .outcome("Žáci si upevní znalosti z celého roku.")
              .topics(List.of(Topic.builder().title("Opakování mluvnice a slohu").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování literatury").estimatedLessons(4).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Stylistika – funkční styly a jejich znaky.")
              .outcome("Žáci rozlišují funkční styly a vědomě je využívají v psaném projevu.")
              .topics(List.of(Topic.builder().title("Funkční styly – přehled").estimatedLessons(4).build(),
                  Topic.builder().title("Publicistický a odborný styl").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Složitá souvětí, větné vzorce.")
              .outcome("Žáci analyzují a tvoří složitá souvětí s více vedlejšími větami.")
              .topics(List.of(Topic.builder().title("Vícenásobné větné členy").estimatedLessons(5).build(),
                  Topic.builder().title("Složitá souvětí – rozbor").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Rétorika a ústní projev.")
              .outcome("Žáci ovládají základní rétorické techniky pro veřejný projev.")
              .topics(List.of(Topic.builder().title("Zásady ústního projevu").estimatedLessons(5).build(),
                  Topic.builder().title("Referát a prezentace").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Česká literatura přelomu 19. a 20. stol.")
              .outcome("Žáci znají hlavní představitele a díla tohoto období.")
              .topics(List.of(Topic.builder().title("Česká moderna a dekadence").estimatedLessons(5).build(),
                  Topic.builder().title("Próza přelomu století").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Světová literatura 20. stol. – 1. polovina.")
              .outcome("Žáci znají klíčová díla světové literatury meziválečného období.")
              .topics(List.of(Topic.builder().title("Ztracená generace").estimatedLessons(5).build(),
                  Topic.builder().title("Expresionismus a surrealismus").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Česká literatura meziválečného období.")
              .outcome("Žáci znají díla Čapka, Haška a dalších autorů meziválečné prózy.")
              .topics(List.of(Topic.builder().title("Karel Čapek – dílo a odkaz").estimatedLessons(5).build(),
                  Topic.builder().title("Jaroslav Hašek a satirická próza").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Sloh – esej a fejeton.")
              .outcome("Žáci napíší esej s osobním názorem podloženým argumenty.")
              .topics(List.of(Topic.builder().title("Esej – struktura a jazyk").estimatedLessons(5).build(),
                  Topic.builder().title("Fejeton – humor a ironie").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Literatura 2. poloviny 20. stol.")
              .outcome("Žáci znají hlavní směry a díla světové literatury po roce 1945.")
              .topics(List.of(Topic.builder().title("Existencialismus").estimatedLessons(5).build(),
                  Topic.builder().title("Magický realismus").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Česká literatura po roce 1945.")
              .outcome("Žáci znají díla české literatury v kontextu politického vývoje.")
              .topics(List.of(Topic.builder().title("Literatura v době normalizace").estimatedLessons(5).build(),
                  Topic.builder().title("Exilová a samizdatová literatura").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování a rozbory textů.")
              .outcome("Žáci zvládají komplexní literární analýzu.")
              .topics(List.of(Topic.builder().title("Literární rozbor prózy").estimatedLessons(4).build(),
                  Topic.builder().title("Literární rozbor poezie a dramatu").estimatedLessons(4).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Maturitní četba – přehled a analýza děl.")
              .outcome("Žáci si systematizují znalosti maturitní literatury.")
              .topics(List.of(Topic.builder().title("Přehled maturitní četby").estimatedLessons(4).build(),
                  Topic.builder().title("Rozbor vybraných děl").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Komplexní jazykový rozbor textu.")
              .outcome("Žáci provedou úplný jazykový rozbor složitějšího textu.")
              .topics(List.of(Topic.builder().title("Morfologický a syntaktický rozbor").estimatedLessons(5).build(),
                  Topic.builder().title("Rozbor slovní zásoby a stylu").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Kritické čtení a interpretace textu.")
              .outcome("Žáci hodnotí text z hlediska obsahu, formy a záměru autora.")
              .topics(List.of(Topic.builder().title("Interpretace uměleckého textu").estimatedLessons(5).build(),
                  Topic.builder().title("Analýza publicistického textu").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Sloh – maturitní slohové útvary.")
              .outcome("Žáci zvládají všechny slohové útvary pro maturitní zkoušku.")
              .topics(List.of(Topic.builder().title("Úvaha a esej – příprava").estimatedLessons(5).build(),
                  Topic.builder().title("Výkladový a popisný sloh").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Česká literatura 20. a 21. stol. – přehled.")
              .outcome("Žáci mají systematický přehled o vývoji české literatury.")
              .topics(List.of(Topic.builder().title("Poválečná česká literatura").estimatedLessons(5).build(),
                  Topic.builder().title("Česká literatura po roce 1989").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Světová literatura 20. a 21. stol. – přehled.")
              .outcome("Žáci mají přehled o hlavních dílech a směrech světové literatury.")
              .topics(List.of(Topic.builder().title("Postmodernismus").estimatedLessons(5).build(),
                  Topic.builder().title("Současná světová próza").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Maturitní příprava – ústní zkouška.")
              .outcome("Žáci jsou připraveni na ústní část maturitní zkoušky z literatury.")
              .topics(List.of(Topic.builder().title("Příprava maturitních listů").estimatedLessons(5).build(),
                  Topic.builder().title("Nácvik ústní prezentace díla").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Maturitní příprava – písemná zkouška.")
              .outcome("Žáci jsou připraveni na písemnou část maturitní zkoušky.")
              .topics(List.of(Topic.builder().title("Slohová příprava – procvičení").estimatedLessons(5).build(),
                  Topic.builder().title("Jazykový rozbor – procvičení").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Opakování a maturitní zkoušení.")
              .outcome("Žáci úspěšně složí maturitní zkoušku z českého jazyka a literatury.")
              .topics(List.of(Topic.builder().title("Komplexní opakování").estimatedLessons(4).build(),
                  Topic.builder().title("Cvičné maturitní otázky").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Maturita a závěrečné hodnocení.")
              .outcome("Žáci úspěšně zakončí středoškolské vzdělání.")
              .topics(List.of(Topic.builder().title("Ústní maturitní zkouška").estimatedLessons(4).build(),
                  Topic.builder().title("Hodnocení a zpětná vazba").estimatedLessons(2).build())).build()
      );
    };
  }

  // ==================== DEJ 2025 ====================

  private List<MonthlyPlan> createDEJPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Úvod do dějepisu, pravěk – paleolit a neolit.")
              .outcome("Žáci pochopí základní etapy pravěku a jejich charakteristické rysy.")
              .topics(List.of(Topic.builder().title("Úvod do historické vědy").estimatedLessons(3).build(),
                  Topic.builder().title("Paleolit a neolit").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Staroorientální despotismy – Egypt a Mezopotámie.")
              .outcome("Žáci znají kulturu, náboženství a hospodářství starověkého Egypta a Mezopotámie.")
              .topics(List.of(Topic.builder().title("Starověký Egypt – kultura a politika").estimatedLessons(5).build(),
                  Topic.builder().title("Mezopotámie a Perská říše").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Starověké Řecko.")
              .outcome("Žáci chápou vývoj řecké civilizace a její vliv na evropskou kulturu.")
              .topics(List.of(Topic.builder().title("Řecké polis a demokracie").estimatedLessons(5).build(),
                  Topic.builder().title("Řecko-perské války a Alexander Veliký").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Starověký Řím.")
              .outcome("Žáci znají vývoj od římské republiky po zánik impéria.")
              .topics(List.of(Topic.builder().title("Římská republika").estimatedLessons(5).build(),
                  Topic.builder().title("Římské císařství a jeho zánik").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Vznik středověké Evropy – stěhování národů, vznik států.")
              .outcome("Žáci chápou přechod od starověku ke středověku.")
              .topics(List.of(Topic.builder().title("Stěhování národů a Frankská říše").estimatedLessons(5).build(),
                  Topic.builder().title("Byzantská říše a vznik islámu").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Středověká Evropa – feudalismus a křesťanství.")
              .outcome("Žáci rozumí středověkým sociálním a náboženským strukturám.")
              .topics(List.of(Topic.builder().title("Feudální systém").estimatedLessons(5).build(),
                  Topic.builder().title("Církev a kláštery ve středověku").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("České dějiny v raném středověku.")
              .outcome("Žáci znají počátky českého státu a přemyslovskou dynastii.")
              .topics(List.of(Topic.builder().title("Velká Morava a příchod Cyrila a Metoděje").estimatedLessons(5).build(),
                  Topic.builder().title("Přemyslovci a vznik českého státu").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Středověká kultura a gotika.")
              .outcome("Žáci rozpoznají prvky gotické architektury a středověké kultury.")
              .topics(List.of(Topic.builder().title("Gotická architektura a umění").estimatedLessons(5).build(),
                  Topic.builder().title("Středověká vzdělanost a univerzity").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Husitství – příčiny, průběh, důsledky.")
              .outcome("Žáci chápou husitské hnutí jako zlomový bod českých dějin.")
              .topics(List.of(Topic.builder().title("Jan Hus a počátky husitství").estimatedLessons(5).build(),
                  Topic.builder().title("Husitské války a basilejská kompaktáta").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní klíčové poznatky z pravěku a středověku.")
              .topics(List.of(Topic.builder().title("Opakování pravěku a starověku").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování středověku").estimatedLessons(4).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Renesance a humanismus.")
              .outcome("Žáci chápou přechod od středověku k novověku a vliv renesance.")
              .topics(List.of(Topic.builder().title("Renesance v Itálii").estimatedLessons(4).build(),
                  Topic.builder().title("Humanismus a věda").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Reformace a náboženské války.")
              .outcome("Žáci rozumí příčinám a důsledkům reformačního hnutí.")
              .topics(List.of(Topic.builder().title("Martin Luther a reformace").estimatedLessons(5).build(),
                  Topic.builder().title("Třicetiletá válka").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Velké zeměpisné objevy a kolonialismus.")
              .outcome("Žáci znají průběh a důsledky zámořských výprav.")
              .topics(List.of(Topic.builder().title("Zámořské výpravy – přehled").estimatedLessons(5).build(),
                  Topic.builder().title("Kolonialismus a jeho dopady").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Habsburská monarchie a České země v 16.–17. stol.")
              .outcome("Žáci chápou postavení Českých zemí v habsburské monarchii.")
              .topics(List.of(Topic.builder().title("Habsburkové a centralizace moci").estimatedLessons(5).build(),
                  Topic.builder().title("Stavovské povstání a Bílá hora").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Absolutismus v Evropě.")
              .outcome("Žáci porovnají různé formy absolutismu a jejich projevy.")
              .topics(List.of(Topic.builder().title("Francouzský absolutismus – Ludvík XIV.").estimatedLessons(5).build(),
                  Topic.builder().title("Osvícenský absolutismus").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Osvícenství a vědecká revoluce.")
              .outcome("Žáci znají hlavní myslitele osvícenství a jejich vliv na politiku.")
              .topics(List.of(Topic.builder().title("Osvícenství – Voltaire, Rousseau, Locke").estimatedLessons(5).build(),
                  Topic.builder().title("Vědecká revoluce 17.–18. stol.").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Francouzská revoluce a napoleonské období.")
              .outcome("Žáci chápou příčiny, průběh a důsledky Francouzské revoluce.")
              .topics(List.of(Topic.builder().title("Francouzská revoluce 1789").estimatedLessons(5).build(),
                  Topic.builder().title("Napoleon Bonaparte a jeho doba").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Národní hnutí a revoluce 1848.")
              .outcome("Žáci rozumí příčinám a průběhu revolučního roku 1848.")
              .topics(List.of(Topic.builder().title("Národní obrození v Čechách").estimatedLessons(5).build(),
                  Topic.builder().title("Revoluce 1848 v Evropě").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Průmyslová revoluce a vznik kapitalismu.")
              .outcome("Žáci chápou hospodářské a sociální důsledky průmyslové revoluce.")
              .topics(List.of(Topic.builder().title("Průmyslová revoluce – Anglie a Evropa").estimatedLessons(5).build(),
                  Topic.builder().title("Dělnické hnutí a socialismus").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní klíčové poznatky z raného novověku.")
              .topics(List.of(Topic.builder().title("Opakování 16.–18. stol.").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování 19. stol.").estimatedLessons(4).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Imperialismus a koloniální rozdělení světa.")
              .outcome("Žáci chápou příčiny a projevy imperialismu na přelomu 19. a 20. stol.")
              .topics(List.of(Topic.builder().title("Imperialismus – příčiny a formy").estimatedLessons(4).build(),
                  Topic.builder().title("Koloniální Afriky a Asie").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("První světová válka.")
              .outcome("Žáci znají příčiny, průběh a důsledky 1. světové války.")
              .topics(List.of(Topic.builder().title("Příčiny a vypuknutí války").estimatedLessons(5).build(),
                  Topic.builder().title("Průběh války a Pařížská mírová konference").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Vznik Československa a meziválečné demokratické státy.")
              .outcome("Žáci znají vznik ČSR a vývoj demokracie v meziválečné Evropě.")
              .topics(List.of(Topic.builder().title("Vznik ČSR – T. G. Masaryk").estimatedLessons(5).build(),
                  Topic.builder().title("Výmarská republika a meziválečná demokracie").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Totalitní režimy – fašismus a nacismus.")
              .outcome("Žáci rozumí příčinám vzniku a podstatě totalitních režimů.")
              .topics(List.of(Topic.builder().title("Italský fašismus a Mussolini").estimatedLessons(5).build(),
                  Topic.builder().title("Nacistické Německo – Hitler").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Druhá světová válka – příčiny a průběh.")
              .outcome("Žáci znají příčiny a klíčové fáze 2. světové války.")
              .topics(List.of(Topic.builder().title("Mnichovská dohoda a vypuknutí války").estimatedLessons(5).build(),
                  Topic.builder().title("Válka v Evropě a na Pacifiku").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Druhá světová válka – konec a důsledky.")
              .outcome("Žáci chápou důsledky války a vznik nového světového řádu.")
              .topics(List.of(Topic.builder().title("Holocaust a válečné zločiny").estimatedLessons(5).build(),
                  Topic.builder().title("Konec války a Postupimská konference").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Studená válka.")
              .outcome("Žáci rozumí bipolárnímu rozdělení světa a jeho důsledkům.")
              .topics(List.of(Topic.builder().title("Vznik bipolárního světa – NATO a Varšavská smlouva").estimatedLessons(5).build(),
                  Topic.builder().title("Korejská a vietnamská válka").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Komunistické Československo 1948–1968.")
              .outcome("Žáci znají vývoj komunistického režimu v ČSR.")
              .topics(List.of(Topic.builder().title("Únor 1948 a budování komunismu").estimatedLessons(5).build(),
                  Topic.builder().title("Pražské jaro 1968").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Normalizace a sametová revoluce.")
              .outcome("Žáci chápou vývoj od normalizace po pád komunismu v ČSR.")
              .topics(List.of(Topic.builder().title("Normalizace 1969–1989").estimatedLessons(5).build(),
                  Topic.builder().title("Sametová revoluce 1989").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní znalosti 20. stol.")
              .topics(List.of(Topic.builder().title("Opakování 1. pol. 20. stol.").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování 2. pol. 20. stol.").estimatedLessons(4).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Svět po studené válce – rozpad SSSR a RVHP.")
              .outcome("Žáci chápou geopolitické změny po roce 1989.")
              .topics(List.of(Topic.builder().title("Rozpad SSSR a Jugoslávie").estimatedLessons(4).build(),
                  Topic.builder().title("Sjednocení Německa a EU").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Česká republika po roce 1989 – politika a ekonomika.")
              .outcome("Žáci znají politický a ekonomický vývoj ČR v demokratickém období.")
              .topics(List.of(Topic.builder().title("Vznik ČR a transformace ekonomiky").estimatedLessons(5).build(),
                  Topic.builder().title("ČR v NATO a EU").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Globalizace a světová ekonomika 21. stol.")
              .outcome("Žáci chápou procesy globalizace a jejich dopady.")
              .topics(List.of(Topic.builder().title("Globalizace – příčiny a projevy").estimatedLessons(5).build(),
                  Topic.builder().title("Světové hospodářské krize").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Soudobé konflikty a terorismus.")
              .outcome("Žáci analyzují příčiny a formy soudobých konfliktů.")
              .topics(List.of(Topic.builder().title("Terorismus – Al-Káida, ISIS").estimatedLessons(5).build(),
                  Topic.builder().title("Konflikty na Blízkém východě").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Maturitní opakování – starověk a středověk.")
              .outcome("Žáci si systematizují znalosti pro maturitní zkoušku.")
              .topics(List.of(Topic.builder().title("Starověk – klíčové události").estimatedLessons(5).build(),
                  Topic.builder().title("Středověk – klíčové události").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Maturitní opakování – novověk.")
              .outcome("Žáci si upevní znalosti novověkých dějin.")
              .topics(List.of(Topic.builder().title("Novověk – revoluce a války").estimatedLessons(5).build(),
                  Topic.builder().title("19. stol. – přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Maturitní opakování – 20. stol.")
              .outcome("Žáci jsou připraveni na maturitní otázky z moderních dějin.")
              .topics(List.of(Topic.builder().title("Světové války a totalitní režimy").estimatedLessons(5).build(),
                  Topic.builder().title("Studená válka a dekolonizace").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Maturitní příprava – české dějiny.")
              .outcome("Žáci mají systematický přehled klíčových momentů českých dějin.")
              .topics(List.of(Topic.builder().title("České dějiny – přehled").estimatedLessons(5).build(),
                  Topic.builder().title("Nácvik maturitních otázek").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Závěrečné opakování a maturitní zkouška.")
              .outcome("Žáci úspěšně složí maturitní zkoušku z dějepisu.")
              .topics(List.of(Topic.builder().title("Komplexní opakování").estimatedLessons(4).build(),
                  Topic.builder().title("Ústní maturitní zkouška").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Hodnocení a závěr roku.")
              .outcome("Žáci zakončí středoškolské studium dějepisu.")
              .topics(List.of(Topic.builder().title("Zpětná vazba a hodnocení").estimatedLessons(3).build())).build()
      );
    };
  }

  // ==================== ZEM 2025 ====================

  private List<MonthlyPlan> createZEMPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Úvod do geografie, kartografie a práce s mapou.")
              .outcome("Žáci se orientují v mapě a znají základní kartografické pojmy.")
              .topics(List.of(Topic.builder().title("Glóbus a mapa – měřítko, obsah").estimatedLessons(4).build(),
                  Topic.builder().title("Zeměpisné souřadnice").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Vesmír a Sluneční soustava.")
              .outcome("Žáci znají základní vlastnosti planet Sluneční soustavy.")
              .topics(List.of(Topic.builder().title("Vesmír – vznik a struktura").estimatedLessons(4).build(),
                  Topic.builder().title("Sluneční soustava – planety").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Litosféra – stavba Země, pohyby litosférických desek.")
              .outcome("Žáci chápou stavbu Země a příčiny tektonické aktivity.")
              .topics(List.of(Topic.builder().title("Stavba Země – jádro, plášť, kůra").estimatedLessons(5).build(),
                  Topic.builder().title("Zemětřesení a sopečná činnost").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Reliéf Země – typy povrchu a jejich vznik.")
              .outcome("Žáci rozlišují hlavní typy reliéfu a procesy jejich vzniku.")
              .topics(List.of(Topic.builder().title("Exogenní a endogenní síly").estimatedLessons(5).build(),
                  Topic.builder().title("Typy reliéfu – hory, nížiny, plošiny").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Atmosféra – složení, počasí a klima.")
              .outcome("Žáci rozlišují pojmy počasí a klima a znají faktory ovlivňující klima.")
              .topics(List.of(Topic.builder().title("Složení a stavba atmosféry").estimatedLessons(5).build(),
                  Topic.builder().title("Klimatičtí činitelé a klimatické pásy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Hydrosféra – oceány, moře, řeky, jezera.")
              .outcome("Žáci znají základní složky hydrosféry a jejich vlastnosti.")
              .topics(List.of(Topic.builder().title("Světový oceán – vlastnosti a proudy").estimatedLessons(5).build(),
                  Topic.builder().title("Řeky a jezera – vznik a typy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Pedosféra a biosféra.")
              .outcome("Žáci chápou vznik půd a závislost biosféry na ostatních sférách.")
              .topics(List.of(Topic.builder().title("Vznik a typy půd").estimatedLessons(5).build(),
                  Topic.builder().title("Biomy světa – přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Obyvatelstvo světa – demografický vývoj.")
              .outcome("Žáci analyzují rozmístění obyvatelstva a demografické trendy.")
              .topics(List.of(Topic.builder().title("Rozmístění obyvatelstva").estimatedLessons(5).build(),
                  Topic.builder().title("Demografická revoluce a přirozený přírůstek").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Sídla a urbanizace.")
              .outcome("Žáci rozlišují typy sídel a chápou procesy urbanizace.")
              .topics(List.of(Topic.builder().title("Typy sídel – vesnice a město").estimatedLessons(5).build(),
                  Topic.builder().title("Urbanizace – příčiny a důsledky").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní základy fyzické geografie.")
              .topics(List.of(Topic.builder().title("Opakování fyzické geografie").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování geografie obyvatelstva").estimatedLessons(4).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Opakování fyzické geografie, přírodní katastrofy.")
              .outcome("Žáci analyzují příčiny a dopady přírodních katastrof.")
              .topics(List.of(Topic.builder().title("Přírodní katastrofy – typy a příčiny").estimatedLessons(4).build(),
                  Topic.builder().title("Ochrana před přírodními katastrofami").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Hospodářství světa – zemědělství.")
              .outcome("Žáci znají hlavní typy zemědělství a jejich regionální rozmístění.")
              .topics(List.of(Topic.builder().title("Typy zemědělství – intensivní a extensivní").estimatedLessons(5).build(),
                  Topic.builder().title("Rostlinná a živočišná výroba ve světě").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Průmysl – odvětví a rozmístění.")
              .outcome("Žáci znají hlavní průmyslová odvětví a světová průmyslová centra.")
              .topics(List.of(Topic.builder().title("Těžební průmysl – nerostné suroviny").estimatedLessons(5).build(),
                  Topic.builder().title("Zpracovatelský průmysl – přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Doprava a cestovní ruch.")
              .outcome("Žáci znají druhy dopravy a faktory rozvoje cestovního ruchu.")
              .topics(List.of(Topic.builder().title("Druhy dopravy a jejich srovnání").estimatedLessons(5).build(),
                  Topic.builder().title("Cestovní ruch – regiony a trendy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Afrika – fyzická a politická geografie.")
              .outcome("Žáci znají fyzickogeografické podmínky a politické členění Afriky.")
              .topics(List.of(Topic.builder().title("Afrika – povrch, klima, řeky").estimatedLessons(5).build(),
                  Topic.builder().title("Afrika – obyvatelstvo a státy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Asie – fyzická a politická geografie.")
              .outcome("Žáci znají rozmanitost Asie z hlediska fyzické geografie i kultury.")
              .topics(List.of(Topic.builder().title("Asie – povrch a klima").estimatedLessons(5).build(),
                  Topic.builder().title("Asie – regiony a vyspělé státy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Amerika – Severní a Latinská.")
              .outcome("Žáci znají přírodní podmínky a hospodářský vývoj Ameriky.")
              .topics(List.of(Topic.builder().title("Severní Amerika – USA a Kanada").estimatedLessons(5).build(),
                  Topic.builder().title("Latinská Amerika – přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Austrálie a Oceánie, polární oblasti.")
              .outcome("Žáci znají specifika australského kontinentu a polárních oblastí.")
              .topics(List.of(Topic.builder().title("Austrálie – příroda a osídlení").estimatedLessons(5).build(),
                  Topic.builder().title("Arktida a Antarktida").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Globální problémy světa.")
              .outcome("Žáci analyzují globální problémy a jejich možná řešení.")
              .topics(List.of(Topic.builder().title("Klimatická změna a ekologické krize").estimatedLessons(5).build(),
                  Topic.builder().title("Chudoba, migrace a konflikty").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování – světové regiony.")
              .outcome("Žáci si upevní znalosti regionální geografie světa.")
              .topics(List.of(Topic.builder().title("Opakování Afriky a Asie").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování Ameriky a ostatních oblastí").estimatedLessons(4).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Česká republika – poloha, rozloha, fyzická geografie.")
              .outcome("Žáci znají fyzickogeografické poměry ČR.")
              .topics(List.of(Topic.builder().title("Poloha a hranice ČR").estimatedLessons(4).build(),
                  Topic.builder().title("Povrch a vodstvo ČR").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Česká republika – podnebí, půdy, biota.")
              .outcome("Žáci znají klimatické poměry a přírodní složky ČR.")
              .topics(List.of(Topic.builder().title("Podnebí a srážky v ČR").estimatedLessons(5).build(),
                  Topic.builder().title("Půdy a biota – chráněná území ČR").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Obyvatelstvo a sídla ČR.")
              .outcome("Žáci znají demografický vývoj a sídelní strukturu ČR.")
              .topics(List.of(Topic.builder().title("Demografický vývoj ČR").estimatedLessons(5).build(),
                  Topic.builder().title("Urbanizace a regionální centra ČR").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Hospodářství ČR – průmysl a zemědělství.")
              .outcome("Žáci znají strukturu hospodářství ČR a klíčová průmyslová odvětví.")
              .topics(List.of(Topic.builder().title("Průmysl ČR – odvětví a centra").estimatedLessons(5).build(),
                  Topic.builder().title("Zemědělství ČR – typy a oblasti").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Kraje ČR – přehled a srovnání.")
              .outcome("Žáci znají kraje ČR a jejich specifika.")
              .topics(List.of(Topic.builder().title("Čechy – krajský přehled").estimatedLessons(5).build(),
                  Topic.builder().title("Morava a Slezsko – krajský přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Evropa – fyzická geografie.")
              .outcome("Žáci znají fyzickogeografické poměry Evropy.")
              .topics(List.of(Topic.builder().title("Povrch a vodstvo Evropy").estimatedLessons(5).build(),
                  Topic.builder().title("Klima a vegetační pásy Evropy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Evropa – hospodářství a integrace.")
              .outcome("Žáci znají hospodářskou strukturu Evropy a fungování EU.")
              .topics(List.of(Topic.builder().title("Hospodářství Evropy – regiony").estimatedLessons(5).build(),
                  Topic.builder().title("Evropská unie – vznik a fungování").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Státy Evropy – srovnání a specifika.")
              .outcome("Žáci znají klíčové státy Evropy a jejich charakteristiky.")
              .topics(List.of(Topic.builder().title("Státy západní Evropy").estimatedLessons(5).build(),
                  Topic.builder().title("Státy střední a východní Evropy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Rusko a postsovětský prostor.")
              .outcome("Žáci znají geografické a hospodářské poměry Ruska.")
              .topics(List.of(Topic.builder().title("Rusko – fyzická geografie").estimatedLessons(5).build(),
                  Topic.builder().title("Rusko – hospodářství a geopolitika").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování – ČR a Evropa.")
              .outcome("Žáci si upevní znalosti geografie ČR a Evropy.")
              .topics(List.of(Topic.builder().title("Opakování ČR").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování Evropy").estimatedLessons(4).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Opakování světové geografie – světové hospodářství.")
              .outcome("Žáci mají přehled o globálním hospodářství.")
              .topics(List.of(Topic.builder().title("Světové hospodářství – sektory").estimatedLessons(4).build(),
                  Topic.builder().title("Mezinárodní obchod a organizace").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Geopolitika a mezinárodní vztahy.")
              .outcome("Žáci analyzují současné geopolitické výzvy a mezinárodní organizace.")
              .topics(List.of(Topic.builder().title("Geopolitika – teorie a praxe").estimatedLessons(5).build(),
                  Topic.builder().title("OSN, NATO, WTO – přehled").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Energetika a surovinové zdroje světa.")
              .outcome("Žáci znají rozmístění energetických zdrojů a trendy v energetice.")
              .topics(List.of(Topic.builder().title("Fosilní paliva – ropa, zemní plyn, uhlí").estimatedLessons(5).build(),
                  Topic.builder().title("Obnovitelné zdroje energie").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Environmentální geografie – globální ekologické problémy.")
              .outcome("Žáci analyzují globální environmentální problémy a jejich řešení.")
              .topics(List.of(Topic.builder().title("Klimatická změna – příčiny a důsledky").estimatedLessons(5).build(),
                  Topic.builder().title("Biodiverzita a ochrana přírody").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Maturitní opakování – fyzická geografie.")
              .outcome("Žáci jsou připraveni na maturitní otázky z fyzické geografie.")
              .topics(List.of(Topic.builder().title("Opakování – sféry Země").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování – klima a hydrosféra").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Maturitní opakování – regionální geografie.")
              .outcome("Žáci jsou připraveni na maturitní otázky z regionální geografie.")
              .topics(List.of(Topic.builder().title("Opakování světových regionů").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování ČR a Evropy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Maturitní opakování – geografie obyvatelstva a hospodářství.")
              .outcome("Žáci zvládají maturitní otázky z geografie obyvatelstva a hospodářství.")
              .topics(List.of(Topic.builder().title("Opakování – obyvatelstvo světa").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování – světové hospodářství").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Nácvik maturitních otázek.")
              .outcome("Žáci jsou plně připraveni na ústní maturitní zkoušku.")
              .topics(List.of(Topic.builder().title("Cvičné maturitní otázky").estimatedLessons(5).build(),
                  Topic.builder().title("Práce s mapou u maturity").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Maturitní zkouška a závěrečné opakování.")
              .outcome("Žáci úspěšně složí maturitní zkoušku ze zeměpisu.")
              .topics(List.of(Topic.builder().title("Ústní maturitní zkouška").estimatedLessons(4).build(),
                  Topic.builder().title("Komplexní opakování").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěr roku.")
              .outcome("Žáci zakončí středoškolské vzdělání ze zeměpisu.")
              .topics(List.of(Topic.builder().title("Hodnocení a zpětná vazba").estimatedLessons(3).build())).build()
      );
    };
  }

  // ==================== TEL 2025 ====================

  private List<MonthlyPlan> createTELPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Úvod, bezpečnost a hygiena při cvičení.")
              .outcome("Žáci dodržují bezpečnostní pravidla a základy hygieny při pohybových aktivitách.")
              .topics(List.of(Topic.builder().title("Bezpečnost v tělocvičně a na hřišti").estimatedLessons(2).build(),
                  Topic.builder().title("Rozcvičení a strečink – základy").estimatedLessons(3).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Atletika – sprint, skok do dálky.")
              .outcome("Žáci zvládnou základní techniku sprintu a skoku do dálky.")
              .topics(List.of(Topic.builder().title("Sprint – startovní poloha a technika").estimatedLessons(4).build(),
                  Topic.builder().title("Skok do dálky – odraz a přistání").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Gymnastika – průpravná cvičení, přemety.")
              .outcome("Žáci zvládnou základní gymnasticke prvky.")
              .topics(List.of(Topic.builder().title("Kotoul vpřed a vzad").estimatedLessons(4).build(),
                  Topic.builder().title("Přemet stranou – nácvik").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Míčové hry – vybíjená, přehazovaná.")
              .outcome("Žáci znají pravidla a základní herní dovednosti míčových her.")
              .topics(List.of(Topic.builder().title("Vybíjená – pravidla a taktika").estimatedLessons(4).build(),
                  Topic.builder().title("Přehazovaná – herní dovednosti").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Kondiční cvičení a posilování.")
              .outcome("Žáci provádějí základní posilovací cvičení s vlastní vahou.")
              .topics(List.of(Topic.builder().title("Cvičení s vlastní vahou – kliky, dřepy").estimatedLessons(4).build(),
                  Topic.builder().title("Kruhový trénink – základní").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Florbal – základy hry.")
              .outcome("Žáci ovládají základní herní dovednosti florbalu.")
              .topics(List.of(Topic.builder().title("Florbal – technika střelby a přihrávek").estimatedLessons(4).build(),
                  Topic.builder().title("Florbal – herní situace a taktika").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Atletika – běh na střední tratě, hod.")
              .outcome("Žáci zvládnou techniku běhu na 800 m a hodu kriketovým míčkem.")
              .topics(List.of(Topic.builder().title("Běh na 800 m – technika a taktika").estimatedLessons(4).build(),
                  Topic.builder().title("Hod kriketovým míčkem").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Volejbal – základy hry.")
              .outcome("Žáci ovládají základní herní dovednosti volejbalu.")
              .topics(List.of(Topic.builder().title("Volejbal – odehrávání, nahrávky").estimatedLessons(4).build(),
                  Topic.builder().title("Volejbal – herní situace").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Sportovní hry a soutěže.")
              .outcome("Žáci uplatní naučené dovednosti v herních situacích.")
              .topics(List.of(Topic.builder().title("Turnaj ve sportovních hrách").estimatedLessons(4).build(),
                  Topic.builder().title("Olympijský den školy – příprava").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné hodnocení a pohybové testy.")
              .outcome("Žáci prokáží fyzickou zdatnost v základních pohybových testech.")
              .topics(List.of(Topic.builder().title("Pohybové testy – vytrvalost, síla").estimatedLessons(3).build(),
                  Topic.builder().title("Závěrečné hodnocení").estimatedLessons(2).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Atletika – skok do výšky, hod oštěpem.")
              .outcome("Žáci zvládnou základní techniku skoku do výšky a hodu oštěpem.")
              .topics(List.of(Topic.builder().title("Skok do výšky – Fosbury flop").estimatedLessons(4).build(),
                  Topic.builder().title("Hod oštěpem – technika").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Basketbal – základy a herní dovednosti.")
              .outcome("Žáci ovládají základní techniku a herní situace basketbalu.")
              .topics(List.of(Topic.builder().title("Dribling a přihrávky v basketbalu").estimatedLessons(4).build(),
                  Topic.builder().title("Střelba a hra 3 na 3").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Gymnastika – akrobatická cvičení.")
              .outcome("Žáci zvládnou složitější akrobatické prvky.")
              .topics(List.of(Topic.builder().title("Přemet vpřed – nácvik").estimatedLessons(4).build(),
                  Topic.builder().title("Akrobatická sestava").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Kondiční trénink – vytrvalost a síla.")
              .outcome("Žáci zvyšují svoji fyzickou kondici systematickým tréninkem.")
              .topics(List.of(Topic.builder().title("Vytrvalostní běh – techniky").estimatedLessons(4).build(),
                  Topic.builder().title("Posilování – kalistenika").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Florbal – pokročilá hra.")
              .outcome("Žáci hrají florbal na pokročilé úrovni a uplatňují taktiku.")
              .topics(List.of(Topic.builder().title("Florbal – obranné a útočné systémy").estimatedLessons(4).build(),
                  Topic.builder().title("Turnaj ve florbalu").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Volejbal – pokročilá hra.")
              .outcome("Žáci hrají volejbal na pokročilé úrovni.")
              .topics(List.of(Topic.builder().title("Volejbal – servis a blokování").estimatedLessons(4).build(),
                  Topic.builder().title("Volejbal – turnaj").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Atletika – střednědobý běh, štafetový běh.")
              .outcome("Žáci zvládnou techniku štafetového běhu a běhu na 1500 m.")
              .topics(List.of(Topic.builder().title("Štafetový běh – předávky").estimatedLessons(4).build(),
                  Topic.builder().title("Běh na 1500 m – vytrvalost").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Fotbal – základy hry.")
              .outcome("Žáci ovládají základní techniku fotbalu.")
              .topics(List.of(Topic.builder().title("Fotbal – přihrávky a střelba").estimatedLessons(4).build(),
                  Topic.builder().title("Fotbal – hra 5 na 5").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Sportovní turnaj a outdoor aktivity.")
              .outcome("Žáci se zapojí do sportovních soutěží a outdoorových aktivit.")
              .topics(List.of(Topic.builder().title("Sportovní den – turnaj").estimatedLessons(4).build(),
                  Topic.builder().title("Orientační běh – základy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné testy a hodnocení.")
              .outcome("Žáci prokáží fyzickou zdatnost a dovednosti.")
              .topics(List.of(Topic.builder().title("Cooper test a pohybové testy").estimatedLessons(3).build(),
                  Topic.builder().title("Závěrečné hodnocení").estimatedLessons(2).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Atletika – víceboj, vrh koulí.")
              .outcome("Žáci zvládnou techniku vrhu koulí a víceboje.")
              .topics(List.of(Topic.builder().title("Vrh koulí – technika").estimatedLessons(4).build(),
                  Topic.builder().title("Atletický víceboj – složky").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Fitness a zdravotní cvičení.")
              .outcome("Žáci sestaví a provedou individuální cvičební plán.")
              .topics(List.of(Topic.builder().title("Zásady zdravého pohybu").estimatedLessons(3).build(),
                  Topic.builder().title("Cvičební plán – individuální přístup").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Sportovní hry – házenou.")
              .outcome("Žáci ovládají základní techniku a taktiku házené.")
              .topics(List.of(Topic.builder().title("Házená – technika útoku").estimatedLessons(4).build(),
                  Topic.builder().title("Házená – obrana a hra").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Kondiční a silový trénink.")
              .outcome("Žáci zvládnou systémový silový trénink bezpečnou technikou.")
              .topics(List.of(Topic.builder().title("Silový trénink – techniky a bezpečnost").estimatedLessons(4).build(),
                  Topic.builder().title("Kruhový trénink – pokročilý").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Badminton – základy hry.")
              .outcome("Žáci ovládají základní herní dovednosti badmintonu.")
              .topics(List.of(Topic.builder().title("Badminton – technika úderů").estimatedLessons(4).build(),
                  Topic.builder().title("Badminton – hra a turnaj").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Plavání – techniky a záchrana.")
              .outcome("Žáci ovládají různé plavecké techniky a základy záchranného plavání.")
              .topics(List.of(Topic.builder().title("Plavecké techniky – kraul, prsa").estimatedLessons(4).build(),
                  Topic.builder().title("Záchranné plavání – základy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Atletika – vytrvalostní běh.")
              .outcome("Žáci zlepší vytrvalost a zvládnou techniku dlouhého běhu.")
              .topics(List.of(Topic.builder().title("Technika dlouhého běhu").estimatedLessons(4).build(),
                  Topic.builder().title("Závod na 3 km").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Sportovní hry – tenis a stolní tenis.")
              .outcome("Žáci ovládají základní techniku tenisu a stolního tenisu.")
              .topics(List.of(Topic.builder().title("Tenis – základní údery").estimatedLessons(4).build(),
                  Topic.builder().title("Stolní tenis – technika a hra").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Sportovní soutěže a outdoor.")
              .outcome("Žáci se zapojí do sportovních soutěží a rozvíjí týmovou spolupráci.")
              .topics(List.of(Topic.builder().title("Sportovní den – multisportovní soutěž").estimatedLessons(4).build(),
                  Topic.builder().title("Outdoor aktivity – teambuilding").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné hodnocení a testy.")
              .outcome("Žáci prokáží fyzickou zdatnost v pohybových testech.")
              .topics(List.of(Topic.builder().title("Pohybové testy – komplexní hodnocení").estimatedLessons(3).build(),
                  Topic.builder().title("Závěrečné hodnocení").estimatedLessons(2).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Volitelné sporty a osobní fitness plán.")
              .outcome("Žáci si vytvoří osobní cvičební plán a pracují na zvolené disciplíně.")
              .topics(List.of(Topic.builder().title("Osobní fitness plán – sestavení").estimatedLessons(3).build(),
                  Topic.builder().title("Volitelný sport – nácvik").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Atletika – příprava na maturitu.")
              .outcome("Žáci splní maturitní normy v atletických disciplínách.")
              .topics(List.of(Topic.builder().title("Sprint a skok do dálky – opakování").estimatedLessons(4).build(),
                  Topic.builder().title("Hod, skok do výšky – opakování").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Sportovní hry – příprava na maturitu.")
              .outcome("Žáci prokáží herní dovednosti v maturitních sportovních hrách.")
              .topics(List.of(Topic.builder().title("Míčové hry – opakování a nácvik").estimatedLessons(4).build(),
                  Topic.builder().title("Herní situace a taktika").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Zdravotní aspekty pohybu – teorie.")
              .outcome("Žáci znají principy zdravého životního stylu a pohybové aktivity.")
              .topics(List.of(Topic.builder().title("Zdravotní aspekty pohybu a výživa").estimatedLessons(3).build(),
                  Topic.builder().title("Prevence zranění a regenerace").estimatedLessons(3).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Příprava na praktickou část maturity.")
              .outcome("Žáci jsou připraveni na praktickou maturitní zkoušku z TV.")
              .topics(List.of(Topic.builder().title("Nácvik maturitních disciplín").estimatedLessons(5).build(),
                  Topic.builder().title("Pohybové testy – normativní výkony").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Sportovní turnaje – závěrečná sezóna.")
              .outcome("Žáci se zapojí do sportovních soutěží a prezentují nabyté dovednosti.")
              .topics(List.of(Topic.builder().title("Vnitřní turnaj – sportovní hry").estimatedLessons(5).build(),
                  Topic.builder().title("Meziškolní soutěž – příprava").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Atletika – závěrečné výkony.")
              .outcome("Žáci dosáhnou maturitních normativů v atletice.")
              .topics(List.of(Topic.builder().title("Atletika – finální příprava").estimatedLessons(5).build(),
                  Topic.builder().title("Atletické závody třídy").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Praktická maturitní zkouška z TV.")
              .outcome("Žáci úspěšně složí praktickou část maturitní zkoušky.")
              .topics(List.of(Topic.builder().title("Maturitní zkouška – atletika").estimatedLessons(5).build(),
                  Topic.builder().title("Maturitní zkouška – sportovní hry").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Závěrečná sportovní aktivita.")
              .outcome("Žáci zakončí středoškolské vzdělání z TV aktivním závěrem.")
              .topics(List.of(Topic.builder().title("Sportovní den třídy").estimatedLessons(4).build(),
                  Topic.builder().title("Hodnocení a zpětná vazba").estimatedLessons(2).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěr školního roku.")
              .outcome("Závěrečné hodnocení a ukončení studia.")
              .topics(List.of(Topic.builder().title("Závěrečné hodnocení").estimatedLessons(2).build())).build()
      );
    };
  }

  // ==================== BIO 2025 ====================

  private List<MonthlyPlan> createBIOPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Úvod do biologie, metody a přístupy.")
              .outcome("Žáci chápou biologii jako vědní disciplínu a znají základní metody výzkumu.")
              .topics(List.of(Topic.builder().title("Biologie jako věda – metody a cíle").estimatedLessons(3).build(),
                  Topic.builder().title("Znaky živých organismů").estimatedLessons(3).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Buňka – stavba a funkce.")
              .outcome("Žáci popíší stavbu prokaryotické a eukaryotické buňky.")
              .topics(List.of(Topic.builder().title("Prokaryota vs. eukaryota").estimatedLessons(4).build(),
                  Topic.builder().title("Buněčné organely a jejich funkce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Buněčné dělení – mitóza a meióza.")
              .outcome("Žáci znají průběh buněčného dělení a jeho biologický význam.")
              .topics(List.of(Topic.builder().title("Mitóza – fáze a průběh").estimatedLessons(4).build(),
                  Topic.builder().title("Meióza – pohlavní rozmnožování").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Viry a bakterie.")
              .outcome("Žáci rozlišují viry a bakterie a znají jejich biologický i medicínský význam.")
              .topics(List.of(Topic.builder().title("Viry – stavba a replikace").estimatedLessons(4).build(),
                  Topic.builder().title("Bakterie – typy a zdravotní význam").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Prvoci a houby.")
              .outcome("Žáci znají základní skupiny prvoků a hub a jejich roli v ekosystémech.")
              .topics(List.of(Topic.builder().title("Prvoci – typy a výskyt").estimatedLessons(4).build(),
                  Topic.builder().title("Houby – stavba, výživa a zástupci").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Rostliny – nižší a vyšší.")
              .outcome("Žáci znají základní skupiny rostlin a jejich stavbu.")
              .topics(List.of(Topic.builder().title("Řasy, mechorosty, plavuně").estimatedLessons(4).build(),
                  Topic.builder().title("Kapradiny, nahosemenné rostliny").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Krytosemenné rostliny – stavba a funkce orgánů.")
              .outcome("Žáci popíší stavbu kořene, stonku, listu a kvetu.")
              .topics(List.of(Topic.builder().title("Kořen, stonek, list – stavba").estimatedLessons(4).build(),
                  Topic.builder().title("Květ a plod – rozmnožování").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Bezobratlí živočichové – přehled.")
              .outcome("Žáci znají hlavní skupiny bezobratlých a jejich základní znaky.")
              .topics(List.of(Topic.builder().title("Houbovci, žahavci, ploštěnci").estimatedLessons(4).build(),
                  Topic.builder().title("Kroužkovci, měkkýši, členovci").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Hmyz – stavba, rozmnožování, ekologie.")
              .outcome("Žáci znají stavbu hmyzu, typy vývoje a jeho ekologický význam.")
              .topics(List.of(Topic.builder().title("Stavba těla hmyzu a rozmnožování").estimatedLessons(4).build(),
                  Topic.builder().title("Řády hmyzu – přehled a zástupci").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování – základy biologie.")
              .outcome("Žáci si upevní klíčové poznatky z buněčné biologie a nižších organismů.")
              .topics(List.of(Topic.builder().title("Opakování buněčné biologie").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování nižších a vyšších rostlin").estimatedLessons(4).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Zoologie bezobratlých – opakování a rozšíření.")
              .outcome("Žáci mají systematický přehled o bezobratlých živočiších.")
              .topics(List.of(Topic.builder().title("Bezobratlí – systematický přehled").estimatedLessons(4).build(),
                  Topic.builder().title("Paraziti a jejich hostitelé").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Ryby – stavba, fyziologie, ekologie.")
              .outcome("Žáci znají stavbu a adaptace ryb a jejich ekologický význam.")
              .topics(List.of(Topic.builder().title("Stavba těla ryb – morfologie").estimatedLessons(4).build(),
                  Topic.builder().title("Přehled ryb – sladkovodní a mořské").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Obojživelníci a plazi.")
              .outcome("Žáci znají stavbu, rozmnožování a ekologii obojživelníků a plazů.")
              .topics(List.of(Topic.builder().title("Obojživelníci – stavba a rozmnožování").estimatedLessons(4).build(),
                  Topic.builder().title("Plazi – přehled a adaptace").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Ptáci – stavba, rozmnožování, migrace.")
              .outcome("Žáci znají stavbu ptáků a chápou adaptace na různé prostředí.")
              .topics(List.of(Topic.builder().title("Stavba těla ptáků – let a přizpůsobení").estimatedLessons(4).build(),
                  Topic.builder().title("Přehled ptáků – systém a zástupci").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Savci – stavba, rozmnožování, systém.")
              .outcome("Žáci znají stavbu savců a mají přehled o základních řádech.")
              .topics(List.of(Topic.builder().title("Savci – stavba a rozmnožování").estimatedLessons(4).build(),
                  Topic.builder().title("Přehled řádů savců").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Fylogeneze živočichů a srovnávací morfologie.")
              .outcome("Žáci chápou evoluci živočichů a homologní struktury.")
              .topics(List.of(Topic.builder().title("Fylogeneze živočišných kmenů").estimatedLessons(4).build(),
                  Topic.builder().title("Homologní a analogické orgány").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Anatomie a fyziologie živočichů – srovnání.")
              .outcome("Žáci porovnají základní orgánové soustavy u různých skupin živočichů.")
              .topics(List.of(Topic.builder().title("Trávicí a cévní soustava – srovnání").estimatedLessons(4).build(),
                  Topic.builder().title("Nervová soustava – evoluce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Ekologie – biotopy a biocenózy.")
              .outcome("Žáci chápou strukturu a fungování ekosystémů.")
              .topics(List.of(Topic.builder().title("Abiotické a biotické faktory prostředí").estimatedLessons(4).build(),
                  Topic.builder().title("Biocenózy – potravní řetězce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Ochrana přírody a biodiverzita.")
              .outcome("Žáci chápou důležitost ochrany biodiverzity a znají způsoby ochrany.")
              .topics(List.of(Topic.builder().title("Biodiverzita – pojem a ohrožení").estimatedLessons(4).build(),
                  Topic.builder().title("Chráněná území a ochrana druhů").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování – zoologie.")
              .outcome("Žáci si upevní systematický přehled živočišné říše.")
              .topics(List.of(Topic.builder().title("Opakování bezobratlých").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování obratlovců").estimatedLessons(4).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Anatomie a fyziologie člověka – přehled.")
              .outcome("Žáci chápou lidské tělo jako soustavu orgánových systémů.")
              .topics(List.of(Topic.builder().title("Základní stavba lidského těla").estimatedLessons(3).build(),
                  Topic.builder().title("Orgánové soustavy – přehled").estimatedLessons(3).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Pohybová soustava – kosti a svaly.")
              .outcome("Žáci znají stavbu a funkci kostry a svalů.")
              .topics(List.of(Topic.builder().title("Kostra – typy kostí a kloubů").estimatedLessons(4).build(),
                  Topic.builder().title("Svaly – typy a funkce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Oběhová a dýchací soustava.")
              .outcome("Žáci znají stavbu srdce, cév a plic a jejich funkci.")
              .topics(List.of(Topic.builder().title("Srdce a krevní oběh").estimatedLessons(4).build(),
                  Topic.builder().title("Dýchací soustava – výměna plynů").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Trávicí a vylučovací soustava.")
              .outcome("Žáci znají průběh trávení a funkci vylučovacích orgánů.")
              .topics(List.of(Topic.builder().title("Trávicí soustava – orgány a procesy").estimatedLessons(4).build(),
                  Topic.builder().title("Ledviny a vylučovací soustava").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Nervová soustava a smyslové orgány.")
              .outcome("Žáci znají stavbu a funkci nervové soustavy a smyslových orgánů.")
              .topics(List.of(Topic.builder().title("Mozek, mícha a periferní nervy").estimatedLessons(4).build(),
                  Topic.builder().title("Smyslové orgány – oko, ucho").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Hormonální soustava a imunita.")
              .outcome("Žáci chápou regulaci organismu hormony a principy imunity.")
              .topics(List.of(Topic.builder().title("Žlázy s vnitřní sekrecí").estimatedLessons(4).build(),
                  Topic.builder().title("Imunitní systém – nespecifická a specifická imunita").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Rozmnožovací soustava a vývoj jedince.")
              .outcome("Žáci znají stavbu pohlavních soustav a průběh těhotenství.")
              .topics(List.of(Topic.builder().title("Mužská a ženská pohlavní soustava").estimatedLessons(4).build(),
                  Topic.builder().title("Oplodnění, těhotenství, vývoj plodu").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Genetika – základy dědičnosti.")
              .outcome("Žáci chápou Mendelovy zákony a základy přenosu genetické informace.")
              .topics(List.of(Topic.builder().title("DNA, gen, chromozom – základní pojmy").estimatedLessons(4).build(),
                  Topic.builder().title("Mendelovy zákony dědičnosti").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Genetika – molekulární základ dědičnosti.")
              .outcome("Žáci chápou replikaci DNA, transkripci a translaci.")
              .topics(List.of(Topic.builder().title("Replikace DNA a mutace").estimatedLessons(4).build(),
                  Topic.builder().title("Genetické inženýrství – aplikace").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování – biologie člověka.")
              .outcome("Žáci si upevní znalosti anatomie a fyziologie člověka.")
              .topics(List.of(Topic.builder().title("Opakování orgánových soustav").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování genetiky").estimatedLessons(4).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Genetika – populační a kvantitativní genetika.")
              .outcome("Žáci rozumí populační genetice a jejím vztahu k evoluci.")
              .topics(List.of(Topic.builder().title("Populační genetika – frekvence alel").estimatedLessons(4).build(),
                  Topic.builder().title("Kvantitativní znaky a jejich dědičnost").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Evoluce – teorie a důkazy.")
              .outcome("Žáci chápou evoluci jako stěžejní teorii biologie a znají její důkazy.")
              .topics(List.of(Topic.builder().title("Darwin a neodarwinismus").estimatedLessons(4).build(),
                  Topic.builder().title("Důkazy evoluce – fosílie, biogeografie").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Speciace a vznik druhů.")
              .outcome("Žáci chápou mechanismy vzniku nových druhů.")
              .topics(List.of(Topic.builder().title("Allopatická a sympatrická speciace").estimatedLessons(4).build(),
                  Topic.builder().title("Makroevoluce – přehled").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Ekologie – ekosystémy a energetické toky.")
              .outcome("Žáci chápou strukturu ekosystémů a toky energie a látek.")
              .topics(List.of(Topic.builder().title("Potravní řetězce a sítě").estimatedLessons(4).build(),
                  Topic.builder().title("Koloběhy látek – uhlíkový, dusíkový").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Antropogenní vlivy na ekosystémy.")
              .outcome("Žáci analyzují vliv člověka na biosféru.")
              .topics(List.of(Topic.builder().title("Znečištění prostředí – vzduch, voda, půda").estimatedLessons(4).build(),
                  Topic.builder().title("Klimatická změna – biologické dopady").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Maturitní opakování – buněčná biologie a mikrobiologie.")
              .outcome("Žáci jsou připraveni na maturitní otázky z buněčné biologie.")
              .topics(List.of(Topic.builder().title("Opakování buněčné biologie").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování mikrobiologie a virologie").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Maturitní opakování – botanika a zoologie.")
              .outcome("Žáci jsou připraveni na maturitní otázky z botaniky a zoologie.")
              .topics(List.of(Topic.builder().title("Opakování botaniky").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování zoologie").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Maturitní opakování – biologie člověka a genetika.")
              .outcome("Žáci jsou připraveni na maturitní otázky z biologie člověka a genetiky.")
              .topics(List.of(Topic.builder().title("Opakování anatomie a fyziologie").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování genetiky a evoluce").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Ústní maturitní zkouška.")
              .outcome("Žáci úspěšně složí maturitní zkoušku z biologie.")
              .topics(List.of(Topic.builder().title("Nácvik maturitních otázek").estimatedLessons(4).build(),
                  Topic.builder().title("Ústní maturitní zkouška").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěr roku.")
              .outcome("Žáci zakončí středoškolské vzdělání z biologie.")
              .topics(List.of(Topic.builder().title("Hodnocení a zpětná vazba").estimatedLessons(3).build())).build()
      );
    };
  }

  // ==================== MAT 2025 ====================

  private List<MonthlyPlan> createMATPlans2025(Grade grade) {
    return switch (grade) {
      case FIRST -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Přirozená čísla, celá čísla, operace.")
              .outcome("Žáci si upevní operace s přirozenými a celými čísly.")
              .topics(List.of(Topic.builder().title("Číselné obory – přehled").estimatedLessons(4).build(),
                  Topic.builder().title("Dělitelnost – prvočísla, NSD, NSN").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Zlomky a racionální čísla.")
              .outcome("Žáci zvládnou operace s racionálními čísly.")
              .topics(List.of(Topic.builder().title("Zlomky – krácení, rozšiřování").estimatedLessons(4).build(),
                  Topic.builder().title("Operace se zlomky").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Desetinná čísla a procenta.")
              .outcome("Žáci počítají s procenty a převádějí mezi zlomky a desetinnými čísly.")
              .topics(List.of(Topic.builder().title("Desetinná čísla – operace").estimatedLessons(4).build(),
                  Topic.builder().title("Procentový počet – základní typy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Mocniny a odmocniny.")
              .outcome("Žáci počítají s mocninami a odmocninami přirozených čísel.")
              .topics(List.of(Topic.builder().title("Mocniny – vlastnosti a pravidla").estimatedLessons(4).build(),
                  Topic.builder().title("Odmocniny – výpočty").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Algebraické výrazy a jednoduché rovnice.")
              .outcome("Žáci upravují algebraické výrazy a řeší lineární rovnice.")
              .topics(List.of(Topic.builder().title("Algebraické výrazy – úpravy").estimatedLessons(4).build(),
                  Topic.builder().title("Rovnice s jednou neznámou").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Lineární rovnice a nerovnice.")
              .outcome("Žáci řeší lineární rovnice a nerovnice s jednou neznámou.")
              .topics(List.of(Topic.builder().title("Rovnice – slovní úlohy").estimatedLessons(4).build(),
                  Topic.builder().title("Nerovnice a jejich grafické znázornění").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Planimetrie – trojúhelníky a čtyřúhelníky.")
              .outcome("Žáci vypočítají obvod a obsah základních rovinných útvarů.")
              .topics(List.of(Topic.builder().title("Trojúhelníky – vlastnosti a výpočty").estimatedLessons(4).build(),
                  Topic.builder().title("Čtyřúhelníky – klasifikace a výpočty").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Planimetrie – kružnice a kruh.")
              .outcome("Žáci vypočítají obvod a obsah kružnice a kruhového výseku.")
              .topics(List.of(Topic.builder().title("Kružnice – tečna, sečna").estimatedLessons(4).build(),
                  Topic.builder().title("Obsah a obvod kruhu – výpočty").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Stereometrie – základy.")
              .outcome("Žáci znají základní tělesa a vypočítají jejich povrch a objem.")
              .topics(List.of(Topic.builder().title("Hranol a jehlan – povrch a objem").estimatedLessons(4).build(),
                  Topic.builder().title("Válec, kužel, koule – základy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní základy aritmetiky a geometrie.")
              .topics(List.of(Topic.builder().title("Opakování číselných oborů a algebraických výrazů").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování planimetrie a stereometrie").estimatedLessons(4).build())).build()
      );
      case SECOND -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Opakování, lineární funkce.")
              .outcome("Žáci rozumí pojmu funkce a znají vlastnosti lineární funkce.")
              .topics(List.of(Topic.builder().title("Funkce – definiční obor a obor hodnot").estimatedLessons(4).build(),
                  Topic.builder().title("Lineární funkce – graf a vlastnosti").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Soustavy lineárních rovnic.")
              .outcome("Žáci řeší soustavy dvou lineárních rovnic se dvěma neznámými.")
              .topics(List.of(Topic.builder().title("Soustava rovnic – substituční metoda").estimatedLessons(4).build(),
                  Topic.builder().title("Soustava rovnic – sčítací metoda a graficky").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Kvadratická rovnice.")
              .outcome("Žáci řeší kvadratické rovnice diskriminantovou metodou.")
              .topics(List.of(Topic.builder().title("Kvadratická rovnice – vzorec a diskriminant").estimatedLessons(4).build(),
                  Topic.builder().title("Kvadratická rovnice – slovní úlohy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Kvadratická funkce.")
              .outcome("Žáci znají vlastnosti a graf kvadratické funkce.")
              .topics(List.of(Topic.builder().title("Parabola – vrchol a osa souměrnosti").estimatedLessons(4).build(),
                  Topic.builder().title("Grafy kvadratických funkcí").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Iracionální čísla a výrazy s odmocninami.")
              .outcome("Žáci upravují výrazy s odmocninami a znají iracionální čísla.")
              .topics(List.of(Topic.builder().title("Iracionální čísla – vlastnosti").estimatedLessons(4).build(),
                  Topic.builder().title("Výrazy s odmocninami – úpravy").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Analytická geometrie – přímka v rovině.")
              .outcome("Žáci pracují s rovnicemi přímek v souřadnicové soustavě.")
              .topics(List.of(Topic.builder().title("Přímka – rovnice a polohy").estimatedLessons(4).build(),
                  Topic.builder().title("Vzdálenost bodu od přímky").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Analytická geometrie – kružnice.")
              .outcome("Žáci pracují s rovnicemi kružnic a jejich polohami vůči přímce.")
              .topics(List.of(Topic.builder().title("Rovnice kružnice").estimatedLessons(4).build(),
                  Topic.builder().title("Poloha přímky a kružnice").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Planimetrie – Pythagorova věta, podobnost.")
              .outcome("Žáci aplikují Pythagorovu větu a podobnost trojúhelníků.")
              .topics(List.of(Topic.builder().title("Pythagorova věta – aplikace").estimatedLessons(4).build(),
                  Topic.builder().title("Podobnost trojúhelníků – věty").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Trigonometrie – sin, cos, tg v pravoúhlém trojúhelníku.")
              .outcome("Žáci počítají strany a úhly v pravoúhlém trojúhelníku.")
              .topics(List.of(Topic.builder().title("Sinus, kosinus, tangens – definice").estimatedLessons(4).build(),
                  Topic.builder().title("Výpočty v pravoúhlém trojúhelníku").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní znalosti funkcí, rovnic a analytické geometrie.")
              .topics(List.of(Topic.builder().title("Opakování funkcí a rovnic").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování analytické geometrie").estimatedLessons(4).build())).build()
      );
      case THIRD -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Trigonometrie – obecný trojúhelník.")
              .outcome("Žáci aplikují sinus a kosinus pro obecné trojúhelníky.")
              .topics(List.of(Topic.builder().title("Sinusová a kosinusová věta").estimatedLessons(4).build(),
                  Topic.builder().title("Aplikace v planimetrii").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Goniometrické funkce – grafy a vlastnosti.")
              .outcome("Žáci znají grafy a vlastnosti sin, cos, tg a cotg.")
              .topics(List.of(Topic.builder().title("Graf sinu a kosinu").estimatedLessons(4).build(),
                  Topic.builder().title("Graf tangentu a kotangentu").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Exponenciální funkce a logaritmy.")
              .outcome("Žáci znají exponenciální funkci a základy logaritmů.")
              .topics(List.of(Topic.builder().title("Exponenciální funkce – vlastnosti").estimatedLessons(4).build(),
                  Topic.builder().title("Logaritmy – definice a vlastnosti").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Exponenciální a logaritmické rovnice.")
              .outcome("Žáci řeší exponenciální a logaritmické rovnice.")
              .topics(List.of(Topic.builder().title("Exponenciální rovnice").estimatedLessons(4).build(),
                  Topic.builder().title("Logaritmické rovnice").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Posloupnosti – aritmetická a geometrická.")
              .outcome("Žáci znají vlastnosti a součet aritmetické a geometrické posloupnosti.")
              .topics(List.of(Topic.builder().title("Aritmetická posloupnost").estimatedLessons(4).build(),
                  Topic.builder().title("Geometrická posloupnost").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Analytická geometrie – kuželosečky.")
              .outcome("Žáci znají rovnice elipsy, hyperboly a paraboly.")
              .topics(List.of(Topic.builder().title("Elipsa – rovnice a vlastnosti").estimatedLessons(4).build(),
                  Topic.builder().title("Hyperbola a parabola").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Stereometrie – tělesa a jejich metrické vlastnosti.")
              .outcome("Žáci počítají povrch a objem složitějších těles.")
              .topics(List.of(Topic.builder().title("Jehlany a kužely – výpočty").estimatedLessons(4).build(),
                  Topic.builder().title("Koule a složitější tělesa").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Vektory v rovině a prostoru.")
              .outcome("Žáci pracují s vektory a vypočítají skalární součin.")
              .topics(List.of(Topic.builder().title("Vektor – základní operace").estimatedLessons(4).build(),
                  Topic.builder().title("Skalární a vektorový součin").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Kombinatorika – základní pojmy.")
              .outcome("Žáci znají základní kombinatorické metody a pravidla.")
              .topics(List.of(Topic.builder().title("Permutace, variace, kombinace").estimatedLessons(4).build(),
                  Topic.builder().title("Binomická věta").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěrečné opakování.")
              .outcome("Žáci si upevní znalosti z trigonometrie, analytické geometrie a stereometrie.")
              .topics(List.of(Topic.builder().title("Opakování goniometrie a analytické geometrie").estimatedLessons(4).build(),
                  Topic.builder().title("Opakování stereometrie a kombinatoriky").estimatedLessons(4).build())).build()
      );
      case FOURTH -> List.of(
          MonthlyPlan.builder().month(SchoolMonth.SEPTEMBER)
              .description("Pravděpodobnost a statistika.")
              .outcome("Žáci řeší pravděpodobnostní úlohy a analyzují statistická data.")
              .topics(List.of(Topic.builder().title("Klasická pravděpodobnost – výpočty").estimatedLessons(4).build(),
                  Topic.builder().title("Statistika – průměr, medián, rozptyl").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.OCTOBER)
              .description("Limita funkce a spojitost.")
              .outcome("Žáci chápou pojem limity a spojitosti funkce.")
              .topics(List.of(Topic.builder().title("Limita funkce – definice a výpočty").estimatedLessons(4).build(),
                  Topic.builder().title("Spojitost funkce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.NOVEMBER)
              .description("Derivace funkce.")
              .outcome("Žáci vypočítají derivace základních funkcí a aplikují je.")
              .topics(List.of(Topic.builder().title("Derivace – definice a pravidla").estimatedLessons(4).build(),
                  Topic.builder().title("Derivace složené funkce").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.DECEMBER)
              .description("Aplikace derivací – monotonie, extrémy.")
              .outcome("Žáci určují monotonii a extrémy funkcí pomocí derivací.")
              .topics(List.of(Topic.builder().title("Monotonie a lokální extrémy").estimatedLessons(4).build(),
                  Topic.builder().title("Konvexnost, inflexní body").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JANUARY)
              .description("Integrální počet – neurčitý integrál.")
              .outcome("Žáci počítají neurčité integrály základních funkcí.")
              .topics(List.of(Topic.builder().title("Neurčitý integrál – základní metody").estimatedLessons(4).build(),
                  Topic.builder().title("Substituce a integrace per partes").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.FEBRUARY)
              .description("Určitý integrál a jeho aplikace.")
              .outcome("Žáci počítají obsahy ploch pomocí určitého integrálu.")
              .topics(List.of(Topic.builder().title("Určitý integrál – výpočet").estimatedLessons(4).build(),
                  Topic.builder().title("Obsah plochy ohraničené křivkami").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MARCH)
              .description("Maturitní opakování – algebra a funkce.")
              .outcome("Žáci jsou připraveni na maturitní otázky z algebry a funkcí.")
              .topics(List.of(Topic.builder().title("Opakování rovnic a nerovnic").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování funkcí a jejich vlastností").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.APRIL)
              .description("Maturitní opakování – geometrie a analýza.")
              .outcome("Žáci jsou připraveni na maturitní otázky z geometrie a analýzy.")
              .topics(List.of(Topic.builder().title("Opakování planimetrie a stereometrie").estimatedLessons(5).build(),
                  Topic.builder().title("Opakování derivací a integrálů").estimatedLessons(5).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.MAY)
              .description("Maturitní zkoušení a závěrečné opakování.")
              .outcome("Žáci úspěšně složí maturitní zkoušku z matematiky.")
              .topics(List.of(Topic.builder().title("Písemná část maturity – příprava").estimatedLessons(4).build(),
                  Topic.builder().title("Ústní část maturity – příprava").estimatedLessons(4).build())).build(),
          MonthlyPlan.builder().month(SchoolMonth.JUNE)
              .description("Závěr roku.")
              .outcome("Žáci zakončí středoškolské vzdělání z matematiky.")
              .topics(List.of(Topic.builder().title("Maturitní zkouška a hodnocení").estimatedLessons(3).build())).build()
      );
    };
  }

  private List<MonthlyPlan> getMonthlyPlans2025(String code, Grade grade) {
    return switch (code) {
      case "CJ" -> createCJPlans2025(grade);
      case "DEJ" -> createDEJPlans2025(grade);
      case "ZEM" -> createZEMPlans2025(grade);
      case "TEL" -> createTELPlans2025(grade);
      case "BIO" -> createBIOPlans2025(grade);
      case "MAT" -> createMATPlans2025(grade);
      default -> List.of();
    };
  }
}
