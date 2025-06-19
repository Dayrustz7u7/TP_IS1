package ar.uba.fi.ingsoft1.todo_template.Service;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.*;

class TestEmailService {

    @Test
    void testSendEmail() {
        // Mock del JavaMailSender
        JavaMailSender mailSenderMock = Mockito.mock(JavaMailSender.class);

        // Instancia del servicio con el mock
        EmailService emailService = new EmailService(mailSenderMock);

        // Datos de prueba
        String to = "test@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        // Llamada al método
        emailService.send(to, subject, body);

        // Verificación de que el método send fue llamado con el mensaje correcto
        verify(mailSenderMock, times(1)).send(argThat((SimpleMailMessage message) ->
                message.getTo()[0].equals(to) &&
                        message.getSubject().equals(subject) &&
                        message.getText().equals(body)
        ));
    }
}