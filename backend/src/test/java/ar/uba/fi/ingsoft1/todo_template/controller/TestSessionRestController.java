package ar.uba.fi.ingsoft1.todo_template.controller;

import ar.uba.fi.ingsoft1.todo_template.DTO.RefreshDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.TokenDTO;
import ar.uba.fi.ingsoft1.todo_template.DTO.UserLoginDTO;
import ar.uba.fi.ingsoft1.todo_template.Service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestSessionRestController {

    private UserService userService;
    private SessionRestController sessionRestController;

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        sessionRestController = new SessionRestController(userService);
    }

    @Test
    void testLoginSuccess() {
        UserLoginDTO userLoginDTO = new UserLoginDTO("username", "password");
        TokenDTO tokenDTO = new TokenDTO("token", "refreshToken");

        when(userService.loginUser(userLoginDTO)).thenReturn(Optional.of(tokenDTO));

        try {
            TokenDTO result = sessionRestController.login(userLoginDTO);

            assertNotNull(result);
            assertEquals("token", result.accessToken());
            verify(userService, times(1)).loginUser(userLoginDTO);
        } catch (MethodArgumentNotValidException e) {
            fail("Unexpected MethodArgumentNotValidException: " + e.getMessage());
        }
    }

    @Test
    void testLoginFailure() {
        UserLoginDTO userLoginDTO = new UserLoginDTO("username", "password");

        when(userService.loginUser(userLoginDTO)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            sessionRestController.login(userLoginDTO);
        });

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(userService, times(1)).loginUser(userLoginDTO);
    }

    @Test
    void testRefreshSuccess() {
        RefreshDTO refreshDTO = new RefreshDTO("refreshToken");
        TokenDTO tokenDTO = new TokenDTO("newToken", "newRefreshToken");

        when(userService.refresh(refreshDTO)).thenReturn(Optional.of(tokenDTO));

        try {
            TokenDTO result = sessionRestController.refresh(refreshDTO);

            assertNotNull(result);
            assertEquals("newToken", result.accessToken());
            verify(userService, times(1)).refresh(refreshDTO);
        } catch (MethodArgumentNotValidException e) {
            fail("Unexpected MethodArgumentNotValidException: " + e.getMessage());
        }
    }

    @Test
    void testRefreshFailure() {
        RefreshDTO refreshDTO = new RefreshDTO("invalidRefreshToken");

        when(userService.refresh(refreshDTO)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            sessionRestController.refresh(refreshDTO);
        });

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(userService, times(1)).refresh(refreshDTO);
    }
}