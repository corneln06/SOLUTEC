package dk.via.solutec.Scheduling;

import com.solutec.core.grpc.GetUpcomingDeadlinesRequest;
import com.solutec.core.grpc.ProjectServiceGrpc;
import com.solutec.core.grpc.UpcomingDeadline;
import dk.via.solutec.Model.Notification;
import dk.via.solutec.Repository.NotificationRepository;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class DeadlineChecker {

  private static final Logger log = LoggerFactory.getLogger(DeadlineChecker.class);
  private static final int DAYS_AHEAD = 3;
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

  private final ProjectServiceGrpc.ProjectServiceBlockingStub projectService;
  private final NotificationRepository notificationRepository;

  public DeadlineChecker(ProjectServiceGrpc.ProjectServiceBlockingStub projectService,
      NotificationRepository notificationRepository) {
    this.projectService = projectService;
    this.notificationRepository = notificationRepository;
  }

  @Scheduled(fixedRate = 60000)
  @Transactional
  public void checkDeadlines() {
    List<UpcomingDeadline> deadlines;
    try {
      deadlines = projectService
          .withDeadlineAfter(5, TimeUnit.SECONDS)
          .getUpcomingDeadlines(GetUpcomingDeadlinesRequest.newBuilder()
              .setDaysAhead(DAYS_AHEAD)
              .build())
          .getDeadlinesList();
    } catch (StatusRuntimeException e) {
      log.warn("Could not get upcoming deadlines from Core: {}", e.getStatus());
      return;
    }

    for (UpcomingDeadline d : deadlines) {
      LocalDate deadline = LocalDate.parse(d.getDeadline());

      for (String role : d.getRolesList()) {
        String eventId = "deadline:%d:%s:%s".formatted(d.getProjectId(), d.getDeadline(), role);
        if (notificationRepository.existsByEventId(eventId)) {
          continue;
        }

        Notification notification = new Notification();
        notification.setEventId(eventId);
        notification.setTargetRole(role.toUpperCase());
        notification.setProjectId(d.getProjectId());
        notification.setMessage("%s is due %s (%s). Stage: %s."
            .formatted(d.getProjectName(), daysText(d.getDaysLeft()), deadline.format(DATE), d.getStage()));
        notificationRepository.save(notification);
      }
    }
  }

  private static String daysText(int daysLeft) {
    return switch (daysLeft) {
      case 0 -> "today";
      case 1 -> "in 1 day";
      default -> "in " + daysLeft + " days";
    };
  }
}