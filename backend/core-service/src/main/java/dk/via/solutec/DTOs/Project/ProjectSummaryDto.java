package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.Model.Project.StageStatus;

import java.util.Date;

/**
 * One project card on the dashboard.
 * Built directly by a single query in ProjectRepository.findSummaries(),
 * so loading the dashboard does not load every item and step of every project.
 */
public record ProjectSummaryDto(
        Long id,
        String name,
        String location,
        @JsonFormat(pattern = "dd-MM-yyyy") Date projectDeadline,
        Boolean isAfterSale,
        StageStatus stage,
        Long stepsDone,
        Long stepsTotal
) {}
