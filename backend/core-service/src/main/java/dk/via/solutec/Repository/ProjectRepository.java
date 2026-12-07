package dk.via.solutec.Repository;

import dk.via.solutec.DTOs.Project.ProjectSummaryDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Model.Project.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByName(String name);
    long countByLocation(Location location);

    // Everything the dashboard cards need, in one query: step counts are calculated in the database
    // instead of loading every item and step of every project.
    @Query("""
            SELECT new dk.via.solutec.DTOs.Project.ProjectSummaryDto(
                p.id, p.name, l.location, p.projectDeadline, p.isAfterSale, p.stage,
                SUM(CASE WHEN s.isCompleted = true THEN 1 ELSE 0 END), COUNT(s))
            FROM Project p
            JOIN p.location l
            LEFT JOIN p.items i
            LEFT JOIN i.steps s
            GROUP BY p.id, p.name, l.location, p.projectDeadline, p.isAfterSale, p.stage
            ORDER BY p.projectDeadline
            """)
    List<ProjectSummaryDto> findSummaries();
}
