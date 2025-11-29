import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class EvaluationEngineTest {
    
    private EvaluationEngine engine;
    private Land testLand;
    private SearchCriteria criteria;
    
    @Before
    public void setUp() {
        engine = new EvaluationEngine();
        testLand = new Land("L1", "Test Land", 500.0, 150000.0, "SHEKEL", 
                           "Ramallah", "City Center", "residential");
        criteria = new SearchCriteria();
        criteria.setPurpose("residential");
        criteria.setRegion("Ramallah");
        criteria.setCurrency("SHEKEL");
    }
    
    @Test
    public void testEvaluateLandSuitable() {
        testLand.setLegalStatus("Approved");
        EvaluationEngine.EvaluationResult result = engine.evaluateLand(testLand, criteria);
        
        assertTrue("Land should be suitable", result.isSuitable());
        assertTrue("Score should be high", result.getScore() >= 70);
        assertNotNull("Issues list should not be null", result.getIssues());
    }
    
    @Test
    public void testEvaluateLandRejected() {
        testLand.setLegalStatus("Rejected");
        EvaluationEngine.EvaluationResult result = engine.evaluateLand(testLand, criteria);
        
        assertFalse("Rejected land should not be suitable", result.isSuitable());
        assertTrue("Should have critical issue", result.getIssues().stream()
                .anyMatch(issue -> issue.contains("CRITICAL")));
    }
    
    @Test
    public void testEvaluateLandPurposeMismatch() {
        criteria.setPurpose("commercial");
        EvaluationEngine.EvaluationResult result = engine.evaluateLand(testLand, criteria);
        
        assertFalse("Purpose mismatch should make land unsuitable", result.isSuitable());
        assertTrue("Should have purpose mismatch issue", result.getIssues().stream()
                .anyMatch(issue -> issue.contains("Purpose mismatch")));
    }
    
    @Test
    public void testGetAlternativeSuggestions() {
        List<Land> allLands = List.of(
            new Land("L2", "Similar Land", 450.0, 140000.0, "SHEKEL", "Ramallah", "Center", "residential"),
            new Land("L3", "Different Land", 1000.0, 500000.0, "DOLLAR", "Hebron", "Old City", "commercial")
        );
        
        List<Recommendation> suggestions = engine.getAlternativeSuggestions(testLand, criteria, allLands);
        
        assertNotNull("Suggestions should not be null", suggestions);
        assertTrue("Should have at least one suggestion", suggestions.size() > 0);
    }
}