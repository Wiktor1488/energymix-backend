package pl.energymix.backend.dto;
import lombok.Data;
import java.util.List;

@Data
public class DataBlock {
    private String from;
    private String to;
    private List<GenerationMix> generationmix;
}