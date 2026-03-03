package com.weather.scraper;

import com.weather.model.WeatherData;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WeatherScraper {
    public static WeatherData getWeather(String city) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--start-maximized");

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            driver.get("https://www.accuweather.com/en/search-locations?query=" + city);
            Thread.sleep(3000);

           
            nukePopupsAndAds(js);

         
            WebElement result = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/weather-forecast/'], a.search-result, .locations-list a")));
          
            js.executeScript("arguments[0].click();", result);
            Thread.sleep(4000);

        
            nukePopupsAndAds(js);

          
            String temp = getTextBySelectors(driver, js, wait,
                ".temp", ".display-temp", ".cur-temp .temp",
                "[class*='temp']", ".current-temp", ".header-temp");

          
            String condition = getTextBySelectors(driver, js, wait,
                ".phrase", ".current-weather-card .phrase", ".cur-con .phrase",
                "[class*='phrase']", ".weather-phrase");

            if (temp.isEmpty()) temp = "N/A";
            if (condition.isEmpty()) condition = "N/A";

            String timeNow = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            return new WeatherData(LocalDate.now().toString(), timeNow, city, temp, condition);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            String timeNow = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            return new WeatherData(LocalDate.now().toString(), timeNow, city, "N/A", "N/A");
        } finally {
            driver.quit();
        }
    }

 
    private static void nukePopupsAndAds(JavascriptExecutor js) {
        try {
            js.executeScript(
               
                "document.querySelectorAll('iframe[id*=\"google_ads\"], iframe[id*=\"aswift\"], "
                + "iframe[src*=\"doubleclick\"], iframe[src*=\"googlesyndication\"], "
                + "iframe[src*=\"googleads\"], iframe[id*=\"ad\"], iframe[class*=\"ad\"]').forEach(e => e.remove());"

               
                + "document.querySelectorAll('div[id*=\"google_ads\"], div[id*=\"div-gpt-ad\"], "
                + "ins.adsbygoogle, div[class*=\"ad-container\"], div[class*=\"ad-wrapper\"], "
                + "div[class*=\"ad_\"], div[data-google-query-id]').forEach(e => e.remove());"

           
                + "document.querySelectorAll('[class*=\"overlay\"], [class*=\"modal\"], "
                + "[class*=\"popup\"], [class*=\"interstitial\"], [class*=\"lightbox\"], "
                + "[id*=\"overlay\"], [id*=\"modal\"], [id*=\"popup\"]').forEach(e => {"
                + "  var s = window.getComputedStyle(e);"
                + "  if (s.position === 'fixed' || s.position === 'absolute' || s.zIndex > 999) e.remove();"
                + "});"

              
                + "document.querySelectorAll('#onetrust-banner-sdk, #onetrust-consent-sdk, "
                + "[class*=\"cookie\"], [class*=\"consent\"], [class*=\"privacy-banner\"], "
                + "[id*=\"cookie\"], [id*=\"consent\"]').forEach(e => e.remove());"

               
                + "document.querySelectorAll('div, section, aside').forEach(e => {"
                + "  var s = window.getComputedStyle(e);"
                + "  if ((s.position === 'fixed' || s.position === 'sticky') && parseInt(s.zIndex) > 1000) {"
                + "    if (!e.querySelector('.temp, .phrase, .search, input, nav')) e.remove();"
                + "  }"
                + "});"

               
                + "document.body.style.overflow = 'auto';"
                + "document.documentElement.style.overflow = 'auto';"
            );
        } catch (Exception ignored) {
        }

     
        try {
            js.executeScript(
                "var btns = document.querySelectorAll("
                + "'button[class*=\"accept\"], button[class*=\"Accept\"], "
                + "button[class*=\"close\"], button[class*=\"Close\"], "
                + "button[class*=\"dismiss\"], #onetrust-accept-btn-handler, "
                + "button[aria-label=\"Close\"], button[aria-label=\"close\"]');"
                + "btns.forEach(function(b) { try { if(b.offsetParent !== null) b.click(); } catch(e){} });"
            );
        } catch (Exception ignored) {
        }

        try { Thread.sleep(500); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String getTextBySelectors(WebDriver driver, JavascriptExecutor js, 
            WebDriverWait wait, String... selectors) {
       
        nukePopupsAndAds(js);

        for (String sel : selectors) {
            try {
                List<WebElement> elements = driver.findElements(By.cssSelector(sel));
                for (WebElement el : elements) {
                    if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                        return el.getText().trim();
                    }
                }
            } catch (Exception ignored) {
            }
        }
      
        try {
            nukePopupsAndAds(js);
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(selectors[0])));
            return el.getText().trim();
        } catch (Exception ignored) {
        }
        return "";
    }
}