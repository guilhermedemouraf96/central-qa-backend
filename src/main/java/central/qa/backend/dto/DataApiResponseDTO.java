package central.qa.backend.dto;

import central.qa.backend.dto.users.UserTransactionStatusDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
public class DataApiResponseDTO<T> {
    private UserTransactionStatusDTO response;
    private T data;
}
