package org.qplix;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

import Model.TransactionsProcessingRecord;
import Model.Investment;
import Model.Transaction;
import repository.InvestmentRepository;
import repository.QuoteRepository;
import repository.TransactionRepository;

public class Main {
    static final InvestmentRepository investmentRepository = new InvestmentRepository("src/main/resources/Investments.csv");
    static final TransactionRepository transactionRepository = new TransactionRepository("src/main/resources/Transactions.csv");
    static final QuoteRepository quotesRepository = new QuoteRepository("src/main/resources/Quotes.csv");

    public static void main(String[] args) {
        final HashMap<String, HashMap<String, Double>> IdToDateToAssetsValueWithoutFonds = calculateAssetsValueForInvestorWithoutFondsInvestment();

        final HashMap<String, HashMap<String, Double>> investorIdToDateToAssetsValue = calculateAssetsValueForInvestorWithFondsInvestment(IdToDateToAssetsValueWithoutFonds);

        investorIdToDateToAssetsValue.putAll(IdToDateToAssetsValueWithoutFonds);

        final Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        while (line != null && !line.trim().isEmpty()) {
            // Expected input: referenceDate;investorId
            // Example: 2019-05-13;Investor0
            final String[] input = line.split(";");

            if (input.length != 2) {
                System.out.println("Invalid input format. Expected: referenceDate;investorId");
                line = scanner.nextLine();
                continue;
            }

            final String dateInput = input[0].trim();
            final String investorId = input[1].trim();

            try {
                final LocalDate refDate = LocalDate.parse(dateInput, DateTimeFormatter.ISO_LOCAL_DATE);

                if (investorId.isEmpty()) {
                    System.out.println("Invalid input: investorId cannot be empty.");
                    line = scanner.nextLine();
                    continue;
                }

                if (investorIdToDateToAssetsValue.get(investorId) == null) {
                    System.out.println("Invalid input: investorId not found.");
                    line = scanner.nextLine();
                    continue;
                }

                final String value = Optional.of(investorIdToDateToAssetsValue)
                    .map(i -> i.get(investorId))
                    .map(i -> i.get(refDate.toString()))
                    .map(portfolioValue ->  String.format("%.2f", portfolioValue))
                    .orElse("0.0");

                System.out.println(value);

            }
            catch (Exception e) {
                System.out.println("Invalid input: referenceDate must be in the format yyyy-MM-dd.");
            }

            line = scanner.nextLine();
        }

        scanner.close();
    }

    private static HashMap<String, HashMap<String, Double>> calculateAssetsValueForInvestorWithoutFondsInvestment() {
        final Set<String> fondIds = investmentRepository.getIdsWithoutFondInvestments();

        final HashMap<String, HashMap<String, Double>> fondIdToDateToFondAssetsValue = new HashMap<>();

        fondIds
            .forEach(fondId -> {
                final List<Transaction> transactionsSortedByDate = getTransactionsByFondIdSortedByDate(fondId);

                LocalDate currentDate = transactionsSortedByDate.get(0).date();
                final LocalDate endDate = LocalDate.now();

                final HashMap<String, Double> dateToAssetsValue = new HashMap<>();
                final TransactionsProcessingRecord transactionsProcessingRecord = new TransactionsProcessingRecord();

                // count TransactionsProcessingRecord for each day for each fond and fill date inbetweens without transaction
                while (!currentDate.isAfter(endDate)) {
                    updateTransactionsProcessingRecordWithTransactionsFromDate(
                        currentDate,
                        transactionsSortedByDate,
                        transactionsProcessingRecord
                    );

                    double assetValue = calculateValueOfInvestmentsWithoutFonds(transactionsProcessingRecord, currentDate.toString());

                    dateToAssetsValue.put(currentDate.toString(), assetValue);
                    currentDate = currentDate.plusDays(1);
                }

                fondIdToDateToFondAssetsValue.put(fondId, dateToAssetsValue);
            });

        return fondIdToDateToFondAssetsValue;
    }

    private static void updateTransactionsProcessingRecordWithTransactionsFromDate(
        final LocalDate currentDate,
        final List<Transaction> transactionsSortedByDate,
        final TransactionsProcessingRecord transactionsProcessingRecord
    ) {
        int index = transactionsProcessingRecord.getTransactionIdx();
        while (index < transactionsSortedByDate.size() && transactionsSortedByDate.get(index).date().equals(currentDate)) {
            final Transaction transaction = transactionsSortedByDate.get(index);
            switch (transaction.type()) {
                case PERCENTAGE -> {
                    double oldValue = transactionsProcessingRecord.getFondsOwned().computeIfAbsent(
                        transaction.securityId(),
                        k -> 0.0
                    );

                    transactionsProcessingRecord.getFondsOwned().put(
                        transaction.securityId(),
                        oldValue + transaction.value() / 100 // Convert percentage to decimal
                    );
                }
                case BUILDING, ESTATE -> {
                    transactionsProcessingRecord.setBuildingValue(transactionsProcessingRecord.getBuildingValue() + transaction.value());
                }
                case SHARES -> {
                    Double updatedValue = transactionsProcessingRecord.getSharesOwned().computeIfAbsent(
                        transaction.securityId(),
                        k -> 0.0
                    );

                    transactionsProcessingRecord.getSharesOwned().put(
                        transaction.securityId(),
                        updatedValue + transaction.value()
                    );
                }
                case UNKNOWN -> {
                    System.out.println("Unknown transactionData type with ID: " + transactionsSortedByDate.get(index).investmentId()
                        + " on date: " + transactionsSortedByDate.get(index).date());
                }
            }
            index++;
        }
        transactionsProcessingRecord.setTransactionIdx(index);
    }

