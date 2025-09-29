package repository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import Model.TransactionData;
import enums.TransactionType;

public class TransactionRepository {
    private final HashMap<String, List<TransactionData>> transactionsPerInvestmentId;

    public TransactionRepository(final String source) {
        this.transactionsPerInvestmentId = loadTransactions(source);
    }

    public List<TransactionData> getTransactionsByInvestmentId(final String investmentId) {
        return transactionsPerInvestmentId.get(investmentId);
    }

    private HashMap<String, List<TransactionData>> loadTransactions(final String fileName) {
        final HashMap<String, List<TransactionData>> transactionsMap = new HashMap<>();

        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            br.readLine();  // Skip header.
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 4) {
                    System.out.println("Invalid line format: " + line);
                    continue;
                }

                final String investmentId = parts[0].trim();
                final TransactionType type = parseTransactionType(parts[1]);
                final LocalDate date = LocalDate.parse(parts[2].trim(), formatter);
                double value = Double.parseDouble(parts[3].trim());

                transactionsMap.computeIfAbsent(investmentId, k -> new ArrayList<>())
                    .add(new TransactionData(investmentId, type, date, value));
            }
        }
        catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return transactionsMap;
    }

    private TransactionType parseTransactionType(final String type) {
        return Optional.ofNullable(type)
            .map(String::trim)
            .map(t -> switch (type) {
                case "Percentage" -> TransactionType.PERCENTAGE;
                case "Estate" -> TransactionType.ESTATE;
                case "Building" -> TransactionType.BUILDING;
                case "Shares" -> TransactionType.SHARES;
                default -> TransactionType.UNKNOWN;
            })
            .orElse(TransactionType.UNKNOWN);
    }
}