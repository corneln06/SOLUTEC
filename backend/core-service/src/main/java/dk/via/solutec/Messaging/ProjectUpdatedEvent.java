package dk.via.solutec.Messaging;

public record ProjectUpdatedEvent(String eventId, Long projectId, String projectName, String change, Long actorId)
{
}
