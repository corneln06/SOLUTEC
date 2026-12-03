package dk.via.solutec.Repository;

import dk.via.solutec.Model.Step;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StepRepository extends JpaRepository<Step, Long> {

    boolean existsStepByTitle(String title);
}
