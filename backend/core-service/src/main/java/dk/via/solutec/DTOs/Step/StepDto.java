package dk.via.solutec.DTOs.Step;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Provider;
import dk.via.solutec.Model.Role;
import dk.via.solutec.Model.Step;

import java.util.Date;
import java.util.List;

public record StepDto(
        String title,
        String description,
        Boolean isCompleted,
        StageStatus stage,
        Role roleAssigned,
        Date startDate,
        List<Date> arrivingAndEndDates,
        Provider provider
) {
    public static StepDto from(Step entity) {
        return new StepDto(
                entity.getTitle(),
                entity.getDescription(),
                entity.getIsCompleted(),
                entity.getStage(),
                entity.getRoleAssigned(),
                entity.getStartDate(),
                entity.getArrivingAndEndDates(),
                entity.getProvider()
        );
    }
}
