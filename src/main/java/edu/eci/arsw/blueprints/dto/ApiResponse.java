package edu.eci.arsw.blueprints.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/**
 * Respuesta uniforme para todas las APIs del sistema
 * @param <T> Tipo de dato contenido en la respuesta
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    int status,
    String message,
    T data,
    String timestamp
) {
    
    // ========== SUCCESS RESPONSES ==========
    
    /**
     * Respuesta exitosa con datos (HTTP 200)
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "Success", data, Instant.now().toString());
    }

    /**
     * Respuesta exitosa con mensaje personalizado y datos (HTTP 200)
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(200, message, data, Instant.now().toString());
    }

    /**
     * Respuesta exitosa sin datos (HTTP 200)
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(200, message, null, Instant.now().toString());
    }

    // ========== CREATED RESPONSES ==========
    
    /**
     * Respuesta de recurso creado (HTTP 201)
     */
    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(201, "Resource created successfully", data, Instant.now().toString());
    }

    /**
     * Respuesta de recurso creado con mensaje personalizado (HTTP 201)
     */
    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(201, message, data, Instant.now().toString());
    }

    /**
     * Respuesta de recurso creado sin datos (HTTP 201)
     */
    public static <T> ApiResponse<T> created(String message) {
        return new ApiResponse<>(201, message, null, Instant.now().toString());
    }

    // ========== ACCEPTED RESPONSES ==========
    
    /**
     * Respuesta de solicitud aceptada (HTTP 202)
     */
    public static <T> ApiResponse<T> accepted(String message) {
        return new ApiResponse<>(202, message, null, Instant.now().toString());
    }

    /**
     * Respuesta de solicitud aceptada con datos (HTTP 202)
     */
    public static <T> ApiResponse<T> accepted(String message, T data) {
        return new ApiResponse<>(202, message, data, Instant.now().toString());
    }

    // ========== ERROR RESPONSES ==========
    
    /**
     * Respuesta de error (HTTP 4xx o 5xx)
     */
    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(status, message, null, Instant.now().toString());
    }

    /**
     * Respuesta de error con datos adicionales (HTTP 4xx o 5xx)
     */
    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(status, message, data, Instant.now().toString());
    }

    // ========== SPECIFIC ERROR RESPONSES ==========
    
    /**
     * Bad Request (HTTP 400)
     */
    public static <T> ApiResponse<T> badRequest(String message) {
        return new ApiResponse<>(400, message, null, Instant.now().toString());
    }

    /**
     * Not Found (HTTP 404)
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return new ApiResponse<>(404, message, null, Instant.now().toString());
    }

    /**
     * Conflict (HTTP 409)
     */
    public static <T> ApiResponse<T> conflict(String message) {
        return new ApiResponse<>(409, message, null, Instant.now().toString());
    }

    /**
     * Internal Server Error (HTTP 500)
     */
    public static <T> ApiResponse<T> internalError(String message) {
        return new ApiResponse<>(500, message, null, Instant.now().toString());
    }
}