    private static List<Transaction> getTransactionsByFondIdSortedByDate(final String fondId) {

        return investmentRepository.getInvestmentsByInvestorId(fondId)
            .stream()
            .flatMap(investment -> transactionRepository.getTransactionsByInvestmentId(investment.investmentId())
                .stream()
                .map(transaction -> new Transaction(
                    getSecurityIdBasedOnInvestmentType(investment),
                    transaction.investmentId(),
                    transaction.type(),
                    transaction.date(),
                    transaction.value()
                )))
            .sorted(Comparator.comparing(Transaction::date))
            .toList();
    }

    private static String getSecurityIdBasedOnInvestmentType(
        final Investment investment
    ) {
        return switch (investment.type()) {
            case FONDS -> investment.fondsInvestor();
            case STOCK -> investment.isin();
            default -> "";
        };
    }

    private static HashMap<String, HashMap<String, Double>> calculateAssetsValueForInvestorWithFondsInvestment(
        final HashMap<String, HashMap<String, Double>> fondIdToDateToFondValue
    ) {
        final Set<String> investorIds = investmentRepository.getIdsWithFondInvestments();

        final HashMap<String, HashMap<String, Double>> investorsAssetsPerIdPerDate = new HashMap<>();

        investorIds.forEach(investorId -> {
            final List<Transaction> transactionsSortedByDate = investmentRepository.getInvestmentsByInvestorId(investorId)
                .stream()
                .flatMap(investment -> {
                    final String securityId;
                    switch (investment.type()) {
                        case FONDS -> securityId = investment.fondsInvestor();
                        case STOCK -> securityId = investment.isin();
                        default -> securityId = "";
                    }

                    return transactionRepository.getTransactionsByInvestmentId(investment.investmentId())
                        .stream()
                        .map(transaction -> new Transaction(
                            securityId,
                            transaction.investmentId(),
                            transaction.type(),
                            transaction.date(),
                            transaction.value()
                        ));
                })
                .sorted(Comparator.comparing(Transaction::date))
                .toList();

            LocalDate currentDate = transactionsSortedByDate.get(0).date();
            LocalDate endDate = LocalDate.now();

            final HashMap<String, Double> assetsPerDate = new HashMap<>();
            final TransactionsProcessingRecord transactionsProcessingRecord = new TransactionsProcessingRecord();

            // count TransactionsProcessingRecord for each day for each investor and fill date inbetweens without transaction
            while (!currentDate.isAfter(endDate)) {
                updateTransactionsProcessingRecordWithTransactionsFromDate(
                    currentDate,
                    transactionsSortedByDate,
                    transactionsProcessingRecord
                );

                double assetValue = calculateValueOfAllInvestments(
                    transactionsProcessingRecord,
                    currentDate.toString(),
                    fondIdToDateToFondValue
                );

                assetsPerDate.put(currentDate.toString(), assetValue);
                currentDate = currentDate.plusDays(1);
            }

            investorsAssetsPerIdPerDate.put(investorId, assetsPerDate);
        });

        return investorsAssetsPerIdPerDate;
    }

    private static double calculateValueOfInvestmentsWithoutFonds(
        final TransactionsProcessingRecord transactionsProcessingRecord,
        final String date
    ) {
        double totalValue = 0.0;

        totalValue += transactionsProcessingRecord.getBuildingValue();
        totalValue += countTotalValueoOfSharesOwned(transactionsProcessingRecord.getSharesOwned(), date);

        return totalValue;
    }

    private static double calculateValueOfAllInvestments(
        final TransactionsProcessingRecord transactionsProcessingRecord,
        final String date,
        final HashMap<String, HashMap<String, Double>> fondIdToDateToFondValue
    ) {
        double totalValue = calculateValueOfInvestmentsWithoutFonds(transactionsProcessingRecord, date);

        totalValue += countTotalValueoOfFondsOwned(
            transactionsProcessingRecord.getFondsOwned(),
            date,
            fondIdToDateToFondValue
        );

        return totalValue;
    }

    private static double countTotalValueoOfSharesOwned(
        final Map<String, Double> sharesOwned,
        final String date
    ) {
        double totalValue = 0.0;
        for (String isin : sharesOwned.keySet()) {
            final double sharesAmount = sharesOwned.get(isin);
            final double price = quotesRepository.getQuotesByIdAndDate(isin, date)
                .orElse(0.0); // date or ISIN invalid

            totalValue += sharesAmount * price;
        }
        return totalValue;
    }

    private static double countTotalValueoOfFondsOwned(
        final Map<String, Double> fonds,
        final String date,
        final HashMap<String, HashMap<String, Double>> fondIdToDateToFondValue
    ) {
        double totalValue = 0.0;
        for (String fondsId : fonds.keySet()) {
            final Double sharesAmount = fonds.get(fondsId);
            final Double price = Optional.ofNullable(fondIdToDateToFondValue)
                .map(i -> i.get(fondsId))
                .map(i -> i.get(date))
                .orElse(0.0);

            totalValue += sharesAmount * price;
        }
        return totalValue;
    }

    addInvestments(List<Transaction>) {
    //    sort the transactions
        final TransactionsProcessingRecord transactionsProcessingRecord = new TransactionsProcessingRecord();

        for (Transaction trans: transactions) {
            //+1 share
            transactionsProcessingRecord.sharesOwned.add("ISIn100", 2);
            int value = countValue(transactionsProcessingRecord);
        }
    }
}