package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Role;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;

public record UpdateProjectStepDto(
    @NotNull Long employeeId,
    String title,
    Role roleAssigned,
    @JsonFormat(pattern = "dd-MM-yyyy") Date startDate,
    List<String> arrivingAndEndDates,
    String providerName
) {}