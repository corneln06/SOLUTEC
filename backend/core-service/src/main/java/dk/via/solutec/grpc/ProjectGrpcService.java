package dk.via.solutec.grpc;

import com.solutec.core.grpc.*;
import dk.via.solutec.DTOs.Project.UpcomingDeadlineDto;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Repository.ProjectRepository;
import dk.via.solutec.Service.Project.ProjectService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.HashMap;
import java.util.Map;

@GrpcService
public class ProjectGrpcService extends ProjectServiceGrpc.ProjectServiceImplBase {

    private final ProjectRepository projectRepository;
    private final ProjectService projectService;

    public ProjectGrpcService(ProjectRepository projectRepository, ProjectService projectService) {
        this.projectRepository = projectRepository;
        this.projectService = projectService;
    }

    @Override
    public void getProject(GetProjectRequest request,
        StreamObserver<ProjectSummary> responseObserver) {
        projectRepository.findById(request.getProjectId())
            .ifPresentOrElse(
                project -> {
                    responseObserver.onNext(toSummary(project));
                    responseObserver.onCompleted();
                },
                () -> responseObserver.onError(
                    Status.NOT_FOUND
                        .withDescription("Project " + request.getProjectId() + " not found")
                        .asRuntimeException())
            );
    }

    @Override
    public void getProjects(GetProjectsRequest request,
        StreamObserver<GetProjectsResponse> responseObserver) {
        Map<Long, Project> projectsById = new HashMap<>();
        for (Project project : projectRepository.findAllById(request.getProjectIdsList())) {
            projectsById.put(project.getId(), project);
        }

        GetProjectsResponse.Builder response = GetProjectsResponse.newBuilder();
        for (long id : request.getProjectIdsList()) {
            Project project = projectsById.get(id);
            if (project != null) {
                response.addProjects(toSummary(project));
            }
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
    private ProjectSummary toSummary(Project project) {
        return ProjectSummary.newBuilder()
            .setId(project.getId())
            .setName(project.getName() == null ? "" : project.getName())
            .build();
    }
    @Override
    public void getUpcomingDeadlines(GetUpcomingDeadlinesRequest request,
        StreamObserver<GetUpcomingDeadlinesResponse> responseObserver) {
        int daysAhead = request.getDaysAhead() > 0 ? request.getDaysAhead() : 3;

        GetUpcomingDeadlinesResponse.Builder response = GetUpcomingDeadlinesResponse.newBuilder();
        for (UpcomingDeadlineDto d : projectService.getUpcomingDeadlines(daysAhead)) {
            response.addDeadlines(UpcomingDeadline.newBuilder()
                .setProjectId(d.projectId())
                .setProjectName(d.projectName())
                .setDeadline(d.deadline().toString())
                .setDaysLeft(d.daysLeft())
                .setStage(d.stage())
                .addAllRoles(d.roles()));
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}