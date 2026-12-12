package dk.via.solutec.Messaging.Events;

public record ProjectUpdatedEvent(String eventId, long projectId, String projectName, String change, Long actorId)
{
}
