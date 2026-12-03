package dk.via.solutec.DTOs.Step;

import dk.via.solutec.Model.Provider;
import dk.via.solutec.Model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;

public record UpdateStepDto(@NotBlank String title, @NotBlank String description, Boolean isCompleted, @NotNull Role roleAssigned, Date startDate, List<Date> arrivingAndEndDates, Provider provider){
}

