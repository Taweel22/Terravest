import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LandTest {
    
    private Land land;
    
    @Before
    public void setUp() {
        land = new Land("L1", "Test Land", 500.0, 150000.0, "SHEKEL", 
                       "Ramallah", "City Center", "residential");
    }
    
    @Test
    public void testLandCreation() {
        assertNotNull("Land object should be created", land);
        assertEquals("L1", land.getId());
        assertEquals("Test Land", land.getTitle());
        assertEquals(500.0, land.getArea(), 0.001);
        assertEquals(150000.0, land.getPrice(), 0.001);
    }
    
    @Test
    public void testDefaultValues() {
        assertEquals("Pending Verification", land.getLegalStatus());
        assertEquals("Private", land.getOwnershipType());
        assertTrue("Land should be available by default", land.isAvailable());
        assertEquals("None", land.getRestrictions());
        assertEquals("Not Specified", land.getOwnerName());
    }
    
    @Test
    public void testSetters() {
        land.setLegalStatus("Approved");
        land.setAvailable(false);
        land.setRestrictions("No construction");
        land.setOwnerName("John Doe");
        
        assertEquals("Approved", land.getLegalStatus());
        assertFalse("Land should not be available", land.isAvailable());
        assertEquals("No construction", land.getRestrictions());
        assertEquals("John Doe", land.getOwnerName());
    }
    
    @Test
    public void testPriceConversionSameCurrency() {
        double price = land.getPriceInCurrency("SHEKEL");
        assertEquals("Price should be same in same currency", 150000.0, price, 0.001);
    }
    
    @Test
    public void testPriceConversionDollarToShekel() {
        Land dollarLand = new Land("L2", "Dollar Land", 300.0, 1000.0, "DOLLAR", 
                                  "Hebron", "Center", "commercial");
        double result = dollarLand.getPriceInCurrency("SHEKEL");
        assertEquals("Dollar to Shekel conversion", 3650.0, result, 0.001);
    }
    
    @Test
    public void testPriceConversionShekelToDinar() {
        double result = land.getPriceInCurrency("JORDANIAN_DINAR");
        assertEquals("Shekel to Dinar conversion", 28500.0, result, 0.001);
    }
    
    @Test
    public void testPriceConversionAnyCurrency() {
        double result = land.getPriceInCurrency("Any");
        assertEquals("Any currency should return original price", 150000.0, result, 0.001);
    }
    
    @Test
    public void testToString() {
        String result = land.toString();
        assertTrue("toString should contain ID", result.contains("L1"));
        assertTrue("toString should contain title", result.contains("Test Land"));
        assertTrue("toString should contain area", result.contains("500.0"));
    }
    
    // THIS TEST MIGHT FAIL - Testing exact string format
    @Test
    public void testToStringExactFormat() {
        String result = land.toString();
        // This exact format might not match your implementation
        assertEquals("L1,Test Land,500.0,150000.0,SHEKEL,Ramallah,City Center,residential,Private,Pending Verification,Local Municipality,true,None,Not Specified", result);
    }
    
    @Test
    public void testFromStringBasic() {
        String landData = "L4,Commercial Plot,300.0,250000.0,DOLLAR,Hebron,Old City,commercial";
        Land newLand = Land.fromString(landData);
        
        assertNotNull("fromString should create Land object", newLand);
        assertEquals("L4", newLand.getId());
        assertEquals("Commercial Plot", newLand.getTitle());
        assertEquals(300.0, newLand.getArea(), 0.001);
        assertEquals(250000.0, newLand.getPrice(), 0.001);
    }
    
    // THIS TEST MIGHT FAIL - Testing area exactly 100000 (boundary case)
    @Test
    public void testMaximumAreaBoundary() {
        Land maxAreaLand = new Land("L8", "Max Area Land", 100000.0, 50000.0, "SHEKEL", 
                                   "Jenin", "Test", "agricultural");
        assertEquals(100000.0, maxAreaLand.getArea(), 0.001);
    }
    
    // THIS TEST MIGHT FAIL - Testing very small price
    @Test
    public void testMinimumPriceBoundary() {
        Land minPriceLand = new Land("L9", "Min Price Land", 100.0, -10.0, "SHEKEL", 
                                    "Jenin", "Test", "residential");
        assertEquals(1.0, minPriceLand.getPrice(), 0.001);
    }
}