package Model;

import java.util.HashMap;
import java.util.Map;

public class TransactionsProcessingRecord {
    private double buildingValue = 0;
    private Map<String, Double> fondsOwned = new HashMap<>();
    private Map<String, Double> sharesOwned = new HashMap<>();
    private int transactionIdx = 0;

    public double getBuildingValue() {
        return buildingValue;
    }

    public void setBuildingValue(final double buildingValue) {
        this.buildingValue = buildingValue;
    }

    public Map<String, Double> getFondsOwned() {
        return fondsOwned;
    }

    public void setFondsOwned(final Map<String, Double> fondsOwned) {
        this.fondsOwned = fondsOwned;
    }

    public Map<String, Double> getSharesOwned() {
        return sharesOwned;
    }

    public void setSharesOwned(final Map<String, Double> sharesOwned) {
        this.sharesOwned = sharesOwned;
    }

    public int getTransactionIdx() {
        return transactionIdx;
    }

    public void setTransactionIdx(final int transactionIdx) {
        this.transactionIdx = transactionIdx;
    }
}