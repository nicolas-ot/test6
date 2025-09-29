package Model;

import java.time.LocalDate;

import enums.TransactionType;

public record TransactionData(
    String investmentId,
    TransactionType type,
    LocalDate date,
    double value
) {
}