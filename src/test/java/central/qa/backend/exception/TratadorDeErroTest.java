package central.qa.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;

import central.qa.backend.controllers.users.UsersController;
import central.qa.backend.dto.users.UserRequestDTO;

class TratadorDeErroTest {

    private final TratadorDeErro errorHandler = new TratadorDeErro();

    @Test
    void naoEncontradoMapsToInternalServerErrorWithoutRequestPath() {
        ResponseEntity<ErroAPI> response =
                errorHandler.tratarErroNaoEncontrado(new NaoEncontradoException("Unexpected lookup failure"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected lookup failure", response.getBody().message());
        assertEquals("", response.getBody().path());
        assertNull(response.getBody().errorsCampo());
    }

    @Test
    void badRequestPreservesMessageAndRequestPath() {
        ResponseEntity<ErroAPI> response =
                errorHandler.badRequest(new BadRequestException("Invalid request"), request());

        assertError(response, HttpStatus.BAD_REQUEST, "Requisição inválida", "Invalid request");
    }

    @Test
    void validationErrorsReturnBadRequestWithFieldDetails() throws NoSuchMethodException {
        Method controllerMethod = UsersController.class.getMethod("cadastrarUsuarios", UserRequestDTO.class);
        MethodParameter parameter = new MethodParameter(controllerMethod, 0);
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "userRequest");
        bindingResult.addError(new FieldError("userRequest", "email", "Email inválido"));
        bindingResult.addError(new FieldError("userRequest", "name", "Nome obrigatório"));
        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ResponseEntity<ErroAPI> response = errorHandler.validation(exception, request());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("/auth/users/19", response.getBody().path());
        assertEquals(2, response.getBody().errorsCampo().size());
        assertEquals(
                List.of(
                        new ErroAPI.ErroCampo("email", "Email inválido"),
                        new ErroAPI.ErroCampo("name", "Nome obrigatório")),
                response.getBody().errorsCampo());
    }

    @Test
    void acessoNegadoMapsToUnauthorized() {
        assertError(
                errorHandler.unathorized(new AcessoNegadoException("Denied"), request()),
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "Denied");
    }

    @Test
    void forbiddenMapsToForbidden() {
        assertError(
                errorHandler.forbidden(new ForbiddenException("Forbidden"), request()),
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                "Forbidden");
    }

    @Test
    void notFoundMapsToNotFound() {
        assertError(
                errorHandler.notFound(new NotFoundException("Missing"), request()),
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                "Missing");
    }

    @Test
    void conflictMapsToConflict() {
        assertError(
                errorHandler.conflict(new ConflitoException("Duplicate"), request()),
                HttpStatus.CONFLICT,
                "Dado já existente",
                "Duplicate");
    }

    @Test
    void unprocessableEntityMapsToUnprocessableStatus() {
        assertError(
                errorHandler.unprocessableEntity(
                        new EntidadeNaoProcessavelException("Cannot process"), request()),
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Entidade não processável",
                "Cannot process");
    }

    @Test
    void manyRequestsMapsToTooManyRequests() {
        assertError(
                errorHandler.manyRequests(new ManyRequestsException("Slow down"), request()),
                HttpStatus.TOO_MANY_REQUESTS,
                "Muitas solicitações",
                "Slow down");
    }

    @Test
    void errorFieldRecordRetainsTheFieldAndMessage() {
        ErroAPI.ErroCampo fieldError = new ErroAPI.ErroCampo("email", "Email inválido");

        assertEquals("email", fieldError.campo());
        assertEquals("Email inválido", fieldError.message());
        assertNotNull(fieldError);
    }

    private void assertError(
            ResponseEntity<ErroAPI> response,
            HttpStatus expectedStatus,
            String expectedError,
            String expectedMessage) {
        assertEquals(expectedStatus, response.getStatusCode());
        assertEquals(expectedStatus.value(), response.getBody().status());
        assertEquals(expectedError, response.getBody().error());
        assertEquals(expectedMessage, response.getBody().message());
        assertEquals("/auth/users/19", response.getBody().path());
        assertEquals(List.of(), response.getBody().errorsCampo());
        assertNotNull(response.getBody().timestamp());
    }

    private MockHttpServletRequest request() {
        return new MockHttpServletRequest("GET", "/auth/users/19");
    }
}
