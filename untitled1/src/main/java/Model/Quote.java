package Model;

import java.time.LocalDate;

public record Quote(
    String isin,
    LocalDate date,
    double pricePerShare
) {
}