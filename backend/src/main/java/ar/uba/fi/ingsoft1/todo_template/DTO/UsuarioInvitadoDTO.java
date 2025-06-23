package ar.uba.fi.ingsoft1.todo_template.DTO;

import jakarta.validation.constraints.NotBlank;

public record UsuarioInvitadoDTO(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String email,
        @NotBlank String surname,
        @NotBlank String genre,
        @NotBlank String zone,
        @NotBlank String age,
        @NotBlank String picture,
        @NotBlank String invitacionToken
) {
    public UserCreateDTO toUserCreateDTO() {
        return new UserCreateDTO(
                username,
                password,
                email,
                surname,
                genre,
                zone,
                age,
                picture
        );
    }
}


