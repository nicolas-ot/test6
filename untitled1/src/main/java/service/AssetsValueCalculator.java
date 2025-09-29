package service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import Model.TransactionsProcessingRecord;
import repository.QuoteRepository;

public class AssetsValueCalculator {
    private final QuoteRepository quotesRepository;

    public AssetsValueCalculator(final QuoteRepository quotesRepository) {
        this.quotesRepository = quotesRepository;
    }

    public double countFondsAssetsValue(
        final TransactionsProcessingRecord transactionsProcessingRecord,
        final String date
    ) {
        double totalValue = 0.0;

        totalValue += transactionsProcessingRecord.getBuildingValue();
        totalValue += countTotalValueoOfSharesOwned(transactionsProcessingRecord.getSharesOwned(), date);

        return totalValue;
    }

    public double countInvestorAssetsValue(
        final TransactionsProcessingRecord transactionsProcessingRecord,
        final String date,
        final HashMap<String, HashMap<String, Double>> fondIdToDateToFondValue
    ) {
        double totalValue = 0.0;

        totalValue += transactionsProcessingRecord.getBuildingValue();
        totalValue += countTotalValueoOfSharesOwned(transactionsProcessingRecord.getSharesOwned(), date);

        totalValue += countTotalValueoOfFondsOwned(
            transactionsProcessingRecord.getFondsOwned(),
            date,
            fondIdToDateToFondValue
        );

        return totalValue;
    }

    private double countTotalValueoOfSharesOwned(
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

    private double countTotalValueoOfFondsOwned(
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
}