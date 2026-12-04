package dk.via.solutec.Service.Item;

import dk.via.solutec.DTOs.Item.CreateItemDto;
import dk.via.solutec.DTOs.Item.UpdateItemDto;
import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Step;
import dk.via.solutec.Repository.ItemRepository;
import dk.via.solutec.Repository.StepRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final StepRepository stepRepository;

    @Override
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @Override
    public Item getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    @Override
    public Item addItem(CreateItemDto request) {
        if (isBlank(request.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item name is required");
        }
        if (request.itemWorkflow().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item workflow can't be empty");
        }


        if (itemRepository.existsItemByName(request.name())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A item with this name already exists");
        }

        Item item = new Item(request.name(),
                request.dateAdded() != null ? request.dateAdded() : new Date(),
                request.itemWorkflow().stream()
                    .map(id -> stepRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Step " + id + " not found")))
                    .toList(),
                request.isTemplate()
        );
        return itemRepository.save(item);
    }

    @Override
    @Transactional
    public Item updateItem(Long id, UpdateItemDto request) {
        Item existing = getItemById(id);

        List<Step> steps = request.itemWorkflow().stream()
                .map(stepId -> stepRepository.findById(stepId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Step " + stepId + " not found")))
                .toList();

        existing.setName(request.name());
        if (request.dateAdded() != null) {
            existing.setDateAdded(request.dateAdded());
        }

        existing.getItemWorkflow().clear();
        itemRepository.flush();

        existing.setItemWorkflow(steps);
        return existing;
    }

    @Override
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
        }
        itemRepository.deleteById(id);
    }

    @Override
    public List<Item> getAllTemplates() {
        return itemRepository.findAll().stream().filter(item -> item.getIsTemplate() == true).toList();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
