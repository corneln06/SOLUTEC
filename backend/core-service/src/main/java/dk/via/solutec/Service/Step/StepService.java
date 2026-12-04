package dk.via.solutec.Service.Step;

import dk.via.solutec.DTOs.Step.CreateStepDto;
import dk.via.solutec.Model.Step;

import java.util.List;

public interface StepService {

    List<Step> getAllSteps();
    Step getStepById(Long id);
    Step addStep(CreateStepDto request);
    Step updateStep(Long id, CreateStepDto request);
    void deleteStep(Long id);
}
