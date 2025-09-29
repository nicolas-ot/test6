package Model;

import java.time.LocalDate;

import enums.TransactionType;

public record Transaction(
    String securityId,
    String investmentId,
    TransactionType type,
    LocalDate date,
    double value
) {
}