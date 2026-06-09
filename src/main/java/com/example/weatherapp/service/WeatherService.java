package com.example.weatherapp.service;


import com.example.weatherapp.model.WeatherResponse;
import lombok.Getter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Getter
@Service
public class WeatherService {

    private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final WeatherResponse weatherResponse;

    public WeatherService() {
        this.weatherResponse = loadSampleWeather();
    }

    public List<HourlyForecast> getHourlyForecast(int maxEntries) {
        List<HourlyForecast> hourlyForecasts = new ArrayList<>();

        if (weatherResponse == null || weatherResponse.getHourly() == null) {
            return hourlyForecasts;
        }

        var times = weatherResponse.getHourly().getTime();
        var temperatures = weatherResponse.getHourly().getTemperature2m();
        var codes = weatherResponse.getHourly().getWeatherCode();

        if (times == null || temperatures == null || codes == null) {
            return hourlyForecasts;
        }

        int count = Math.min(maxEntries, Math.min(times.size(), Math.min(temperatures.size(), codes.size())));
        for (int i = 0; i < count; i++) {
            hourlyForecasts.add(new HourlyForecast(
                    parseDateTime(times.get(i)),
                    temperatures.get(i),
                    codes.get(i),
                    getWeatherDescription(codes.get(i))
            ));
        }

        return hourlyForecasts;
    }

    public List<DailyForecast> getDailyForecasts() {
        List<DailyForecast> dailyForecasts = new ArrayList<>();

        if (weatherResponse == null || weatherResponse.getDaily() == null) {
            return dailyForecasts;
        }

        var dates = weatherResponse.getDaily().getTime();
        var codes = weatherResponse.getDaily().getWeatherCode();

        if (dates == null || codes == null) {
            return dailyForecasts;
        }

        int count = Math.min(dates.size(), codes.size());
        for (int i = 0; i < count; i++) {
            dailyForecasts.add(new DailyForecast(dates.get(i), codes.get(i), getWeatherDescription(codes.get(i))));
        }

        return dailyForecasts;
    }

    public String getWeatherDescription(int code) {
        return switch (code) {
            case 0 -> "Clear sky";
            case 1 -> "Mainly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57 -> "Freezing drizzle";
            case 61, 63, 65 -> "Rain";
            case 66, 67 -> "Freezing rain";
            case 71, 73, 75 -> "Snow fall";
            case 77 -> "Snow grains";
            case 80, 81, 82 -> "Rain showers";
            case 95 -> "Thunderstorm";
            case 96, 99 -> "Thunderstorm with hail";
            default -> "Unknown";
        };
    }

    private WeatherResponse loadSampleWeather() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream resource = new ClassPathResource("templates/sample-weather.json").getInputStream()) {
            return mapper.readValue(resource, WeatherResponse.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private LocalDateTime parseDateTime(String text) {
        try {
            return LocalDateTime.parse(text, INPUT_FORMATTER);
        } catch (DateTimeParseException ex) {
            return LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        }
    }

    public record HourlyForecast(LocalDateTime time, double temperature, int weatherCode, String description) {
    }

    public record DailyForecast(String date, int weatherCode, String description) {
    }
}
