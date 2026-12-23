package central.qa.backend.dto;

public class ResponseWrapperDTO {
    private ResponseTransactionStatusDTO<?> response;

    public ResponseTransactionStatusDTO<?> getResponse() {
        return response;
    }
    public void setResponse(ResponseTransactionStatusDTO<?> response) {
        this.response = response;
    }
}
