namespace Solutec.Frontend.Models.Notifications;

public record NotificationDto(long Id, string Message, long? ProjectId, bool Read, DateTimeOffset CreatedAt);