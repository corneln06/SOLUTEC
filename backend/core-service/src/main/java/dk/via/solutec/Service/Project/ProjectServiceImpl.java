package dk.via.solutec.Service.Project;

import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.DTOs.Project.CreateProjectDto;
import dk.via.solutec.DTOs.Project.UpdateProjectDto;
import dk.via.solutec.Model.*;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Project.AfterServiceState;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Repository.EmployeeRepository;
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
    private final EmployeeRepository employeeRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, LocationRepository locationRepository,
        ItemRepository itemRepository, EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.locationRepository = locationRepository;
        this.itemRepository = itemRepository;
        this.employeeRepository = employeeRepository;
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

    @Override
    @Transactional
    public Project completeStep(Long projectId, Long stepId, Long employeeId) {
        Project project = getProjectById(projectId);
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        for (ProjectItem item : project.getItems()) {
            List<ProjectStep> steps = item.getSteps();
            for (int i = 0; i < steps.size(); i++) {
                ProjectStep step = steps.get(i);
                if (!step.getId().equals(stepId)) {
                    continue;
                }
                if (Boolean.TRUE.equals(step.getIsCompleted())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This step is already completed.");
                }
                for (int j = 0; j < i; j++) {
                    if (!Boolean.TRUE.equals(steps.get(j).getIsCompleted())) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Previous steps must be completed first.");
                    }
                }
                if (employee.getRole() != Role.ADMIN && employee.getRole() != step.getRoleAssigned()) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only complete steps assigned to your role.");
                }

                step.setIsCompleted(true);
                step.setCompletedAt(new Date());
                step.setCompletedBy(employee.getUserName());
                return projectRepository.save(project);
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found");
    }
}