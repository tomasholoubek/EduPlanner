package com.example.eduplannerbe;

import com.example.eduplannerbe.entity.MonthlyPlan;
import com.example.eduplannerbe.entity.Subject;
import com.example.eduplannerbe.entity.SubjectPlan;
import com.example.eduplannerbe.entity.SubjectPlanVersion;
import com.example.eduplannerbe.entity.Topic;
import com.example.eduplannerbe.entity.User;
import com.example.eduplannerbe.enums.Grade;
import com.example.eduplannerbe.enums.SchoolMonth;
import com.example.eduplannerbe.enums.Status;
import com.example.eduplannerbe.enums.UserRole;
import com.example.eduplannerbe.repository.SubjectPlanRepository;
import com.example.eduplannerbe.repository.SubjectPlanVersionRepository;
import com.example.eduplannerbe.repository.SubjectRepository;
import com.example.eduplannerbe.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.Year;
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
  private final PasswordEncoder passwordEncoder;

  @PostConstruct
  public void init() {
    userRepository.deleteAll();
    subjectRepository.deleteAll();
    subjectPlanRepository.deleteAll();
    subjectPlanVersionRepository.deleteAll();

    User user1 = userRepository.save(User.builder()
        .id("testUser1")
        .username("admin")
        .password(passwordEncoder.encode("password"))
        .email("admin@example.com")
        .roles(Set.of(UserRole.ADMIN))
        .isActive(true)
        .build());

    User user2 = userRepository.save(User.builder()
        .id("testUser2")
        .username("headmaster")
        .password(passwordEncoder.encode("password"))
        .email("headmaster@example.com")
        .roles(Set.of(UserRole.HEADMASTER))
        .isActive(true)
        .build());

    User user3 = userRepository.save(User.builder()
        .id("testUser3")
        .username("teacher")
        .password(passwordEncoder.encode("password"))
        .email("teacher@example.com")
        .roles(Set.of(UserRole.TEACHER))
        .isActive(true)
        .build());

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

    SubjectPlan subjectPlan = subjectPlanRepository.save(SubjectPlan.builder()
        .id("subjectPlan1")
        .subject(subject2)
        .schoolYear(2026)
        .grade(Grade.FIRST)
        .build());

    List<MonthlyPlan> monthPlans = new ArrayList<>();
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.SEPTEMBER)
        .description("Seznámení se s předmětem, historie lidstva od pravěku po starověk.")
        .outcome(
            "Pochopení základních historických etap, důležitých událostí a jejich vliv na současnost.")
        .topics(List.of(
            Topic.builder().title("Úvod do dějepisu").estimatedLessons(3).build(),
            Topic.builder().title("Pravěk a starověk").estimatedLessons(5).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.OCTOBER)
        .description("Výuka o vybraných starověkých civilizacích.")
        .outcome(
            "Porozumění významu starověkých civilizací a jejich kulturním a technickým přínosům.")
        .topics(List.of(
            Topic.builder().title("Starověký Egypt").estimatedLessons(5).build(),
            Topic.builder().title("Starověká Mezopotámie").estimatedLessons(5).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.NOVEMBER)
        .description("Studium vývoje starověkého Řecka a Říma.")
        .outcome("Pochopení vlivu Řecka a Říma na evropskou kulturu a politiku.")
        .topics(List.of(
            Topic.builder().title("Starověké Řecko").estimatedLessons(6).build(),
            Topic.builder().title("Římská říše").estimatedLessons(4).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.DECEMBER)
        .description("Výuka o náboženstvích a počátcích středověké Evropy.")
        .outcome("Seznámení s náboženskými změnami a politickými strukturami v raném středověku.")
        .topics(List.of(
            Topic.builder().title("Vznik a vývoj křesťanství").estimatedLessons(4).build(),
            Topic.builder().title("Středověk – raný středověk").estimatedLessons(6).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JANUARY)
        .description("Studium feudálního systému a křížových výprav.")
        .outcome("Pochopení středověkých sociálních a vojenských struktur.")
        .topics(List.of(
            Topic.builder().title("Feudální systém").estimatedLessons(6).build(),
            Topic.builder().title("Křížové výpravy").estimatedLessons(4).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.FEBRUARY)
        .description("Seznámení s kulturními a filozofickými změnami v období renesance.")
        .outcome("Porozumění vlivu renesance na evropskou kulturu a vzdělanost.")
        .topics(List.of(
            Topic.builder().title("Renesance").estimatedLessons(6).build(),
            Topic.builder().title("Humanismus a jeho vliv na společnost").estimatedLessons(4)
                .build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.MARCH)
        .description("Výuka o náboženských konfliktech a politických změnách v Evropě.")
        .outcome("Pochopení náboženských a politických změn během reformace a protireformace.")
        .topics(List.of(
            Topic.builder().title("Reformace a protireformace").estimatedLessons(6).build(),
            Topic.builder().title("Třicetiletá válka").estimatedLessons(4).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.APRIL)
        .description("Studium osvícenských myšlenek a významu Francouzské revoluce.")
        .outcome("Porozumění vlivu osvícenství na politické a společenské změny v Evropě.")
        .topics(List.of(
            Topic.builder().title("Osvícenství").estimatedLessons(6).build(),
            Topic.builder().title("Francouzská revoluce").estimatedLessons(4).build()
        ))
        .build());
    monthPlans.add(MonthlyPlan.builder()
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
    monthPlans.add(MonthlyPlan.builder()
        .month(SchoolMonth.JUNE)
        .description("Studium průmyslové revoluce a ekonomických změn v 19. století.")
        .outcome("Porozumění důsledkům průmyslové revoluce na ekonomiku, společnost a politiku.")
        .topics(List.of(
            Topic.builder().title("Průmyslová revoluce").estimatedLessons(5).build(),
            Topic.builder().title("Vznik moderního kapitalismu").estimatedLessons(5).build()
        ))
        .build());

    SubjectPlanVersion subjectPlanVersion = SubjectPlanVersion.builder()
        .id("version1")
        .label("Skoro hotová verze")
        .status(Status.DRAFT)
        .approved(false)
        .monthlyPlans(monthPlans)
        .subjectPlan(subjectPlan)
        .createdAt(LocalDateTime.now())
        .createdBy(user3)
        .build();

    subjectPlanVersionRepository.save(subjectPlanVersion);

    //Creates subject plans for the current and next school year for all grades
    int currentYear = Year.now().minusYears(1).getValue();
    for (Subject subject : subjectRepository.findAll()) {
      for (int year = currentYear; year <= currentYear + 2; year++) {
        for (Grade grade : Grade.values()) {
          subjectPlanRepository.save(SubjectPlan.builder()
              .subject(subject)
              .schoolYear(year)
              .grade(grade)
              .build());
        }
      }
    }
  }
}