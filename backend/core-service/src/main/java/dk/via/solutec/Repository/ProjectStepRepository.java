package dk.via.solutec.Repository;

import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectStepRepository extends JpaRepository<ProjectStep, Long> {
    List<ProjectStep> getAllByProvider(Provider provider);
}
