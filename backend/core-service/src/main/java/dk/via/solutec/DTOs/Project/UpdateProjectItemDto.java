package dk.via.solutec.DTOs.Project;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateProjectItemDto(
    @NotNull Long employeeId,
    @NotNull Long itemId,
    Integer amount,
    List<ProjectItemStepRequestDto> steps
) {}