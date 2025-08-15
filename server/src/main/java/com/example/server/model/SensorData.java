package com.example.server.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SensorData {

    private String deviceID;
    private String deviceType;
    private Double value;
    private Date timestamp;

    // Getters and Setters
}
