package com.tinnova.vehiclesapi.exceptions;

import java.time.Instant;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiError {

    private Instant timestamp = Instant.now();
    private int status;
    private String error;
    private String path;
    private List<FieldErrorDetail> details;

    public ApiError(int status, String error, String path) {
        this.status = status;
        this.error = error;
        this.path = path;
    }

    public ApiError(int status, String error, String path, List<FieldErrorDetail> details) {
        this(status, error, path);
        this.details = details;
    }

}
