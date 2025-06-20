package ar.uba.fi.ingsoft1.todo_template.DTO;

import ar.uba.fi.ingsoft1.todo_template.Model.User;

public record UserProfileDTO(
        String username,
        String surname,
        String email,
        String age,
        String genre,
        String zone,
        String picture,
        Long id
) {
    public UserProfileDTO(User user) {
        this(user.getUsername(), user.getSurname(), user.getEmail(),
                String.valueOf(user.getAge()), user.getGenre(), user.getZone(), user.getPicture(), user.getId());
    }
}
