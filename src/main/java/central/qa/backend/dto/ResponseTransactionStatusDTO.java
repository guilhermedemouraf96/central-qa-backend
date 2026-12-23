package central.qa.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseTransactionStatusDTO<T> {

    private boolean status;

    public boolean isStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;
    }

    private T id;

    public T getId() {
        return id;
    }
    public void setId(T id) {
        this.id = id;   
    }
}

