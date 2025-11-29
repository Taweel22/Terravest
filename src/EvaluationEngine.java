import java.util.ArrayList;
import java.util.List;

public class EvaluationEngine {
    
    // Business Logic Layer
    public EvaluationResult evaluateLand(Land land, SearchCriteria criteria) {
        List<String> issues = new ArrayList<>();
        double score = 100.0;

        if ("Rejected".equalsIgnoreCase(land.getLegalStatus())) {
            issues.add("<html><font color='red'>CRITICAL: Land has been legally rejected - cannot be owned</font></html>");
            score -= 50;
        }

        if (criteria.getPurpose() != null && !criteria.getPurpose().isEmpty() &&
            !land.getPurpose().equalsIgnoreCase(criteria.getPurpose())) {
            issues.add("Purpose mismatch: Land is for " + land.getPurpose() + " but you need " + criteria.getPurpose());
            score -= 30;
        }

        if (criteria.getRegion() != null &&
            !criteria.getRegion().equalsIgnoreCase("All") &&
            !land.getRegion().equalsIgnoreCase(criteria.getRegion())) {

            issues.add("Region mismatch: Land is in region " + land.getRegion());
            score -= 20;
        }

        double landPrice = land.getPriceInCurrency(criteria.getCurrency());
        if (criteria.getMaxPrice() != null && landPrice > criteria.getMaxPrice()) {
            issues.add("Price exceeds budget: " + landPrice + " " + getCurrencySymbol(criteria.getCurrency()));
            score -= 25;
        }

        if (criteria.getMinArea() != null && land.getArea() < criteria.getMinArea()) {
            issues.add("Area too small: " + land.getArea() + " sqm");
            score -= 15;
        }
        if (criteria.getMaxArea() != null && land.getArea() > criteria.getMaxArea()) {
            issues.add("Area too large: " + land.getArea() + " sqm");
            score -= 10;
        }

        if (!"Approved".equalsIgnoreCase(land.getLegalStatus()) && 
            !"Rejected".equalsIgnoreCase(land.getLegalStatus())) {
            issues.add("Legal status: " + land.getLegalStatus());
            score -= 20;
        }

        if (!"None".equalsIgnoreCase(land.getRestrictions())) {
            issues.add("Restrictions: " + land.getRestrictions());
            score -= 15;
        }
        score = Math.max(0, score);
        boolean isSuitable = score >= 70 && !"Rejected".equalsIgnoreCase(land.getLegalStatus());
        return new EvaluationResult(land, score, issues, isSuitable);
    }

    public List<Recommendation> getAlternativeSuggestions(Land originalLand, SearchCriteria criteria, List<Land> allLands) {
        List<Recommendation> suggestions = new ArrayList<>();
        
        for (Land land : allLands) {
            if (land.getId().equals(originalLand.getId()) || !land.isAvailable()) {
                continue;
            }

            double similarity = calculateSimilarity(originalLand, land, criteria);
            if (similarity > 0.6) {
                String reason = generateSuggestionReason(originalLand, land);
                suggestions.add(new Recommendation(land, similarity, reason));
            }
        }

        suggestions.sort((r1, r2) -> Double.compare(r2.getSimilarityScore(), r1.getSimilarityScore()));
        return suggestions.subList(0, Math.min(3, suggestions.size()));
    }

    private double calculateSimilarity(Land land1, Land land2, SearchCriteria criteria) {
        double similarity = 0.0;
        
        double price1 = land1.getPriceInCurrency(criteria.getCurrency());
        double price2 = land2.getPriceInCurrency(criteria.getCurrency());
        double priceSimilarity = 1.0 - Math.min(1.0, Math.abs(price1 - price2) / Math.max(price1, price2));
        similarity += priceSimilarity * 0.25;

        double areaSimilarity = 1.0 - Math.min(1.0, Math.abs(land1.getArea() - land2.getArea()) / Math.max(land1.getArea(), land2.getArea()));
        similarity += areaSimilarity * 0.25;

        double purposeSimilarity = land1.getPurpose().equals(land2.getPurpose()) ? 1.0 : 0.0;
        similarity += purposeSimilarity * 0.20;

        double regionSimilarity = land1.getRegion().equals(land2.getRegion()) ? 1.0 : 0.0;
        similarity += regionSimilarity * 0.15;

        double locationSimilarity = land1.getLocation().equals(land2.getLocation()) ? 1.0 : 0.5;
        similarity += locationSimilarity * 0.15;

        return similarity;
    }

    private String generateSuggestionReason(Land original, Land suggested) {
        StringBuilder reason = new StringBuilder("Similar ");
        if (original.getPurpose().equals(suggested.getPurpose())) {
            reason.append(suggested.getPurpose()).append(" land ");
        }
        if (original.getRegion().equals(suggested.getRegion())) {
            reason.append("in same region (").append(suggested.getRegion()).append(") ");
        }
        reason.append("with comparable features");
        return reason.toString();
    }

    private String getCurrencySymbol(String currency) {
        switch (currency) {
            case "DOLLAR": return "$";
            case "JORDANIAN_DINAR": return "JD";
            case "SHEKEL": return "₪";
            default: return "";
        }
    }

    public static class EvaluationResult {
        private Land land;
        private double score;
        private List<String> issues;
        private boolean isSuitable;

        public EvaluationResult(Land land, double score, List<String> issues, boolean isSuitable) {
            this.land = land;
            this.score = score;
            this.issues = issues;
            this.isSuitable = isSuitable;
        }

        public Land getLand() { return land; }
        public double getScore() { return score; }
        public List<String> getIssues() { return issues; }
        public boolean isSuitable() { return isSuitable; }
    }
}
