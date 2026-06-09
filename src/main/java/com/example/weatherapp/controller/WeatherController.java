package com.example.weatherapp.controller;


import com.example.weatherapp.model.WeatherResponse;
import com.example.weatherapp.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/")
    public String index(Model model) {
        WeatherResponse weather = weatherService.getWeatherResponse();
        model.addAttribute("weather", weather);
        model.addAttribute("hourlyForecasts", weatherService.getHourlyForecast(24));
        model.addAttribute("dailyForecasts", weatherService.getDailyForecasts());
        return "index";
    }
}
