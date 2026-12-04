package dk.via.solutec.DTOs.Item;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Step;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;


public record CreateItemDto(@NotBlank String name, @NotNull @JsonFormat(pattern = "dd-MM-yyyy") Date dateAdded, @NotEmpty List<Long> itemWorkflow, Boolean isTemplate) {

    public CreateItemDto {
        if (isTemplate == null) isTemplate = false;
    }

    public CreateItemDto(String name, Date dateAdded, List<Long> itemWorkflow) {
        this(name, dateAdded, itemWorkflow, false);
    }
}
