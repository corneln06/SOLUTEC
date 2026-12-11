package dk.via.solutec.DTOs;

import dk.via.solutec.Model.Notification;

import java.time.Instant;

public record NotificationDto(Long id, String message, Long projectId, boolean read, Instant createdAt)
{
  public static NotificationDto from(Notification notification){
    return new NotificationDto(notification.getId(), notification.getMessage(), notification.getProjectId(),
        notification.isRead(), notification.getCreatedAt());
  }
}
