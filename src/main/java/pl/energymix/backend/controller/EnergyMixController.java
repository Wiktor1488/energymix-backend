package pl.energymix.backend.controller;
import org.springframework.web.bind.annotation.*;
import pl.energymix.backend.dto.DailyEnergyMixDto;
import pl.energymix.backend.dto.OptimalChargingWindowDto;
import pl.energymix.backend.service.EnergyMixService;

import java.util.List;

@RestController
@RequestMapping("/api/energy-mix")
@CrossOrigin(origins = "*")
public class EnergyMixController {

    private final EnergyMixService energyMixService;

    public EnergyMixController(EnergyMixService energyMixService) {
        this.energyMixService = energyMixService;
    }

    @GetMapping("/summary")
    public List<DailyEnergyMixDto> getEnergyMixSummary() {
        return energyMixService.getThreeDaysSummary();
    }

    @GetMapping("/optimal-window")
    public OptimalChargingWindowDto getOptimalWindow(@RequestParam int hours) {
        return energyMixService.getOptimalChargingWindow(hours);
    }
}