package dk.via.solutec.Model.Project;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectStateTest {

    private Project projectAt(StageStatus stage) {
        Project project = new Project();
        project.setState(stage.toState());
        return project;
    }

    @Test
    @DisplayName("PRJ_M01 Zero: a new project starts in planning & budget")
    void newProject_startsInPlanning() {
        Project project = new Project();

        assertEquals(StageStatus.PLANNING_AND_BUDGET, project.getStage());
        assertInstanceOf(PlanningAndBudgetState.class, project.getState());
    }

    @Test
    @DisplayName("PRJ_M02 One: next stage from planning goes to building")
    void nextStage_fromPlanning_goesToBuilding() {
        Project project = new Project();

        project.nextStage();

        assertEquals(StageStatus.BUILDING, project.getStage());
        assertInstanceOf(BuildingState.class, project.getState());
    }

    @Test
    @DisplayName("PRJ_M03 One: previous stage from building goes back to planning")
    void previousStage_fromBuilding_goesToPlanning() {
        Project project = projectAt(StageStatus.BUILDING);

        project.previousStage();

        assertEquals(StageStatus.PLANNING_AND_BUDGET, project.getStage());
    }

    @Test
    @DisplayName("PRJ_M04 Many: next stage walks through all stages in the right order")
    void nextStage_manyTimes_walksThroughAllStages() {
        Project project = new Project();
        List<StageStatus> visited = new ArrayList<>();
        visited.add(project.getStage());

        for (int i = 0; i < 4; i++) {
            project.nextStage();
            visited.add(project.getStage());
        }

        assertEquals(List.of(StageStatus.values()), visited);
    }

    @Test
    @DisplayName("PRJ_M05 Many: previous stage walks all the way back to planning")
    void previousStage_manyTimes_walksBackToPlanning() {
        Project project = projectAt(StageStatus.AFTERSERVICE);

        for (int i = 0; i < 4; i++) {
            project.previousStage();
        }

        assertEquals(StageStatus.PLANNING_AND_BUDGET, project.getStage());
    }

    @Test
    @DisplayName("PRJ_M06 Boundary: going back from the first stage is not allowed")
    void previousStage_fromPlanning_throws() {
        Project project = new Project();

        assertThrows(IllegalStateException.class, project::previousStage);
        assertEquals(StageStatus.PLANNING_AND_BUDGET, project.getStage());
    }

    @Test
    @DisplayName("PRJ_M07 Boundary: going forward from the last stage is not allowed")
    void nextStage_fromAfterservice_throws() {
        Project project = projectAt(StageStatus.AFTERSERVICE);

        assertThrows(IllegalStateException.class, project::nextStage);
        assertEquals(StageStatus.AFTERSERVICE, project.getStage());
    }

    @ParameterizedTest
    @EnumSource(StageStatus.class)
    @DisplayName("PRJ_M08 Interface: every stage turns into a state with the same status")
    void toState_anyStage_matchesStatus(StageStatus stage) {
        ProjectState state = stage.toState();

        assertEquals(stage, state.getStatus());
    }

    @Test
    @DisplayName("PRJ_M09 Interface: setState also updates the stored stage")
    void setState_updatesStage() {
        Project project = new Project();

        project.setState(new ClosureState());

        assertEquals(StageStatus.CLOSURE, project.getStage());
    }
}
