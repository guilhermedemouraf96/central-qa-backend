package central.qa.backend.dto.users;

public class UserResponseWrapper {
    private UserTransactionStatusDTO response;

    public UserTransactionStatusDTO getResponse() {
        return response;
    }
    public void setResponse(UserTransactionStatusDTO response) {
        this.response = response;
    }
}
