package edu.eci.arsw.blueprints.model;

/**
 * Generic API response wrapper for consistent REST responses
 * 
 * @param <T> The type of data being returned
 */
public record ApiResponse<T>(
    int code,
    String message,
    T data
) {
    /**
     * Create a success response
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(200, message, data);
    }

    /**
     * Create a created response (201)
     */
    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(201, message, data);
    }

    /**
     * Create an accepted response (202)
     */
    public static <T> ApiResponse<T> accepted(String message, T data) {
        return new ApiResponse<>(202, message, data);
    }

    /**
     * Create an error response
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    /**
     * Create a not found response (404)
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return new ApiResponse<>(404, message, null);
    }

    /**
     * Create a bad request response (400)
     */
    public static <T> ApiResponse<T> badRequest(String message) {
        return new ApiResponse<>(400, message, null);
    }
}
