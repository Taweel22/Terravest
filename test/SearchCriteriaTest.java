import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class SearchCriteriaTest {
    
    private SearchCriteria criteria;
    
    @Before
    public void setUp() {
        criteria = new SearchCriteria();
    }
    
    @Test
    public void testDefaultValues() {
        assertEquals("Any", criteria.getCurrency());
        assertEquals("All", criteria.getRegion());
        assertEquals("All", criteria.getPurpose());
        assertNull(criteria.getMinPrice());
        assertNull(criteria.getMaxPrice());
        assertNull(criteria.getMinArea());
        assertNull(criteria.getMaxArea());
        assertNull(criteria.getLocation());
    }
    
    @Test
    public void testSettersAndGetters() {
        criteria.setMinPrice(50000.0);
        criteria.setMaxPrice(200000.0);
        criteria.setMinArea(100.0);
        criteria.setMaxArea(1000.0);
        criteria.setPurpose("residential");
        criteria.setRegion("Ramallah");
        criteria.setCurrency("SHEKEL");
        criteria.setLocation("City Center");
        
        assertEquals(50000.0, criteria.getMinPrice(), 0.001);
        assertEquals(200000.0, criteria.getMaxPrice(), 0.001);
        assertEquals(100.0, criteria.getMinArea(), 0.001);
        assertEquals(1000.0, criteria.getMaxArea(), 0.001);
        assertEquals("residential", criteria.getPurpose());
        assertEquals("Ramallah", criteria.getRegion());
        assertEquals("SHEKEL", criteria.getCurrency());
        assertEquals("City Center", criteria.getLocation());
    }
    
    @Test
    public void testIsEmptyWhenEmpty() {
        assertTrue("Empty criteria should return true", criteria.isEmpty());
    }
    
    @Test
    public void testIsEmptyWhenNotEmpty() {
        criteria.setMinPrice(50000.0);
        assertFalse("Criteria with values should return false", criteria.isEmpty());
    }
    
    @Test
    public void testNullHandling() {
        criteria.setMinPrice(50000.0);
        criteria.setMinPrice(null);
        assertNull("Setting null should work", criteria.getMinPrice());
    }
}