package dk.via.solutec.Service.Item;

import dk.via.solutec.DTOs.Item.CreateItemDto;
import dk.via.solutec.DTOs.Item.UpdateItemDto;
import dk.via.solutec.Model.Item;

import java.util.List;

public interface ItemService {

    List<Item> getAllItems();
    Item getItemById(Long id);
    Item addItem(CreateItemDto request);
    Item updateItem(Long id, UpdateItemDto request);
    void deleteItem(Long id);
    List<Item> getAllTemplates();
}
