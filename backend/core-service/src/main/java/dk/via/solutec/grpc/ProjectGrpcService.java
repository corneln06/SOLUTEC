package dk.via.solutec.grpc;

import com.solutec.core.grpc.GetProjectRequest;
import com.solutec.core.grpc.GetProjectsRequest;
import com.solutec.core.grpc.GetProjectsResponse;
import com.solutec.core.grpc.ProjectServiceGrpc;
import com.solutec.core.grpc.ProjectSummary;
import dk.via.solutec.Model.Project.Project;
import dk.via.solutec.Repository.ProjectRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.HashMap;
import java.util.Map;

@GrpcService
public class ProjectGrpcService extends ProjectServiceGrpc.ProjectServiceImplBase {

    private final ProjectRepository projectRepository;

    public ProjectGrpcService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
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
}