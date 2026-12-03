package dk.via.solutec.Model;

import dk.via.solutec.Model.Project.StageStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemTest {

    private Step step(String title, StageStatus stage) {
        return new Step(title, "description", false, stage, Role.WORKSHOP, null, List.of(), null);
    }

    @Test
    @DisplayName("ITM_M01 Zero: an item with no steps has an empty workflow")
    void newItem_noSteps_emptyWorkflow() {
        Item item = new Item("Solar panel", new Date(), List.of());

        assertTrue(item.getItemWorkflow().isEmpty());
    }

    @Test
    @DisplayName("ITM_M02 One: an item with one step keeps that step")
    void newItem_oneStep_keepsIt() {
        Step order = step("Order panels", StageStatus.BUILDING);

        Item item = new Item("Solar panel", new Date(), List.of(order));

        assertEquals(List.of(order), item.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_M03 Many: the workflow is sorted by stage, whatever order the steps come in")
    void newItem_manySteps_sortedByStage() {
        Step install = step("Install", StageStatus.INSTALL);
        Step plan = step("Measure roof", StageStatus.PLANNING_AND_BUDGET);
        Step build = step("Build frame", StageStatus.BUILDING);

        Item item = new Item("Solar panel", new Date(), List.of(install, plan, build));

        assertEquals(List.of(plan, build, install), item.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_M04 Boundary: steps in the same stage keep their original order")
    void newItem_sameStage_keepsOriginalOrder() {
        Step first = step("First", StageStatus.BUILDING);
        Step second = step("Second", StageStatus.BUILDING);

        Item item = new Item("Solar panel", new Date(), List.of(first, second));

        assertEquals(List.of(first, second), item.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_M05 Interface: setting a new workflow replaces the old one")
    void setItemWorkflow_replacesOldSteps() {
        Item item = new Item("Solar panel", new Date(), List.of(step("Old", StageStatus.BUILDING)));
        Step fresh = step("New", StageStatus.CLOSURE);

        item.setItemWorkflow(List.of(fresh));

        assertEquals(List.of(fresh), item.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_M06 Exceptions: a step without a stage cannot be sorted")
    void newItem_stepWithoutStage_throws() {
        Step noStage = step("No stage", null);
        Step building = step("Build", StageStatus.BUILDING);

        assertThrows(NullPointerException.class,
                () -> new Item("Solar panel", new Date(), List.of(noStage, building)));
    }
}
