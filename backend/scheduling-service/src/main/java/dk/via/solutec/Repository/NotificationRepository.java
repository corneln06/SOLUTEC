package dk.via.solutec.Repository;

import dk.via.solutec.Model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>
{

  boolean existsByEventId(String eventId);
  List<Notification> findTop50ByTargetRoleOrderByCreatedAtDesc(String targetRole);

}
