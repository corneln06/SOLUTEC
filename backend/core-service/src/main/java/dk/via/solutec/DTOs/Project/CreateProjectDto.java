package dk.via.solutec.DTOs.Project;

import com.fasterxml.jackson.annotation.JsonFormat;
import dk.via.solutec.DTOs.Item.CreateProjectItemDto;
import dk.via.solutec.Model.Location;
import dk.via.solutec.Model.ProjectItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;

public record CreateProjectDto(@NotBlank String name, @NotBlank String phone,  @Email String email,String address ,@NotNull String location, @NotNull @JsonFormat(pattern = "dd-MM-yyyy") Date projectStart, @NotNull @JsonFormat(pattern = "dd-MM-yyyy") Date projectDeadline, @NotNull Boolean isAfterSale, @NotEmpty List<@Valid CreateProjectItemDto> items){}
