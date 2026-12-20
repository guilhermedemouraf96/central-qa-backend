package central.qa.backend.exception;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice 
public class TratadorDeErro {
    
    Logger logger = LoggerFactory.getLogger(TratadorDeErro.class);

    @ExceptionHandler (NaoEncontradoException.class)
    public ResponseEntity<ErroAPI> tratarErroNaoEncontrado(Exception ex) {
        logger.error("Status Code [" + HttpStatus.INTERNAL_SERVER_ERROR + "] Erro não encontrado: {}", ex.getMessage());
        ErroAPI erroAPI = new ErroAPI(
            Instant.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Erro interno do servidor",
            ex.getMessage(),
            "",
            null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erroAPI);
    }

    
    @ExceptionHandler (BadRequestException.class)
    public ResponseEntity<ErroAPI> badRequest(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.BAD_REQUEST + "] Requisição inválida: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroAPI(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Requisição inválida",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroAPI> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ErroAPI.ErroCampo> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErroAPI.ErroCampo(error.getField(), error.getDefaultMessage()))
                .toList();
        logger.warn("Status Code [{}] Requisição inválida em {}: {} erro(s) de validação",
                HttpStatus.BAD_REQUEST, req.getRequestURI(), fieldErrors.size());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroAPI(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                "Um ou mais campos são inválidos",
                req.getRequestURI(),
                fieldErrors
        ));
    }

    @ExceptionHandler (AcessoNegadoException.class)
    public ResponseEntity<ErroAPI> unathorized(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.UNAUTHORIZED + "] Acesso negado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErroAPI(
            Instant.now(),
            HttpStatus.UNAUTHORIZED.value(),
            "Não autorizado",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

        @ExceptionHandler (ForbiddenException.class)
    public ResponseEntity<ErroAPI> forbidden(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.FORBIDDEN + "] Acesso negado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErroAPI(
            Instant.now(),
            HttpStatus.FORBIDDEN.value(),
            "Acesso negado",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    @ExceptionHandler (NotFoundException.class)
    public ResponseEntity<ErroAPI> notFound(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.NOT_FOUND + "] Recurso não encontrado: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroAPI(
            Instant.now(),
            HttpStatus.NOT_FOUND.value(),
            "Recurso não encontrado",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    @ExceptionHandler (ConflitoException.class)
    public ResponseEntity<ErroAPI> conflict(Exception ex, HttpServletRequest req) {
        logger.info("Status Code [" + HttpStatus.CONFLICT + "] Conflito: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroAPI(
            Instant.now(),
            HttpStatus.CONFLICT.value(),
            "Dado já existente",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    
    @ExceptionHandler (EntidadeNaoProcessavelException.class)
    public ResponseEntity<ErroAPI> unprocessableEntity(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.UNPROCESSABLE_ENTITY + "] Entidade não processável: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErroAPI(
            Instant.now(),
            HttpStatus.UNPROCESSABLE_ENTITY.value(),
            "Entidade não processável",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    @ExceptionHandler (ManyRequestsException.class)
    public ResponseEntity<ErroAPI> manyRequests(Exception ex, HttpServletRequest req) {
        logger.warn("Status Code [" + HttpStatus.TOO_MANY_REQUESTS + "] Muitas solicitações: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ErroAPI(
            Instant.now(),
            HttpStatus.TOO_MANY_REQUESTS.value(),
            "Muitas solicitações",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }
}

    