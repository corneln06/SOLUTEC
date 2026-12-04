package dk.via.solutec.Controller;

import dk.via.solutec.DTOs.Item.CreateItemDto;
import dk.via.solutec.DTOs.Item.ItemDto;
import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Service.Item.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@Tag(name = "Items", description = "Admin: gets, creates, edits and remove items")
public class ItemController {

  private final ItemService itemService;

  @Operation(summary = "Get all items")
  @GetMapping
  public List<Item> getAll() {
    return itemService.getAllItems();
  }

  @Operation(summary = "Get one item")
  @GetMapping("/{id}")
  public Item getById(@PathVariable Long id) {
    return itemService.getItemById(id);
  }

  @Operation(summary = "Create an item with its own workflow")
  @PostMapping
  public ResponseEntity<Item> create(@RequestBody CreateItemDto request) {
    Item created = itemService.addItem(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}").buildAndExpand(created.getId()).toUri();
    return ResponseEntity.created(location).body(created);
  }

  @Operation(summary = "Update an item")
  @PutMapping("/{id}")
  public Item update(@PathVariable Long id, @RequestBody CreateItemDto request) {
    return itemService.updateItem(id, request);
  }

  @Operation(summary = "Delete an item")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    itemService.deleteItem(id);
    return ResponseEntity.noContent().build();
  }

  @Operation(summary = "Get all templates")
  @GetMapping("/templates")
  public List<Item> getAllTemplates() {
    return itemService.getAllTemplates();
  }
}