package dk.via.solutec.DTOs.Item;

import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemDtoTest {

    private Step step(String title, StageStatus stage) {
        return new Step(title, "description", false, stage, Role.WORKSHOP, null, List.of(), null);
    }

    @Test
    @DisplayName("ITM_D01 Zero: an item with no steps still has every stage, all empty")
    void from_noSteps_allStagesEmpty() {
        Item item = new Item("Solar panel", new Date(), List.of());

        ItemDto dto = ItemDto.from(item);

        assertEquals(StageStatus.values().length, dto.itemWorkflow().size());
        dto.itemWorkflow().values().forEach(steps -> assertTrue(steps.isEmpty()));
    }

    @Test
    @DisplayName("ITM_D02 One: one step ends up under its own stage")
    void from_oneStep_groupedUnderItsStage() {
        Item item = new Item("Solar panel", new Date(), List.of(step("Build frame", StageStatus.BUILDING)));

        ItemDto dto = ItemDto.from(item);

        assertEquals(1, dto.itemWorkflow().get(StageStatus.BUILDING).size());
        assertEquals("Build frame", dto.itemWorkflow().get(StageStatus.BUILDING).get(0).title());
    }

    @Test
    @DisplayName("ITM_D03 Many: steps are grouped per stage")
    void from_manySteps_groupedPerStage() {
        Item item = new Item("Solar panel", new Date(), List.of(
                step("Measure", StageStatus.PLANNING_AND_BUDGET),
                step("Build frame", StageStatus.BUILDING),
                step("Paint frame", StageStatus.BUILDING)));

        ItemDto dto = ItemDto.from(item);

        assertEquals(1, dto.itemWorkflow().get(StageStatus.PLANNING_AND_BUDGET).size());
        assertEquals(2, dto.itemWorkflow().get(StageStatus.BUILDING).size());
        assertTrue(dto.itemWorkflow().get(StageStatus.CLOSURE).isEmpty());
    }

    @Test
    @DisplayName("ITM_D04 Interface: id and name are copied from the item")
    void from_copiesIdAndName() {
        Item item = new Item("Solar panel", new Date(), List.of());
        item.setId(7L);

        ItemDto dto = ItemDto.from(item);

        assertEquals(7L, dto.id());
        assertEquals("Solar panel", dto.name());
    }
}
