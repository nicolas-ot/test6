package repository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import Model.Investment;
import enums.InvestmentType;

public class InvestmentRepository {
    private final HashMap<String, List<Investment>> investorIdToInvestments;
    private final Set<String> idsWithoutFondInvestments;
    private final Set<String> idsWithFondInvestments;

    public InvestmentRepository(final String source) {
        this.investorIdToInvestments = loadInvestments(source);

        this.idsWithoutFondInvestments = extractIdsWithoutFondInvestments();
        this.idsWithFondInvestments = extractIdsWithFondInvestments();
    }

    public Set<String> getIdsWithoutFondInvestments() {
        return idsWithoutFondInvestments;
    }

    public Set<String> getIdsWithFondInvestments() {
        return idsWithFondInvestments;
    }

    public List<Investment> getInvestmentsByInvestorId(final String investorId) {
        return investorIdToInvestments.get(investorId);
    }

    private Set<String> extractIdsWithoutFondInvestments() {
        return investorIdToInvestments.values()
            .stream()
            .filter(investments -> investments.stream()
                .allMatch(investment ->  investment.fondsInvestor() == null || investment.fondsInvestor().isEmpty())
            )
            .map(investment -> investment.stream()
                .findFirst()
                .orElseThrow()
            )
            .map(Investment::investorId)
            .collect(Collectors.toSet());
    }

    private Set<String> extractIdsWithFondInvestments() {
        return investorIdToInvestments.values()
            .stream()
            .filter(investments -> investments.stream()
                .anyMatch(investment -> investment.fondsInvestor() != null)
            )
            .map(investment -> investment.stream()
                .findFirst()
                .orElseThrow()
            )
            .map(Investment::investorId)
            .collect(Collectors.toSet());
    }

    private HashMap<String, List<Investment>> loadInvestments(final String fileName) {
        final HashMap<String, List<Investment>> investments = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            br.readLine();  // Skip header.
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";", -1);
                if (parts.length != 6) {
                    System.out.println("Invalid line: " + line);
                    continue;
                }

                final String investorId = parts[0].trim();
                final String investmentId = parts[1].trim();
                final InvestmentType investmentType = parseInvestmentType(parts[2]);
                final String isin = parts[3].trim();
                final String city = parts[4].trim();
                final String fondsInvestor = parts[5].trim();

                final Investment investment = new Investment(
                    investorId,
                    investmentId,
                    investmentType,
                    isin,
                    city,
                    fondsInvestor
                );

                investments.computeIfAbsent(investorId, k -> new ArrayList<>())
                    .add(investment);
            }
        }
        catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return investments;
    }

    private InvestmentType parseInvestmentType(String type) {
        return Optional.ofNullable(type)
            .map(String::trim)
            .map(t -> switch (t) {
                case "Stock" -> InvestmentType.STOCK;
                case "Fonds" -> InvestmentType.FONDS;
                case "RealEstate" -> InvestmentType.REAL_ESTATE;
                default -> InvestmentType.UNKNOWN;
            })
            .orElse(InvestmentType.UNKNOWN);
    }
}