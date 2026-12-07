package dk.via.solutec.Service.Project;

import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.DTOs.Project.CreateProjectDto;
import dk.via.solutec.DTOs.Project.ProjectSummaryDto;
import dk.via.solutec.DTOs.Project.UpdateProjectDto;
import dk.via.solutec.Model.*;
import dk.via.solutec.Model.Project.AfterServiceState;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Model.Project.StageStatus;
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


        if(!request.projectDeadline().after(request.projectStart()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project deadline must be after start date");
        }
        Location location = locationRepository.findById(request.location())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));

        Project project = new Project();
        project.setName(request.name());
        project.setPhone(request.phone());
        project.setEmail(request.email());
        project.setAddress(request.address());
        project.setLocation(location);
        project.setProjectStart(request.projectStart());
        project.setProjectDeadline(request.projectDeadline());
        project.setIsAfterSale(request.isAfterSale());

        if (Boolean.TRUE.equals(project.getIsAfterSale())){
            project.setState(new AfterServiceState());
            project.setStage(StageStatus.AFTERSERVICE);
        }

        for(CreateProjectItemDto itemRequest : request.items()) {
            Item item = itemRepository.findById(itemRequest.itemId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

           ProjectItem projectItem = new ProjectItem();
           projectItem.setItem(item);
           projectItem.setAmount(itemRequest.amount());
           projectItem.setDateAdded(new Date());

            for(Step step : item.getItemWorkflow())
            {
                projectItem.getSteps().add(new ProjectStep(step));
            }

            project.getItems().add(projectItem);
        }

       return  projectRepository.save(project);

    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectDeadline"));
    }

    @Override
    public List<ProjectSummaryDto> getProjectSummaries() {
        return projectRepository.findSummaries();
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
        if(!request.projectDeadline().after(request.projectStart()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project deadline must be after start date");
        }
        Location location = locationRepository.findById(request.location())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));
        project.setName(request.name());
        project.setPhone(request.phone());
        project.setEmail(request.email());
        project.setLocation(location);
        project.setProjectStart(request.projectStart());
        project.setProjectDeadline(request.projectDeadline());
        project.setIsAfterSale(request.isAfterSale());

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
        }
        catch (IllegalStateException e) {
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
        }
        catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return projectRepository.save(project);
    }
}
