package repository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import Model.Quote;

public class QuoteRepository {
    private final HashMap<String, HashMap<String, Double>> quotes;

    public QuoteRepository(final String source) {
        this.quotes = loadQuotes(source);
    }

    public Optional<Double> getQuotesByIdAndDate(final String id, final String date) {
        return Optional.ofNullable(quotes)
            .map(q -> q.get(id))
            .map(q -> q.get(date));
    }

    private HashMap<String, HashMap<String, Double>>  loadQuotes(String fileName) {
        final HashMap<String, List<Quote>> isinToPricePerShareEachDate = new HashMap<>();
        
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            br.readLine();  // Skip header.
            String line;
            while ((line = br.readLine()) != null) {
                final String[] parts = line.split(";");
                if (parts.length != 3) {
                    System.out.println("Invalid line format: " + line);
                    continue;
                }
                final String isin = parts[0].trim();
                final LocalDate date = LocalDate.parse(parts[1].trim(), formatter);
                double price = Double.parseDouble(parts[2].trim());

                final Quote quote = new Quote(isin, date, price);
                isinToPricePerShareEachDate.computeIfAbsent(isin, k -> new ArrayList<>())
                    .add(quote);
            }
        }
        catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return getPricePerShareHistoryEverydayForEveryIsin(isinToPricePerShareEachDate);
    }

    private static HashMap<String, HashMap<String, Double>> getPricePerShareHistoryEverydayForEveryIsin(final HashMap<String, List<Quote>> isinToPricePerShareEachDate) {
        final HashMap<String, HashMap<String, Double>> isinToDateToPricePerShare = new HashMap<>();

        isinToPricePerShareEachDate.forEach((isin, quoteHistory) ->
            isinToDateToPricePerShare.put(isin, getPricePerShareHistoryEveryday(quoteHistory))
        );

        return isinToDateToPricePerShare;
    }

    private static HashMap<String, Double> getPricePerShareHistoryEveryday(final List<Quote> quoteList) {
        final HashMap<String, Double> datePriceMap = new HashMap<>();

        quoteList.sort(Comparator.comparing(Quote::date));

        LocalDate currentDate = quoteList.get(0).date();
        final LocalDate endDate = LocalDate.now();

        int index = 0;
        double lastKnownPrice = 0.0;

        // Iterate through the dates from the first quote date to the current date
        while (!currentDate.isAfter(endDate)) {
            if (index < quoteList.size() && quoteList.get(index).date().equals(currentDate)) {
                lastKnownPrice = quoteList.get(index).pricePerShare();
                index++;
            }

            // If the date is not present in the quote list, use the last known price
            datePriceMap.put(currentDate.toString(), lastKnownPrice);
            currentDate = currentDate.plusDays(1);
        }
        return datePriceMap;
    }

}