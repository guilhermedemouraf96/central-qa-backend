package central.qa.backend.dto.users;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserTransactionStatusDTO {

    private boolean status;

    public boolean isStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;
    }

    private Long id;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;   
    }
}

