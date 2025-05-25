package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.UserCredentials;
import jakarta.validation.constraints.NotBlank;

public record UserLoginDTO(
        @NotBlank String username,
        @NotBlank String password
) implements UserCredentials {}
