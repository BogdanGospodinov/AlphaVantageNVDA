import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Iterator;
import java.util.Map;

public class AlphaVantageMonthlyNVDA {

    public static void main(String[] args) throws Exception {

        String apiKey = "U10HMI0W6JW5OMEY";
        String url = "https://www.alphavantage.co/query?function=TIME_SERIES_MONTHLY&symbol=NVDA&apikey=" + apiKey;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());
        JsonNode monthlySeries = root.get("Monthly Time Series");

        LocalDate fiveYearsAgo = LocalDate.now().minusYears(5);

        System.out.println("Date\t\tClose");

        Iterator<Map.Entry<String, JsonNode>> fields = monthlySeries.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            LocalDate date = LocalDate.parse(entry.getKey());
            if (date.isBefore(fiveYearsAgo)) break;

            String close = entry.getValue().get("4. close").asText();
            System.out.println(date + "\t" + close);
        }
    }
}
