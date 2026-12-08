package ro.uvt.sp.project.frontend.client;

/**
 * Runtime exception raised when a REST API call from the Vaadin frontend fails.
 */
public class ApiClientException extends RuntimeException {

    private final int statusCode;

    public ApiClientException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public ApiClientException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
