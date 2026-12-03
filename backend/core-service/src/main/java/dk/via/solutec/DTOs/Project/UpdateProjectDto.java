package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record UpdateProjectDto(
        @NotBlank String name,
        @NotBlank String phone,
        @NotBlank @Email String email,
        @NotBlank String location,
        @NotNull @JsonFormat(pattern = "dd-MM-yyyy") Date projectStart,
        @NotNull @JsonFormat(pattern = "dd-MM-yyyy") Date projectDeadline,
        @NotNull Boolean isAfterSale
) {}