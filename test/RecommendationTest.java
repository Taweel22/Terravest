import org.junit.Test;
import static org.junit.Assert.*;

public class RecommendationTest {
    
    @Test
    public void testRecommendationCreation() {
        Land land = new Land("L1", "Recommended Land", 500.0, 150000.0, "SHEKEL", 
                           "Ramallah", "Center", "residential");
        Recommendation rec = new Recommendation(land, 0.85, "Similar features and price");
        
        assertEquals("Land should match", land, rec.getSuggestedLand());
        assertEquals(0.85, rec.getSimilarityScore(), 0.001);
        assertEquals("Similar features and price", rec.getReason());
    }
    
    @Test
    public void testHighSimilarityScore() {
        Land land = new Land("L2", "Premium Land", 600.0, 200000.0, "SHEKEL", 
                           "Ramallah", "Downtown", "residential");
        Recommendation rec = new Recommendation(land, 0.95, "Excellent match");
        
        assertTrue("High similarity should be close to 1.0", rec.getSimilarityScore() > 0.9);
        assertEquals("Excellent match", rec.getReason());
    }
    
    @Test
    public void testLowSimilarityScore() {
        Land land = new Land("L3", "Budget Land", 200.0, 50000.0, "SHEKEL", 
                           "Hebron", "Suburb", "residential");
        Recommendation rec = new Recommendation(land, 0.45, "Basic match");
        
        assertTrue("Low similarity should be less than 0.5", rec.getSimilarityScore() < 0.5);
        assertEquals("Basic match", rec.getReason());
    }
    
    @Test
    public void testToStringFormat() {
        Land land = new Land("L4", "Test Land", 450.0, 120000.0, "SHEKEL", 
                           "Jenin", "Rural", "agricultural");
        Recommendation rec = new Recommendation(land, 0.75, "Good alternative");
        
        String result = rec.toString();
        assertTrue("toString should contain land title", result.contains("Test Land"));
        assertTrue("toString should contain similarity score", result.contains("0.75"));
        assertTrue("toString should contain reason", result.contains("Good alternative"));
    }
    
    @Test
    public void testCommercialLandRecommendation() {
        Land land = new Land("L5", "Commercial Space", 300.0, 500000.0, "DOLLAR", 
                           "Ramallah", "Business District", "commercial");
        Recommendation rec = new Recommendation(land, 0.82, "Commercial purpose match");
        
        assertEquals("commercial", rec.getSuggestedLand().getPurpose());
        assertEquals("DOLLAR", rec.getSuggestedLand().getCurrency());
        assertEquals(0.82, rec.getSimilarityScore(), 0.001);
    }
    
    @Test
    public void testAgriculturalLandRecommendation() {
        Land land = new Land("L6", "Farm Land", 2000.0, 80000.0, "JORDANIAN_DINAR", 
                           "Jericho", "Countryside", "agricultural");
        Recommendation rec = new Recommendation(land, 0.68, "Agricultural purpose match");
        
        assertEquals("agricultural", rec.getSuggestedLand().getPurpose());
        assertTrue("Agricultural land should have large area", rec.getSuggestedLand().getArea() > 1000);
        assertEquals("JORDANIAN_DINAR", rec.getSuggestedLand().getCurrency());
    }
    
    @Test
    public void testBoundarySimilarityScores() {
        Land land = new Land("L7", "Boundary Test Land", 350.0, 100000.0, "SHEKEL", 
                           "Bethlehem", "Center", "residential");
        
        // Test minimum boundary
        Recommendation minRec = new Recommendation(land, 0.0, "Minimum similarity");
        assertEquals(0.0, minRec.getSimilarityScore(), 0.001);
        
        // Test maximum boundary  
        Recommendation maxRec = new Recommendation(land, 1.0, "Maximum similarity");
        assertEquals(1.0, maxRec.getSimilarityScore(), 0.001);
        
        // Test middle value
        Recommendation midRec = new Recommendation(land, 0.5, "Average similarity");
        assertEquals(0.5, midRec.getSimilarityScore(), 0.001);
    }
}