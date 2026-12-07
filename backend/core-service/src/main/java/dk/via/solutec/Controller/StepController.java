package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Step.CreateStepDto;
import dk.via.solutec.DTOs.Step.UpdateStepDto;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;
import dk.via.solutec.Service.Step.StepService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/steps")
@RequiredArgsConstructor
@Tag(name = "Steps", description = "Admin: gets, creates, edits and remove steps")
public class StepController {

  private final StepService stepService;

  @Operation(summary = "Get all steps")
  @GetMapping
  public List<Step> getAll() {
    return stepService.getAllSteps();
  }

  @Operation(summary = "Get one step")
  @GetMapping("/{id}")
  public Step getById(@PathVariable Long id) {
    return stepService.getStepById(id);
  }

  @Operation(summary = "Create an step with a role responsible")
  @PostMapping
  public ResponseEntity<Step> create(@RequestBody CreateStepDto request) {
    Step created = stepService.addStep(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}").buildAndExpand(created.getId()).toUri();
    return ResponseEntity.created(location).body(created);
  }

  @Operation(summary = "Update an step")
  @PutMapping("/{id}")
  public Step update(@PathVariable Long id, @RequestBody UpdateStepDto request) {
    return stepService.updateStep(id, request);
  }

  @Operation(summary = "Delete an step")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    stepService.deleteStep(id);
    return ResponseEntity.noContent().build();
  }

  @Operation(summary = "Get stages where role is involved based on steps")
  @PostMapping("/role")
  public List<StageStatus> getStagesWhereRoleIsIncluded(@RequestBody Role role){
    return stepService.getStagesWhereRoleIsIncluded(role);
  }
}