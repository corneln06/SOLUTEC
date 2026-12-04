package dk.via.solutec.Service.Item;

import dk.via.solutec.DTOs.Item.CreateItemDto;
import dk.via.solutec.DTOs.Item.UpdateItemDto;
import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;
import dk.via.solutec.Repository.ItemRepository;
import dk.via.solutec.Repository.StepRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private StepRepository stepRepository;

    private ItemServiceImpl itemService;

    @BeforeEach
    void setUp() {
        itemService = new ItemServiceImpl(itemRepository, stepRepository);
    }

    private Step step(Long id, String title, StageStatus stage) {
        Step step = new Step(title, "description", false, stage, Role.WORKSHOP, null, List.of(), null);
        step.setId(id);
        return step;
    }

    private Item item(Long id, String name, List<Step> steps) {
        Item item = new Item(name, new Date(), steps);
        item.setId(id);
        return item;
    }

    private void saveReturnsWhatItGets() {
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HttpStatusCode statusOf(Executable action) {
        return assertThrows(ResponseStatusException.class, action).getStatusCode();
    }

    @Test
    @DisplayName("ITM_S01 Zero: no items gives an empty list")
    void getAllItems_none_returnsEmptyList() {
        when(itemRepository.findAll()).thenReturn(List.of());

        assertTrue(itemService.getAllItems().isEmpty());
    }

    @Test
    @DisplayName("ITM_S02 Zero: an item without steps is rejected")
    void addItem_emptyWorkflow_returnsBadRequest() {
        CreateItemDto request = new CreateItemDto("Solar panel", new Date(), List.of());

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> itemService.addItem(request)));
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    @DisplayName("ITM_S03 Zero: an item without a name is rejected")
    void addItem_emptyName_returnsBadRequest() {
        CreateItemDto request = new CreateItemDto("", new Date(), List.of(1L));

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> itemService.addItem(request)));
    }

    @Test
    @DisplayName("ITM_S04 Zero: an item without a date gets today's date")
    void addItem_noDate_usesToday() {
        when(itemRepository.existsItemByName("Solar panel")).thenReturn(false);
        when(stepRepository.findById(1L)).thenReturn(Optional.of(step(1L, "Build", StageStatus.BUILDING)));
        saveReturnsWhatItGets();

        Item created = itemService.addItem(new CreateItemDto("Solar panel", null, List.of(1L)));

        assertNotNull(created.getDateAdded());
    }

    @Test
    @DisplayName("ITM_S05 One: an item with one step is saved")
    void addItem_oneStep_savesIt() {
        Step build = step(1L, "Build", StageStatus.BUILDING);
        when(itemRepository.existsItemByName("Solar panel")).thenReturn(false);
        when(stepRepository.findById(1L)).thenReturn(Optional.of(build));
        saveReturnsWhatItGets();

        Item created = itemService.addItem(new CreateItemDto("Solar panel", new Date(), List.of(1L)));

        assertEquals("Solar panel", created.getName());
        assertEquals(List.of(build), created.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_S06 One: an existing item is found by id")
    void getItemById_existing_returnsIt() {
        Item panel = item(1L, "Solar panel", List.of());
        when(itemRepository.findById(1L)).thenReturn(Optional.of(panel));

        assertSame(panel, itemService.getItemById(1L));
    }

    @Test
    @DisplayName("ITM_S07 One: an existing item is deleted")
    void deleteItem_existing_deletesIt() {
        when(itemRepository.existsById(1L)).thenReturn(true);

        itemService.deleteItem(1L);

        verify(itemRepository).deleteById(1L);
    }

    @Test
    @DisplayName("ITM_S08 Many: an item with several steps gets them sorted by stage")
    void addItem_manySteps_sortedByStage() {
        Step install = step(1L, "Install", StageStatus.INSTALL);
        Step plan = step(2L, "Measure", StageStatus.PLANNING_AND_BUDGET);
        when(itemRepository.existsItemByName("Solar panel")).thenReturn(false);
        when(stepRepository.findById(1L)).thenReturn(Optional.of(install));
        when(stepRepository.findById(2L)).thenReturn(Optional.of(plan));
        saveReturnsWhatItGets();

        Item created = itemService.addItem(new CreateItemDto("Solar panel", new Date(), List.of(1L, 2L)));

        assertEquals(List.of(plan, install), created.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_S09 Boundary: a name with only spaces is rejected")
    void addItem_blankName_returnsBadRequest() {
        CreateItemDto request = new CreateItemDto("   ", new Date(), List.of(1L));

        assertEquals(HttpStatus.BAD_REQUEST, statusOf(() -> itemService.addItem(request)));
    }

    @Test
    @DisplayName("ITM_S10 Boundary: updating without a date keeps the old date")
    void updateItem_noDate_keepsOldDate() {
        Item existing = item(1L, "Solar panel", List.of(step(1L, "Build", StageStatus.BUILDING)));
        Date oldDate = existing.getDateAdded();
        when(itemRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(stepRepository.findById(1L)).thenReturn(Optional.of(step(1L, "Build", StageStatus.BUILDING)));

        Item updated = itemService.updateItem(1L, new UpdateItemDto("Solar panel", null, List.of(1L)));

        assertSame(oldDate, updated.getDateAdded());
    }

    @Test
    @DisplayName("ITM_S11 Interface: updating an item changes its name and replaces its steps")
    void updateItem_existing_replacesNameAndSteps() {
        Item existing = item(1L, "Solar panel", List.of(step(1L, "Old step", StageStatus.BUILDING)));
        Step fresh = step(2L, "New step", StageStatus.CLOSURE);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(stepRepository.findById(2L)).thenReturn(Optional.of(fresh));

        Item updated = itemService.updateItem(1L, new UpdateItemDto("Wind turbine", null, List.of(2L)));

        assertEquals("Wind turbine", updated.getName());
        assertEquals(List.of(fresh), updated.getItemWorkflow());
    }

    @Test
    @DisplayName("ITM_S12 Exceptions: an item name that already exists gives 409")
    void addItem_duplicateName_returnsConflict() {
        when(itemRepository.existsItemByName("Solar panel")).thenReturn(true);
        CreateItemDto request = new CreateItemDto("Solar panel", new Date(), List.of(1L));

        assertEquals(HttpStatus.CONFLICT, statusOf(() -> itemService.addItem(request)));
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    @DisplayName("ITM_S13 Exceptions: a step id that does not exist gives 404")
    void addItem_unknownStep_returnsNotFound() {
        when(itemRepository.existsItemByName("Solar panel")).thenReturn(false);
        when(stepRepository.findById(99L)).thenReturn(Optional.empty());
        CreateItemDto request = new CreateItemDto("Solar panel", new Date(), List.of(99L));

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> itemService.addItem(request)));
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    @DisplayName("ITM_S14 Exceptions: an unknown item id gives 404")
    void getItemById_unknown_returnsNotFound() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> itemService.getItemById(99L)));
    }

    @Test
    @DisplayName("ITM_S15 Exceptions: deleting an unknown item gives 404")
    void deleteItem_unknown_returnsNotFound() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, statusOf(() -> itemService.deleteItem(99L)));
        verify(itemRepository, never()).deleteById(anyLong());
    }
}
