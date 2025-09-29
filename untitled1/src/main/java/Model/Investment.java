package Model;

import enums.InvestmentType;

public record Investment(
    String investorId,
    String investmentId,
    InvestmentType type,
    String isin,
    String city,
    String fondsInvestor
) {

}