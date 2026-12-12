package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.NotificationDto;
import dk.via.solutec.Model.Notification;
import dk.via.solutec.Repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController
{
  private final NotificationRepository notificationRepository;

  public NotificationController(NotificationRepository notificationRepository)
  {
    this.notificationRepository = notificationRepository;
  }
  @GetMapping
  public List<NotificationDto> getForRole(@RequestParam String role,
      @RequestParam(required = false) Long userId) {
    return notificationRepository.findTop50ByTargetRoleOrderByCreatedAtDesc(role.toUpperCase())
        .stream()
        .filter(n -> userId == null || !userId.equals(n.getActorId()))
        .map(NotificationDto::from)
        .toList();
  }

  @PutMapping("/{id}/read")
  public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
    Notification notification = notificationRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
    notification.setRead(true);
    notificationRepository.save(notification);
    return ResponseEntity.noContent().build();
  }
}
