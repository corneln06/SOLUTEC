package dk.via.solutec.Messaging.Events;

import java.time.LocalDate;
import java.util.List;

public record ProjectStageChangedEvent(
    String eventId,
    long projectId,
    String projectName,
    String stage,
    LocalDate deadline,
    List<String> roles,
    Long actorId) {
}