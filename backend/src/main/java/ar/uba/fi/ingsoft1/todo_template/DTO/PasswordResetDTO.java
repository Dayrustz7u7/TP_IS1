package ar.uba.fi.ingsoft1.todo_template.DTO;

public class PasswordResetDTO {
    private String token;
    private String newPassword;

    public PasswordResetDTO() {}

    public PasswordResetDTO(String token, String newPassword) {
        this.token = token;
        this.newPassword = newPassword;
    }

    public String getToken() {
        return token;
    }

    public String getNewPassword() {
        return newPassword;
    }
}
