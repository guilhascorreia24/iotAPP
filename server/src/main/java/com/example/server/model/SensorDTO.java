package com.example.server.model;

import java.util.Date;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SensorDTO(@NotBlank String deviceID,@NotBlank String deviceType,@NotNull double value, @NotNull Date timestamp ) {
    
}
