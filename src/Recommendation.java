import java.io.Serializable;

public class Recommendation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Land suggestedLand;
    private double similarityScore;
    private String reason;

    public Recommendation(Land suggestedLand, double similarityScore, String reason) {
        this.suggestedLand = suggestedLand;
        this.similarityScore = similarityScore;
        this.reason = reason;
    }

    public Land getSuggestedLand() { return suggestedLand; }
    public double getSimilarityScore() { return similarityScore; }
    public String getReason() { return reason; }

    public String toString() {
        return String.format("Land: %s | Score: %.2f | Reason: %s", 
                           suggestedLand.getTitle(), similarityScore, reason);
    }
}