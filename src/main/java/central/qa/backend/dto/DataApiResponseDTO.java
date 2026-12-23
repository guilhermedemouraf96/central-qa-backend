package central.qa.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class DataApiResponseDTO<T> {
    private ResponseTransactionStatusDTO<?> response;
    private T data;
}
