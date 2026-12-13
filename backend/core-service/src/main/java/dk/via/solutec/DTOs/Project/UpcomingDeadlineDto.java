package dk.via.solutec.DTOs.Project;

import java.time.LocalDate;
import java.util.List;

public record UpcomingDeadlineDto(
    long projectId,
    String projectName,
    LocalDate deadline,
    int daysLeft,
    String stage,
    List<String> roles) {
}