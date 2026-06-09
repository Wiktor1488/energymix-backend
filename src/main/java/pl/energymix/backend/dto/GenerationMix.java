package pl.energymix.backend.dto;
import lombok.Data;

@Data
public class GenerationMix {
    private String fuel;
    private double perc;
}