package com;

import com.weather.scheduler.DailyWeatherScheduler;

import java.util.Arrays;
import java.util.List;

public class Main {

    private static final List<String> CITIES = Arrays.asList("Hanoi");

   
    private static final int RUN_HOUR = 7;   
    private static final int RUN_MINUTE = 0;  
   

    private static volatile boolean running = true;

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println(" WEATHER AUTOMATION - DAILY SCHEDULER");
        System.out.println(" Cities : " + CITIES);
        System.out.println(" Run at : " + String.format("%02d:%02d", RUN_HOUR, RUN_MINUTE) + " every day");
        System.out.println("============================================\n");

        DailyWeatherScheduler scheduler = new DailyWeatherScheduler(CITIES, RUN_HOUR, RUN_MINUTE);

       
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[SHUTDOWN] Shutting down scheduler...");
            running = false;
            scheduler.stop();
            System.out.println("[SHUTDOWN] Scheduler stopped. Goodbye!");
        }));

      
        scheduler.start();

       
        while (running) {
            try {
                Thread.sleep(60_000); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}