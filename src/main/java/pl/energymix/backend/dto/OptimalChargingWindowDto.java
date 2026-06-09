package pl.energymix.backend.dto;

import lombok.Data;

@Data
public class OptimalChargingWindowDto {
    private String startTime;
    private String endTime;
    private double averageCleanEnergyPercentage;
}