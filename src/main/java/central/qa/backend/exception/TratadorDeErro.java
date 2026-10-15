package central.qa.backend.exception;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice 
public class TratadorDeErro {

    @ExceptionHandler (NaoEncontradoException.class)
    public ResponseEntity<ErroAPI> tratarErroNaoEncontrado(Exception ex) {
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
           return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroAPI(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Requisição inválida",
            ex.getMessage(),
            req.getRequestURI(),
            List.of()
        ));
    }

    @ExceptionHandler (AcessoNegadoException.class)
    public ResponseEntity<ErroAPI> unathorized(Exception ex, HttpServletRequest req) {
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

    