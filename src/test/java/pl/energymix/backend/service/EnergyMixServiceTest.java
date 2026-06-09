package pl.energymix.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import pl.energymix.backend.dto.CarbonIntensityResponse;
import pl.energymix.backend.dto.DataBlock;
import pl.energymix.backend.dto.GenerationMix;
import pl.energymix.backend.dto.OptimalChargingWindowDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnergyMixServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EnergyMixService energyMixService;

    @Test
    void getOptimalChargingWindow_shouldReturnBestWindow() {
        CarbonIntensityResponse mockResponse = new CarbonIntensityResponse();

        DataBlock block1 = createDataBlock("2026-06-09T10:00Z", "2026-06-09T10:30Z", "coal", 100.0);
        DataBlock block2 = createDataBlock("2026-06-09T10:30Z", "2026-06-09T11:00Z", "wind", 80.0);
        DataBlock block3 = createDataBlock("2026-06-09T11:00Z", "2026-06-09T11:30Z", "gas", 100.0);

        mockResponse.setData(List.of(block1, block2, block3));
        when(restTemplate.getForObject(anyString(), eq(CarbonIntensityResponse.class), anyString(), anyString()))
                .thenReturn(mockResponse);

        OptimalChargingWindowDto result = energyMixService.getOptimalChargingWindow(1);

        assertNotNull(result);
        assertEquals("2026-06-09T10:00Z", result.getStartTime());
        assertEquals("2026-06-09T11:00Z", result.getEndTime());
        assertEquals(40.0, result.getAverageCleanEnergyPercentage());
    }

    @Test
    void getOptimalChargingWindow_shouldThrowExceptionForInvalidHours() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            energyMixService.getOptimalChargingWindow(7);
        });

        assertEquals("Długość okna musi wynosić od 1 do 6 godzin.", exception.getMessage());
    }

    private DataBlock createDataBlock(String from, String to, String fuel, double percentage) {
        DataBlock block = new DataBlock();
        block.setFrom(from);
        block.setTo(to);
        GenerationMix mix = new GenerationMix();
        mix.setFuel(fuel);
        mix.setPerc(percentage);
        block.setGenerationmix(List.of(mix));
        return block;
    }
}