package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Project.CompleteStepDto;
import dk.via.solutec.DTOs.Project.CreateProjectDto;
import dk.via.solutec.DTOs.Project.ProjectDetailsDto;
import dk.via.solutec.DTOs.Project.ProjectSummaryDto;
import dk.via.solutec.DTOs.Project.UpdateProjectDto;
import dk.via.solutec.Messaging.EventPublisher;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.DTOs.Project.UpdateProjectItemDto;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Model.ProjectStep;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Repository.EmployeeRepository;
import dk.via.solutec.Service.Project.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import dk.via.solutec.DTOs.Project.UpdateProjectStepDto;

import java.net.URI;
import java.security.Provider;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import dk.via.solutec.DTOs.Item.CreateProjectItemDto;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Admin: gets, creates, edits and remove projects")
public class ProjectController {

    private final ProjectService projectService;
    private final EventPublisher eventPublisher;
    private final EmployeeRepository employeeRepository;

    @Operation(summary = "Get all projects as dashboard cards, sorted by deadline")
    @GetMapping
    public List<ProjectSummaryDto> getAll() {
        return projectService.getProjectSummaries();
    }


    @Operation(summary = "Get one project with its items and steps")
    @GetMapping("/{id}")
    public ProjectDetailsDto getById(@PathVariable Long id) {
        return ProjectDetailsDto.from(projectService.getProjectById(id));
    }

    //this is not used anywhere so i can use it to get the project by id and display it in the frontend with the details, uncomment if my idea doesnt work
//    @Operation(summary = "Get one project")
//    @GetMapping("/{id}")
//    public Project getById(@PathVariable Long id) {
//        return projectService.getProjectById(id);
//    }

    @Operation(summary = "Create a project")
    @PostMapping
    public ResponseEntity<Project> create(@Valid @RequestBody CreateProjectDto request) {
        Project createdProject = projectService.createProject(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(createdProject.getId()).toUri();
        return ResponseEntity.created(location).body(createdProject);
    }

    @Operation(summary = "Update a project")
    @PutMapping("/{id}")
    public Project update(@PathVariable Long id,@Valid @RequestBody UpdateProjectDto request) {
      return projectService.updateProject(id, request);
    }

    @Operation(summary = "Add an item to a project")
    @PostMapping("/{id}/items")
    public Project addItem(@PathVariable Long id, @Valid @RequestBody CreateProjectItemDto request) {
      return projectService.addItem(id, request);
    }

    @Operation(summary = "Mark a step of the project as completed")
    @PostMapping("/{id}/steps/{stepId}/complete")
    public ProjectDetailsDto completeStep(@PathVariable Long id, @PathVariable Long stepId,
        @Valid @RequestBody CompleteStepDto request) {
        Project project = projectService.completeStep(id, stepId,
            request.employeeId());
        String who = employeeRepository.findById(request.employeeId()).map(Employee::getUserName).orElse("Someone");
        String stepCompleted = project.getItems().stream().flatMap(item -> item.getSteps().stream()).filter(step -> step.getId().equals(stepId)).map(
            ProjectStep::getTitle).findFirst().orElse("A step");
        eventPublisher.projectUpdated(project.getId(), project.getName(), stepCompleted + " was completed by " + who, request.employeeId());
        return ProjectDetailsDto.from(project);
    }

    @Operation(summary = "Update a step of the project")
    @PutMapping("/{id}/steps/{stepId}")
    public ProjectDetailsDto updateStep(@PathVariable Long id, @PathVariable Long stepId,
        @Valid @RequestBody UpdateProjectStepDto request) {
        Project project = projectService.updateStep(id, stepId, request);
        return ProjectDetailsDto.from(project);
    }

    @Operation(summary = "Update an item of the project")
    @PutMapping("/{id}/items/{projectItemId}")
    public ProjectDetailsDto updateProjectItem(@PathVariable Long id, @PathVariable Long projectItemId,
        @Valid @RequestBody UpdateProjectItemDto request) {
        return ProjectDetailsDto.from(projectService.updateProjectItem(id, projectItemId, request));
    }

    @Operation(summary = "Delete a project")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Move the project to the next stage")
    @PostMapping("/{id}/next-stage")
    public Project nextStage(@PathVariable Long id, @RequestParam(required = false) Long employeeId) {
        Project project = projectService.nextStage(id);

        eventPublisher.projectUpdated(project.getId(), project.getName(),
            "Moved to stage " + project.getStage(), employeeId);

        List<String> roles = project.getItems().stream()
            .flatMap(item -> item.getSteps().stream())
            .filter(step -> step.getStage() == project.getStage())
            .map(ProjectStep::getRoleAssigned)
            .filter(role -> role != null && role != Role.ADMIN)
            .distinct()
            .map(Enum::name)
            .toList();

        if (!roles.isEmpty()) {
            eventPublisher.projectStageChanged(project.getId(), project.getName(), project.getStage().name(),
                toLocalDate((Date) project.getProjectDeadline()), roles, employeeId);
        }

        return project;
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null
            : LocalDate.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
    }

    @Operation(summary = "Move the project to the previous stage")
    @PostMapping("/{id}/previous-stage")
    public Project previousStage(@PathVariable Long id, @RequestParam(required = false) Long employeeId) {
        Project project = projectService.previousStage(id);
        eventPublisher.projectUpdated(project.getId(), project.getName(), "Moved back to stage" + project.getStage(), employeeId);
        return project;
    }


}
