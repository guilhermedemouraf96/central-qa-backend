package central.qa.backend.exception;

import java.time.Instant;
import java.util.List;

public record ErroAPI(
    Instant timestamp,
    Integer status,
    String error,
    String message,
    String path,
    List<ErroCampo> errorsCampo
) {

    public record ErroCampo(
        String campo,
        String message
    ) {}

}
