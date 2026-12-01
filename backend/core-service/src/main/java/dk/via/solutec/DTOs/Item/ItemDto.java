package dk.via.solutec.DTOs.Item;

import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Step;

import java.util.Date;
import java.util.List;

public record ItemDto(
        String name,
        Date dateAdded,
        List<Long> itemWorkflow
) {
    public static ItemDto from(Item entity) {
        return new ItemDto(
                entity.getName(),
                entity.getDateAdded(),
                entity.getItemWorkflow().stream()
                        .map(Step::getId)
                        .toList()
        );
    }
}
