package dk.via.solutec.Service.Project;

import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.DTOs.Project.CreateProjectDto;
import dk.via.solutec.DTOs.Project.ProjectSummaryDto;
import dk.via.solutec.DTOs.Project.UpdateProjectDto;
import dk.via.solutec.Model.*;
import dk.via.solutec.Model.Project.AfterServiceState;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Repository.ItemRepository;
import dk.via.solutec.Repository.LocationRepository;
import dk.via.solutec.Repository.ProjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final LocationRepository locationRepository;
    private final ItemRepository itemRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, LocationRepository locationRepository, ItemRepository itemRepository) {
        this.projectRepository = projectRepository;
        this.locationRepository = locationRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional
    public Project createProject(CreateProjectDto request) {
        Date start = request.projectStart() != null ? request.projectStart() : new Date();
        if (!request.projectDeadline().after(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deadline must be a future date.");
        }
        Location location = locationRepository.findById(request.location())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));

        Project project = new Project();
        project.setName(request.name());
        project.setPhone(request.phone());
        project.setEmail(request.email());
        project.setAddress(request.address());
        project.setLocation(location);
        project.setProjectStart(start);
        project.setProjectDeadline(request.projectDeadline());
        project.setIsAfterSale(Boolean.TRUE.equals(request.isAfterSale()));

        if (Boolean.TRUE.equals(project.getIsAfterSale())) {
            project.setState(new AfterServiceState());
        }

        if (request.items() != null) {
            for (CreateProjectItemDto itemRequest : request.items()) {
                project.getItems().add(toProjectItem(itemRequest));
            }
        }

        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project addItem(Long projectId, CreateProjectItemDto request) {
        Project project = getProjectById(projectId);
        project.getItems().add(toProjectItem(request));
        return projectRepository.save(project);
    }

    private ProjectItem toProjectItem(CreateProjectItemDto request) {
        Item item = itemRepository.findById(request.itemId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        ProjectItem projectItem = new ProjectItem();
        projectItem.setItem(item);
        projectItem.setAmount(request.amount());
        projectItem.setDateAdded(new Date());

        for (Step step : item.getItemWorkflow()) {
            projectItem.getSteps().add(new ProjectStep(step));
        }
        return projectItem;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectDeadline"));
    }

    @Override
    @Transactional
    public List<ProjectSummaryDto> getProjectSummaries() {
        return projectRepository.findAll(Sort.by("projectDeadline")).stream()
            .map(this::toSummary)
            .toList();
    }

    private ProjectSummaryDto toSummary(Project project) {
        List<ProjectStep> steps = project.getItems().stream()
            .flatMap(item -> item.getSteps().stream())
            .toList();

        long stepsDone = steps.stream()
            .filter(step -> Boolean.TRUE.equals(step.getIsCompleted()))
            .count();

        String locationName = project.getLocation() != null ? project.getLocation().getLocation() : null;

        return new ProjectSummaryDto(
            project.getId(),
            project.getName(),
            locationName,
            project.getProjectDeadline(),
            project.getIsAfterSale(),
            project.getStage(),
            stepsDone,
            (long) steps.size());
    }

    @Override
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    @Transactional
    @Override
    public Project updateProject(Long id, UpdateProjectDto request) {
        Project project = getProjectById(id);
        Date start = request.projectStart() != null ? request.projectStart() : project.getProjectStart();
        if (!request.projectDeadline().after(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deadline must be after the start date.");
        }
        Location location = locationRepository.findById(request.location())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));

        project.setName(request.name());
        project.setPhone(request.phone());
        project.setEmail(request.email());
        project.setAddress(request.address());
        project.setLocation(location);
        project.setProjectStart(start);
        project.setProjectDeadline(request.projectDeadline());
        if (request.isAfterSale() != null) {
            project.setIsAfterSale(request.isAfterSale());
        }

        return projectRepository.save(project);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = getProjectById(id);
        projectRepository.delete(project);
    }

    @Override
    @Transactional
    public Project nextStage(Long id) {
        Project project = getProjectById(id);
        try {
            project.nextStage();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project previousStage(Long id) {
        Project project = getProjectById(id);
        try {
            project.previousStage();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return projectRepository.save(project);
    }
}