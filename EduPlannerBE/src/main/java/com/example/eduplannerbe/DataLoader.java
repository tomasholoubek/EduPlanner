package com.example.eduplannerbe;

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
  private final PasswordEncoder passwordEncoder;

  @PostConstruct
  public void init() {
    userRepository.deleteAll();
    subjectRepository.deleteAll();
    subjectPlanRepository.deleteAll();
    subjectPlanVersionRepository.deleteAll();
    exportConfigRepository.deleteAll();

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
}
