import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherService {
    public static void main(String[] args) {
        String apiKey = System.getenv("YANDEX_WEATHER_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("Ошибка: не задана переменная окружения YANDEX_WEATHER_KEY.");
            return;
        }

        double lat = 55.75;
        double lon = 37.62;
        int limit = 5;

        String url = String.format(
                "https://api.weather.yandex.ru/v2/forecast?lat=%s&lon=%s&limit=%d",
                lat, lon, limit
        );

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Yandex-Weather-Key", apiKey)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.out.println("Ошибка запроса. Код ответа: " + response.statusCode());
                System.out.println(response.body());
                return;
            }

            String responseBody = response.body();
            System.out.println("Полный ответ сервиса:");
            System.out.println(responseBody);

            JSONObject json = new JSONObject(responseBody);

            int currentTemp = json.getJSONObject("fact").getInt("temp");
            System.out.println("Текущая температура: " + currentTemp + " °C");

            JSONArray forecasts = json.getJSONArray("forecasts");
            int daysCount = Math.min(limit, forecasts.length());
            double tempSum = 0;

            for (int i = 0; i < daysCount; i++) {
                JSONObject dayPart = forecasts.getJSONObject(i)
                        .getJSONObject("parts")
                        .getJSONObject("day");
                tempSum += dayPart.getDouble("temp_avg");
            }

            double averageTemp = tempSum / daysCount;
            System.out.printf("Средняя температура за %d дн.: %.2f °C%n", daysCount, averageTemp);

        } catch (Exception e) {
            System.out.println("Произошла ошибка: " + e.getMessage());
        }
    }
}
