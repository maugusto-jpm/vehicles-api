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

}
