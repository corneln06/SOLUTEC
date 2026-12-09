package dk.via.solutec.Service.Project;

import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.DTOs.Project.CreateProjectDto;
import dk.via.solutec.DTOs.Project.ProjectSummaryDto;
import dk.via.solutec.DTOs.Project.UpdateProjectDto;
import dk.via.solutec.Model.Project.Project;

import java.util.List;

public interface ProjectService {

    Project createProject(CreateProjectDto request);
    List<Project> getAllProjects();
    List<ProjectSummaryDto> getProjectSummaries();
    Project getProjectById(Long id);
    Project updateProject(Long id, UpdateProjectDto request);
    void deleteProject(Long id);
    Project nextStage(Long id);
    Project previousStage(Long id);
    Project addItem(Long projectId, CreateProjectItemDto request);
}