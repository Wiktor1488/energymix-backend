package pl.energymix.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pl.energymix.backend.dto.*;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EnergyMixService {

    private final RestTemplate restTemplate;
    // Adres URL zewnętrznego API
    private static final String API_URL = "https://api.carbonintensity.org.uk/generation/{from}/{to}";
    // Definicja źródeł energii
    private static final Set<String> CLEAN_ENERGY_SOURCES = Set.of(
            "biomass", "nuclear", "hydro", "wind", "solar"
    );

    public EnergyMixService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    // Bezpośrednie zapytanie HTTP GET do zewnętrznego API
    public CarbonIntensityResponse getRawEnergyMix(String from, String to) {
        return restTemplate.getForObject(API_URL, CarbonIntensityResponse.class, from, to);
    }

    public List<DailyEnergyMixDto> getThreeDaysSummary() {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime start = now.truncatedTo(ChronoUnit.DAYS);
        ZonedDateTime end = start.plusDays(3);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'");
        String fromStr = start.format(formatter);
        String toStr = end.format(formatter);

        CarbonIntensityResponse response = getRawEnergyMix(fromStr, toStr);
        if (response == null || response.getData() == null) {
            return Collections.emptyList();
        }

        String todayStr = ZonedDateTime.now(java.time.ZoneId.of("Europe/Warsaw"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Map<String, List<DataBlock>> groupedByDate = response.getData().stream()
                .filter(block -> block.getFrom().substring(0, 10).compareTo(todayStr) >= 0)
                .collect(Collectors.groupingBy(block -> block.getFrom().substring(0, 10)));

        List<DailyEnergyMixDto> result = new ArrayList<>();

        // Przetwarzanie grup dla poszczególnych dni kalendarzowych
        for (Map.Entry<String, List<DataBlock>> entry : groupedByDate.entrySet()) {
            String date = entry.getKey();
            List<DataBlock> blocks = entry.getValue();

            Map<String, Double> fuelSum = new HashMap<>();
            int intervalsCount = blocks.size();

            // Sumowanie wartości procentowej dla każdego rodzaju paliwa
            for (DataBlock block : blocks) {
                for (GenerationMix mix : block.getGenerationmix()) {
                    fuelSum.put(mix.getFuel(), fuelSum.getOrDefault(mix.getFuel(), 0.0) + mix.getPerc());
                }
            }

            List<GenerationMix> averageMixList = new ArrayList<>();
            double cleanEnergySum = 0.0;

            // Wyliczanie średniej arytmetycznej dla każdego paliwa
            for (Map.Entry<String, Double> fuelEntry : fuelSum.entrySet()) {
                double avgPerc = fuelEntry.getValue() / intervalsCount;

                GenerationMix avgMix = new GenerationMix();
                avgMix.setFuel(fuelEntry.getKey());
                avgMix.setPerc(Math.round(avgPerc * 100.0) / 100.0);
                averageMixList.add(avgMix);

                if (CLEAN_ENERGY_SOURCES.contains(fuelEntry.getKey())) {
                    cleanEnergySum += avgMix.getPerc();
                }
            }

            DailyEnergyMixDto dailyDto = new DailyEnergyMixDto();
            dailyDto.setDate(date);
            dailyDto.setAverageMix(averageMixList);
            dailyDto.setCleanEnergyPercentage(Math.round(cleanEnergySum * 100.0) / 100.0);

            result.add(dailyDto);
        }

        result.sort(Comparator.comparing(DailyEnergyMixDto::getDate));
        // Obcięcie listy do dokładnie 3 dni (dzisiaj, jutro, pojutrze)
        return result.stream()
                .limit(3)
                .collect(Collectors.toList());
    }

    // Algorytm szukający najlepszego czasu na ładowanie
    public OptimalChargingWindowDto getOptimalChargingWindow(int hours) {
        if (hours < 1 || hours > 6) {
            throw new IllegalArgumentException("Długość okna musi wynosić od 1 do 6 godzin.");
        }

        int requiredIntervals = hours * 2;

        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime end = now.plusDays(2);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'");
        String fromStr = now.format(formatter);
        String toStr = end.format(formatter);

        CarbonIntensityResponse response = getRawEnergyMix(fromStr, toStr);
        if (response == null || response.getData() == null || response.getData().size() < requiredIntervals) {
            return null;
        }

        String todayStr = ZonedDateTime.now(java.time.ZoneId.of("Europe/Warsaw"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Map<String, List<DataBlock>> groupedByDate = response.getData().stream()
                .filter(block -> block.getFrom().substring(0, 10).compareTo(todayStr) >= 0)
                .collect(Collectors.groupingBy(block -> block.getFrom().substring(0, 10)));

        List<DailyEnergyMixDto> result = new ArrayList<>();

        List<DataBlock> blocks = response.getData();
        double maxCleanEnergyAvg = -1.0;
        OptimalChargingWindowDto bestWindow = null;

        for (int i = 0; i <= blocks.size() - requiredIntervals; i++) {
            double currentWindowCleanEnergySum = 0;

            for (int j = 0; j < requiredIntervals; j++) {
                DataBlock block = blocks.get(i + j);
                double blockCleanEnergy = block.getGenerationmix().stream()
                        .filter(mix -> CLEAN_ENERGY_SOURCES.contains(mix.getFuel()))
                        .mapToDouble(GenerationMix::getPerc)
                        .sum();
                currentWindowCleanEnergySum += blockCleanEnergy;
            }

            double currentWindowAvg = currentWindowCleanEnergySum / requiredIntervals;

            if (currentWindowAvg > maxCleanEnergyAvg) {
                maxCleanEnergyAvg = currentWindowAvg;
                bestWindow = new OptimalChargingWindowDto();
                bestWindow.setStartTime(blocks.get(i).getFrom());
                bestWindow.setEndTime(blocks.get(i + requiredIntervals - 1).getTo());
                bestWindow.setAverageCleanEnergyPercentage(Math.round(currentWindowAvg * 100.0) / 100.0);
            }
        }

        return bestWindow;
    }
}