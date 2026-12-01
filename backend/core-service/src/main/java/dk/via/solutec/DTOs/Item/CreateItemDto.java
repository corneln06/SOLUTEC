package dk.via.solutec.DTOs.Item;

import dk.via.solutec.Model.Step;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;


public record CreateItemDto(@NotBlank String name, @NotNull Date dateAdded, @NotEmpty List<Long> itemWorkflow) {
}
