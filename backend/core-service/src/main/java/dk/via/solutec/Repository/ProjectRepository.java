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
    List<Project> findAllByLocation(Location location);
    
}
