package pl.energymix.backend.dto;
import lombok.Data;
import java.util.List;

@Data
public class CarbonIntensityResponse {
    private List<DataBlock> data;
}