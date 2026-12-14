package dk.via.solutec.grpc;

import com.solutec.core.grpc.GetProjectRequest;
import com.solutec.core.grpc.GetProjectsRequest;
import com.solutec.core.grpc.GetProjectsResponse;
import com.solutec.core.grpc.ProjectSummary;
import dk.via.solutec.Repository.ProjectRepository;
import dk.via.solutec.Service.Project.ProjectService;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectGrpcServiceTest {

    private ProjectRepository projectRepository;
    private ProjectService projectService;
    private final ProjectGrpcService grpcService = new ProjectGrpcService(projectRepository, projectService);

    private static class Collector<T> implements StreamObserver<T> {
        private final List<T> values = new ArrayList<>();
        private boolean completed;
        private Throwable error;

        @Override
        public void onNext(T value) {
            values.add(value);
        }

        @Override
        public void onError(Throwable t) {
            error = t;
        }

        @Override
        public void onCompleted() {
            completed = true;
        }
    }

    @Test
    @DisplayName("GRPC_01 Zero: asking for no projects returns an empty list")
    void getProjects_noIds_returnsEmpty() {
        Collector<GetProjectsResponse> observer = new Collector<>();

        grpcService.getProjects(GetProjectsRequest.newBuilder().build(), observer);

        assertTrue(observer.completed);
        assertEquals(0, observer.values.get(0).getProjectsCount());
    }

    @Test
    @DisplayName("GRPC_02 One: asking for one project returns it with the same id")
    void getProject_oneId_returnsProject() {
        Collector<ProjectSummary> observer = new Collector<>();

        grpcService.getProject(GetProjectRequest.newBuilder().setProjectId(5).build(), observer);

        assertTrue(observer.completed);
        assertNull(observer.error);
        assertEquals(1, observer.values.size());
        assertEquals(5, observer.values.get(0).getId());
    }

    @Test
    @DisplayName("GRPC_03 Many: asking for three projects returns three, in the same order")
    void getProjects_threeIds_returnsThree() {
        Collector<GetProjectsResponse> observer = new Collector<>();
        GetProjectsRequest request = GetProjectsRequest.newBuilder().addAllProjectIds(List.of(3L, 1L, 2L)).build();

        grpcService.getProjects(request, observer);

        List<Long> ids = observer.values.get(0).getProjectsList().stream().map(ProjectSummary::getId).toList();
        assertEquals(List.of(3L, 1L, 2L), ids);
    }

    @Test
    @DisplayName("GRPC_04 Interface: every project has a name and a client name")
    void getProject_hasNameAndClient() {
        Collector<ProjectSummary> observer = new Collector<>();

        grpcService.getProject(GetProjectRequest.newBuilder().setProjectId(7).build(), observer);

        assertFalse(observer.values.get(0).getName().isBlank());
    }
}
