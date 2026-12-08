package dk.via.solutec.Service.Step;

import dk.via.solutec.DTOs.Step.CreateStepDto;
import dk.via.solutec.DTOs.Step.UpdateStepDto;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;

import java.util.List;

public interface StepService {

    List<Step> getAllSteps();
    Step getStepById(Long id);
    Step addStep(CreateStepDto request);
    Step updateStep(Long id, UpdateStepDto request);
    void deleteStep(Long id);
    List<StageStatus> getStagesWhereRoleIsIncluded(Role role);
}
