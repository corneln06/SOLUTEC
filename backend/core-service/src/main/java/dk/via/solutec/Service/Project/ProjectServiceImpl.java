package dk.via.solutec.Service.Project;

import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.DTOs.Project.*;
import dk.via.solutec.Messaging.EventPublisher;
import dk.via.solutec.Model.*;
import dk.via.solutec.Model.Employee.Employee;
import dk.via.solutec.Model.Project.AfterServiceState;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Repository.EmployeeRepository;
import dk.via.solutec.Repository.ItemRepository;
import dk.via.solutec.Repository.LocationRepository;
import dk.via.solutec.Repository.ProjectRepository;
import dk.via.solutec.Repository.ProviderRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final LocationRepository locationRepository;
    private final ItemRepository itemRepository;
    private final EmployeeRepository employeeRepository;
    private final ProviderRepository providerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, LocationRepository locationRepository,
        ItemRepository itemRepository, EmployeeRepository employeeRepository,
        ProviderRepository providerRepository) {
        this.projectRepository = projectRepository;
        this.locationRepository = locationRepository;
        this.itemRepository = itemRepository;
        this.employeeRepository = employeeRepository;
        this.providerRepository = providerRepository;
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
        long unfinished = project.getItems().stream()
            .flatMap(item -> item.getSteps().stream())
            .filter(step -> step.getStage() == project.getStage())
            .filter(step -> !Boolean.TRUE.equals(step.getIsCompleted()))
            .count();
        if (unfinished > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "All steps of the current stage must be completed before moving to the next stage ("
                    + unfinished + " still open).");
        }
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

    private record StepPosition(List<ProjectStep> steps, int index) {
        ProjectStep step() {
            return steps.get(index);
        }
    }

    private StepPosition findStep(Project project, Long stepId) {
        for (ProjectItem item : project.getItems()) {
            List<ProjectStep> steps = item.getSteps();
            for (int i = 0; i < steps.size(); i++) {
                if (steps.get(i).getId().equals(stepId)) {
                    return new StepPosition(steps, i);
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Step not found");
    }

    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Override
    @Transactional
    public Project completeStep(Long projectId, Long stepId, Long employeeId) {
        Project project = getProjectById(projectId);
        Employee employee = findEmployee(employeeId);
        StepPosition position = findStep(project, stepId);
        ProjectStep step = position.step();

        if (Boolean.TRUE.equals(step.getIsCompleted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This step is already completed.");
        }
        if (step.getStage().ordinal() > project.getStage().ordinal()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "This step's stage has not started yet. Move the project to that stage first.");
        }
        if (employee.getRole() != Role.ADMIN && employee.getRole() != step.getRoleAssigned()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only complete steps assigned to your role.");
        }

        step.setIsCompleted(true);
        step.setCompletedAt(new Date());
        step.setCompletedBy(employee.getUserName());
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project updateStep(Long projectId, Long stepId, UpdateProjectStepDto request) {
        Project project = getProjectById(projectId);
        Employee employee = findEmployee(request.employeeId());
        StepPosition position = findStep(project, stepId);
        ProjectStep step = position.step();
        boolean isAdmin = employee.getRole() == Role.ADMIN;

        if (!isAdmin && employee.getRole() != step.getRoleAssigned()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit steps assigned to your role.");
        }

        String title = request.title() == null ? step.getTitle() : request.title().trim();
        if (title != null && !title.equals(step.getTitle())) {
            if (!isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can change the title of a step.");
            }
            if (Boolean.TRUE.equals(step.getIsCompleted())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The title of a completed step cannot be changed.");
            }
            if (title.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step name is required.");
            }
            for (ProjectStep other : position.steps()) {
                if (other != step && other.getTitle() != null && other.getTitle().trim().equalsIgnoreCase(title)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step names must be unique.");
                }
            }
        }

        Role role = request.roleAssigned() == null ? step.getRoleAssigned() : request.roleAssigned();
        if (role != step.getRoleAssigned() && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can change the role of a step.");
        }

        Provider provider = null;
        if (request.providerName() != null && !request.providerName().isBlank()) {
            provider = providerRepository.findById(request.providerName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));
        }

        step.setTitle(title);
        step.setRoleAssigned(role);
        step.setStartDate(request.startDate());
        step.setArrivingAndEndDates(parseDates(request.arrivingAndEndDates()));
        step.setProvider(provider);
        return projectRepository.save(project);
    }

    private static List<Date> parseDates(List<String> values) {
        List<Date> dates = new ArrayList<>();
        if (values == null) {
            return dates;
        }
        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
        format.setLenient(false);
        for (String value : values) {
            try {
                dates.add(format.parse(value));
            } catch (ParseException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dates must be in the format dd-MM-yyyy.");
            }
        }
        return dates;
    }

    @Override
    @Transactional
    public Project updateProjectItem(Long projectId, Long projectItemId, UpdateProjectItemDto request) {
        Project project = getProjectById(projectId);
        Employee employee = findEmployee(request.employeeId());
        if (employee.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can edit items.");
        }

        ProjectItem item = project.getItems().stream()
            .filter(i -> i.getId().equals(projectItemId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found in this project"));

        List<ProjectStep> current = item.getSteps();
        if (!current.isEmpty() && current.stream().allMatch(s -> Boolean.TRUE.equals(s.getIsCompleted()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completed items cannot be edited.");
        }

        if (request.amount() == null || request.amount() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1.");
        }

        List<ProjectItemStepRequestDto> stepRequests = request.steps() == null ? List.of() : request.steps();
        if (stepRequests.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The workflow must contain at least one step.");
        }

        Set<String> names = new HashSet<>();
        for (ProjectItemStepRequestDto stepRequest : stepRequests) {
            if (stepRequest.title() == null || stepRequest.title().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step name is required.");
            }
            if (stepRequest.stage() == null || stepRequest.roleAssigned() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each step needs a stage and a role.");
            }
            if (!names.add(stepRequest.title().trim().toLowerCase())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Step names must be unique.");
            }
        }

        boolean anyCompleted = current.stream().anyMatch(s -> Boolean.TRUE.equals(s.getIsCompleted()));
        if (!request.itemId().equals(item.getItem().getId())) {
            if (anyCompleted) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The item type can't be changed after steps have been completed.");
            }
            Item newType = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item type not found"));
            item.setItem(newType);
        }

        Map<Long, ProjectStep> stepsById = new HashMap<>();
        for (ProjectStep step : current) {
            stepsById.put(step.getId(), step);
        }

        List<ProjectStep> updated = new ArrayList<>();
        for (ProjectItemStepRequestDto stepRequest : stepRequests) {
            String title = stepRequest.title().trim();

            if (stepRequest.id() == null) {
                ProjectStep newStep = new ProjectStep();
                newStep.setTitle(title);
                newStep.setStage(stepRequest.stage());
                newStep.setRoleAssigned(stepRequest.roleAssigned());
                newStep.setIsCompleted(false);
                updated.add(newStep);
                continue;
            }

            ProjectStep existing = stepsById.get(stepRequest.id());
            if (existing == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A step does not belong to this item.");
            }

            if (Boolean.TRUE.equals(existing.getIsCompleted())) {
                String oldTitle = existing.getTitle() == null ? "" : existing.getTitle().trim();
                if (!oldTitle.equals(title)
                    || existing.getStage() != stepRequest.stage()
                    || existing.getRoleAssigned() != stepRequest.roleAssigned()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Completed steps cannot be removed, renamed or reordered.");
                }
            } else {
                existing.setTitle(title);
                existing.setStage(stepRequest.stage());
                existing.setRoleAssigned(stepRequest.roleAssigned());
            }
            updated.add(existing);
        }

        List<ProjectStep> completedBefore = current.stream()
            .filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).toList();
        List<ProjectStep> completedAfter = updated.stream()
            .filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).toList();
        if (!completedBefore.equals(completedAfter)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Completed steps cannot be removed, renamed or reordered.");
        }

        item.setAmount(request.amount());
        current.clear();
        current.addAll(updated);
        return projectRepository.save(project);
    }
    @Override
    @Transactional
    public List<UpcomingDeadlineDto> getUpcomingDeadlines(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(daysAhead);

        return projectRepository.findAll().stream()
            .map(project -> toUpcomingDeadline(project, today))
            .filter(Objects::nonNull)
            .filter(d -> !d.deadline().isBefore(today) && !d.deadline().isAfter(limit))
            .toList();
    }

    private UpcomingDeadlineDto toUpcomingDeadline(Project project, LocalDate today) {
        LocalDate deadline = toLocalDate(project.getProjectDeadline());
        if (deadline == null) return null;

        List<String> roles = project.getItems().stream()
            .flatMap(item -> item.getSteps().stream())
            .filter(step -> step.getStage() == project.getStage())
            .filter(step -> !Boolean.TRUE.equals(step.getIsCompleted()))
            .map(ProjectStep::getRoleAssigned)
            .filter(role -> role != null && role != Role.ADMIN)
            .distinct()
            .map(Enum::name)
            .toList();

        if (roles.isEmpty()) return null;

        return new UpcomingDeadlineDto(
            project.getId(),
            project.getName(),
            deadline,
            (int) ChronoUnit.DAYS.between(today, deadline), EventPublisher.stageName(project.getStage()),
            roles);
    }

    private static LocalDate toLocalDate(Date date) {
        if (date == null) return null;
        if (date instanceof java.sql.Date sqlDate) return sqlDate.toLocalDate();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}