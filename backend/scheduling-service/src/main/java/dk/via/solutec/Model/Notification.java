package dk.via.solutec.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "notifications")
@NoArgsConstructor
@Getter
@Setter
public class Notification
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;

  @Column(nullable = false, unique = true)
  private String eventId;

  @Column(nullable = false)
  private String targetRole;

  @Column(nullable = false)
  private String message;

  private long projectId;
  private boolean read;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  private Long actorId;

}
