package com.weather.scheduler;

import com.google.api.services.sheets.v4.Sheets;
import com.weather.model.WeatherData;
import com.weather.scraper.WeatherScraper;
import com.weather.sheets.GoogleSheetService;
import com.weather.sheets.GoogleSheetWriter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.*;


public class DailyWeatherScheduler {

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final List<String> cities;
    private final int runHour;
    private final int runMinute;

    private static final DateTimeFormatter LOG_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

 
    public DailyWeatherScheduler(List<String> cities, int runHour, int runMinute) {
        this.cities = cities;
        this.runHour = runHour;
        this.runMinute = runMinute;
    }

   
    public void start() {
        long initialDelay = computeInitialDelaySeconds();

        System.out.println("[" + now() + "] Schedule   : Every day at " + String.format("%02d:%02d", runHour, runMinute));
        System.out.println("[" + now() + "] Next run in: " + formatDuration(initialDelay));

     
        System.out.println("\n[" + now() + "] >>> Running first fetch immediately...\n");
        safeRunWeatherTask();

       
        scheduler.scheduleAtFixedRate(
            this::safeRunWeatherTask,
            initialDelay,
            TimeUnit.DAYS.toSeconds(1),  
            TimeUnit.SECONDS
        );

        System.out.println("\n[" + now() + "] ✓ Scheduler STARTED successfully.");
        System.out.println("[" + now() + "] Next scheduled run at "
            + String.format("%02d:%02d", runHour, runMinute) + " (" + formatDuration(initialDelay) + " from now)");
        System.out.println("[" + now() + "] Press Ctrl+C to stop.\n");
    }

    
    public void stop() {
        scheduler.shutdown();
        System.out.println("[" + now() + "] Scheduler stopped.");
    }

 
    private void safeRunWeatherTask() {
        try {
            runWeatherTask();
        } catch (Exception e) {
            System.err.println("[" + now() + "] ✗ CRITICAL ERROR in weather task: " + e.getMessage());
            e.printStackTrace();
            System.err.println("[" + now() + "] Scheduler will continue running. Next attempt at "
                + String.format("%02d:%02d", runHour, runMinute) + " tomorrow.");
        }
    }

  
    private void runWeatherTask() {
        System.out.println("=== [" + now() + "] Daily Weather Fetch ===");

        for (String city : cities) {
            try {
                System.out.println("[" + now() + "] Fetching weather for: " + city);
                WeatherData data = WeatherScraper.getWeather(city);

                System.out.println("  Date       : " + data.date);
                System.out.println("  Time       : " + data.time);
                System.out.println("  City       : " + data.city);
                System.out.println("  Temperature: " + data.temperature);
                System.out.println("  Condition  : " + data.condition);

                // Ghi vào Google Sheets
                try {
                    Sheets service = GoogleSheetService.getService();
                    GoogleSheetWriter.write(service, data);
                    System.out.println("  >> Written to Google Sheets ✓");
                } catch (Exception e) {
                    System.err.println("  >> Failed to write to Google Sheets: " + e.getMessage());
                }

                System.out.println();
            } catch (Exception e) {
                System.err.println("[" + now() + "] Error fetching weather for " + city + ": " + e.getMessage());
            }
        }

        System.out.println("=== [" + now() + "] Fetch complete. Next run at "
            + String.format("%02d:%02d", runHour, runMinute) + " tomorrow ===\n");
    }

 
    private long computeInitialDelaySeconds() {
        LocalDateTime now = LocalDateTime.now();
       
        LocalDateTime nextRun = now.toLocalDate().plusDays(1).atTime(runHour, runMinute);

        long delaySeconds = java.time.Duration.between(now, nextRun).getSeconds();
      
        return Math.max(delaySeconds, 1);
    }

    private static String now() {
        return LocalDateTime.now().format(LOG_FMT);
    }

    private static String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        return hours + "h " + minutes + "m";
    }
}
