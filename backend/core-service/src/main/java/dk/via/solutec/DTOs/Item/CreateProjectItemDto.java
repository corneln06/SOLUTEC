package dk.via.solutec.DTOs.Item;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateProjectItemDto(@NotNull Long itemId, @NotNull @Positive Integer amount) {}
