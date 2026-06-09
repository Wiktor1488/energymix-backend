package pl.energymix.backend.dto;
import lombok.Data;
import java.util.List;

@Data
public class DailyEnergyMixDto {
    private String date;
    private double cleanEnergyPercentage;
    private List<GenerationMix> averageMix;
}