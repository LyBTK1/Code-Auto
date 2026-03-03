package com.weather.sheets;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.weather.model.WeatherData;
import java.util.Arrays;
import java.util.List;

public class GoogleSheetWriter {
   
    private static final String SPREADSHEET_ID = "A";
    private static final String RANGE = "Sheet1!A:E";


    public static void ensureHeader(Sheets service) throws Exception {
        ValueRange existing = service.spreadsheets().values()
            .get(SPREADSHEET_ID, "Sheet1!A1:E1").execute();

        if (existing.getValues() == null || existing.getValues().isEmpty()) {
            ValueRange header = new ValueRange().setValues(Arrays.asList(
                Arrays.asList("Date", "Time", "City", "Temperature", "Condition")
            ));
            service.spreadsheets().values().append(SPREADSHEET_ID, RANGE, header)
                .setValueInputOption("RAW").execute();
            System.out.println("  >> Header row created in Google Sheet.");
        }
    }

   
    public static void write(Sheets service, WeatherData data) throws Exception {
        ValueRange body = new ValueRange().setValues(Arrays.asList(
            Arrays.asList(data.date, data.time, data.city, data.temperature, data.condition)
        ));
        service.spreadsheets().values().append(SPREADSHEET_ID, RANGE, body)
            .setValueInputOption("RAW").execute();
    }

  
    public static void writeBatch(Sheets service, List<WeatherData> dataList) throws Exception {
        List<List<Object>> rows = new java.util.ArrayList<>();
        for (WeatherData d : dataList) {
            rows.add(Arrays.asList(d.date, d.time, d.city, d.temperature, d.condition));
        }
        ValueRange body = new ValueRange().setValues(rows);
        service.spreadsheets().values().append(SPREADSHEET_ID, RANGE, body)
            .setValueInputOption("RAW").execute();
    }
}