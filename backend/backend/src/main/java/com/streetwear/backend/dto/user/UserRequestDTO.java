package com.streetwear.backend.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record UserRequestDTO (
        @NotBlank String cedula,
        @NotBlank String nombre,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotBlank String apellidos,
        @NotBlank String direccion
){
}
