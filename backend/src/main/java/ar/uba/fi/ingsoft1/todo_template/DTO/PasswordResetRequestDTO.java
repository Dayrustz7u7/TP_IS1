package ar.uba.fi.ingsoft1.todo_template.DTO;

public class PasswordResetRequestDTO {
    private String email;

    public PasswordResetRequestDTO() {}

    public PasswordResetRequestDTO(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
