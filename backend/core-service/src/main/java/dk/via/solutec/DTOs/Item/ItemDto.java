package dk.via.solutec.DTOs.Item;

import dk.via.solutec.DTOs.Step.StepDto;
import dk.via.solutec.Model.Item;
import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Step;

import java.util.*;

public record ItemDto(
        Long id,
        String name,
        Date dateAdded,
        Map<StageStatus, List<StepDto>> itemWorkflow,
        Boolean isTemplate
) {
    public static ItemDto from(Item entity) {
        Map<StageStatus, List<StepDto>> byStage = new EnumMap<>(StageStatus.class);
        for (StageStatus s : StageStatus.values()) byStage.put(s, new ArrayList<>());
        for (Step step : entity.getItemWorkflow()) {
            byStage.get(step.getStage()).add(StepDto.from(step));
        }
        return new ItemDto(entity.getId(), entity.getName(), entity.getDateAdded(), byStage, entity.getIsTemplate());
    }
}
