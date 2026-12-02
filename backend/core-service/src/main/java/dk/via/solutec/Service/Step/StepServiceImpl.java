package dk.via.solutec.Service.Step;

import dk.via.solutec.DTOs.Step.CreateStepDto;
import dk.via.solutec.DTOs.Step.StepDto;
import dk.via.solutec.Model.Step;
import dk.via.solutec.Repository.StepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StepServiceImpl implements StepService {

    private final StepRepository stepRepository;

    @Override
    public List<Step> getAllSteps() {
        return stepRepository.findAll();
    }

    @Override
    public Step getStepById(Long id) {
        return stepRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found"));
    }

    @Override
    public Step addStep(CreateStepDto request) {
        if (isBlank(request.title())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step title is required");
        }
        if (isBlank(request.description())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step description is required");
        }
        if (isBlank(request.stage().toString())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step stage is required");
        }
        if (isBlank(request.roleAssigned().toString())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step responsible is required");
        }

        if (stepRepository.existsStepByTitle(request.title())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A step with this name already exists");
        }

        Step step = new Step(request.title(),
                request.description(),
                false,
                request.stage(),
                request.roleAssigned(),
                request.startDate(),
                request.arrivingAndEndDates(),
                request.provider());
        return stepRepository.save(step);
    }

    @Override
    public Step updateStep(Long id, CreateStepDto request) {
        Step existing = getStepById(id);

        existing.setTitle(request.title());
        existing.setDescription(request.description());
        existing.setIsCompleted(request.isCompleted());
        existing.setStage(request.stage());
        existing.setRoleAssigned(request.roleAssigned());
        existing.setStartDate(request.startDate());
        existing.setArrivingAndEndDates(request.arrivingAndEndDates());
        existing.setProvider(request.provider());
        return stepRepository.save(existing);
    }

    @Override
    public void deleteStep(Long id) {
        if (!stepRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found");
        }
        stepRepository.deleteById(id);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
