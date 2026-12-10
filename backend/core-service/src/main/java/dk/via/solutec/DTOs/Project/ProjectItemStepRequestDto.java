package dk.via.solutec.DTOs.Project;

import dk.via.solutec.Model.Project.StageStatus;
import dk.via.solutec.Model.Role;

public record ProjectItemStepRequestDto(
    Long id,
    String title,
    StageStatus stage,
    Role roleAssigned
) {}