package dk.via.solutec.grpc;

import com.solutec.core.grpc.GetProjectRequest;
import com.solutec.core.grpc.GetProjectsRequest;
import com.solutec.core.grpc.GetProjectsResponse;
import com.solutec.core.grpc.ProjectServiceGrpc;
import com.solutec.core.grpc.ProjectSummary;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class ProjectGrpcService extends ProjectServiceGrpc.ProjectServiceImplBase {

    @Override
    public void getProject(GetProjectRequest request,
                           StreamObserver<ProjectSummary> responseObserver) {
        ProjectSummary summary = fakeProject(request.getProjectId());
        responseObserver.onNext(summary);
        responseObserver.onCompleted();
    }

    @Override
    public void getProjects(GetProjectsRequest request,
                            StreamObserver<GetProjectsResponse> responseObserver) {
        GetProjectsResponse.Builder response = GetProjectsResponse.newBuilder();
        for (long id : request.getProjectIdsList()) {
            response.addProjects(fakeProject(id));
        }
        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }

    private ProjectSummary fakeProject(long id) {
        return ProjectSummary.newBuilder()
                .setId(id)
                .setName("Project " + id)
                .setClientName("Test client")
                .build();
    }
}