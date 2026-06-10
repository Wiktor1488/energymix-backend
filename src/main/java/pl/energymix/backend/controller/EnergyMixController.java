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
    // Zwraca zagregowane podsumowanie dla 3 najbliższych dni
    @GetMapping("/summary")
    public List<DailyEnergyMixDto> getEnergyMixSummary() {
        return energyMixService.getThreeDaysSummary();
    }
    // Wyznacza najbardziej ekologiczne okno czasowe dla podanej liczny godzin
    @GetMapping("/optimal-window")
    public OptimalChargingWindowDto getOptimalWindow(@RequestParam int hours) {
        return energyMixService.getOptimalChargingWindow(hours);
    }
}