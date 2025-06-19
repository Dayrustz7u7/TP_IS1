package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.*;
import ar.uba.fi.ingsoft1.todo_template.Model.User;
import ar.uba.fi.ingsoft1.todo_template.Repository.UserRepository;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import ar.uba.fi.ingsoft1.todo_template.config.security.JwtUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestUserRestController {

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private UserRestController userRestController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSignUp_Success() {
        UserCreateDTO userCreateDTO = new UserCreateDTO(
                "dummyUsername",
                "dummyPassword",
                "dummyEmail@example.com",
                "dummySurname",
                "dummyGenre",
                "dummyZone",
                "25",
                "dummyPictureUrl"
        );
        TokenDTO tokenDTO = new TokenDTO("dummyToken", "refreshToken");
        when(userService.createUser(userCreateDTO)).thenReturn(Optional.of(tokenDTO));

        ResponseEntity<?> response = userRestController.signUp(userCreateDTO);

        assertEquals(201, response.getStatusCodeValue());
        assertEquals(tokenDTO, response.getBody());
    }

    @Test
    void testSignUp_Conflict() {
        UserCreateDTO userCreateDTO = new UserCreateDTO(
                "dummyUsername",
                "dummyPassword",
                "dummyEmail@example.com",
                "dummySurname",
                "dummyGenre",
                "dummyZone",
                "25",
                "dummyPictureUrl"
        );
        when(userService.createUser(userCreateDTO)).thenReturn(Optional.empty());

        ResponseEntity<?> response = userRestController.signUp(userCreateDTO);

        assertEquals(409, response.getStatusCodeValue());
    }

    @Test
    void testGetProfile_Unauthorized() {
        when(authentication.getPrincipal()).thenReturn(null);

        ResponseEntity<UserProfileDTO> response = userRestController.getProfile(authentication);

        assertEquals(401, response.getStatusCodeValue());
    }

    @Test
    void testGetProfile_Success() {
        JwtUserDetails userDetails = mock(JwtUserDetails.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.username()).thenReturn("test@example.com");
        User user = new User(
                "dummyUsername",
                "dummyPassword",
                "dummySurname",
                "dummyEmail@example.com",
                "25",
                "Male",
                "dummyZone",
                "dummyPicture.jpg"
        );
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        ResponseEntity<UserProfileDTO> response = userRestController.getProfile(authentication);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }
}