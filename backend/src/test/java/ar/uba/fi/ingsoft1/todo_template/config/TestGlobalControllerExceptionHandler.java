package ar.uba.fi.ingsoft1.todo_template.config;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.CanchaEditException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestGlobalControllerExceptionHandler {

    private final GlobalControllerExceptionHandler handler = new GlobalControllerExceptionHandler();

    @Test
    void testHandleMethodArgumentInvalid() throws NoSuchMethodException {
        BindingResult bindingResult = Mockito.mock(BindingResult.class);

        // Obtén un método real para crear un MethodParameter válido
        Method method = GlobalControllerExceptionHandler.class.getDeclaredMethod("handleMethodArgumentInvalid", MethodArgumentNotValidException.class);
        MethodParameter methodParameter = new MethodParameter(method, 0);

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(methodParameter, bindingResult);
        ResponseEntity<String> response = handler.handleMethodArgumentInvalid(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(exception.getMessage(), response.getBody());
    }

    @Test
    void testHandleItemNotFound() {
        ItemNotFoundException exception = new ItemNotFoundException("Item not found", 42L);
        ResponseEntity<String> response = handler.handleItemNotFound(exception);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Failed to find Item not found with id 42", response.getBody());
    }


    @Test
    void testHandleAccessDenied() {
        AccessDeniedException exception = new AccessDeniedException("Access denied");
        ResponseEntity<String> response = handler.handleAccessDenied(exception);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Access denied", response.getBody());
    }

    @Test
    void testHandleFallback() {
        Throwable exception = new RuntimeException("Unexpected error");
        ResponseEntity<String> response = handler.handleFallback(exception);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("java.lang.RuntimeException Unexpected error", response.getBody());
    }

    @Test
    void testHandleCanchaEditException() {
        CanchaEditException exception = new CanchaEditException("Cannot edit cancha");
        ResponseEntity<String> response = handler.handleCanchaEditException(exception);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Cannot edit cancha", response.getBody());
    }
}